package group23.steps.m1;

import group23.api.common.CatalogApi;
import group23.api.m1.DashboardApi;
import group23.context.TestContext;
import group23.utils.Names;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

public class M1DashboardApiSteps {
    private final TestContext ctx;
    private List<Integer> lowStockIds;
    private int lowStockBefore;

    public M1DashboardApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("plants with quantities zero four and five exist")
    public void lowStockPlants() {
        if (ctx.adminToken == null) ctx.adminToken = group23.api.common.AuthApi.adminToken();
        lowStockBefore = DashboardApi.lowStockCount(DashboardApi.summary(ctx.adminToken));
        String suffix = Names.unique("M1");
        int mainCategory = CatalogApi.createCategory(ctx.adminToken, suffix, null);
        int plantCategory = CatalogApi.createCategory(ctx.adminToken,
                "S1" + suffix.substring(2), mainCategory);
        lowStockIds = List.of(
                CatalogApi.createPlant(ctx.adminToken, "M1 Zero " + suffix, plantCategory, 10.0, 0),
                CatalogApi.createPlant(ctx.adminToken, "M1 Four " + suffix, plantCategory, 10.0, 4),
                CatalogApi.createPlant(ctx.adminToken, "M1 Five " + suffix, plantCategory, 10.0, 5));
        ctx.vars.put("lowStockPlantId0", String.valueOf(lowStockIds.get(0)));
    }

    @When("the admin requests the dashboard summary")
    public void requestSummary() {
        ctx.response = DashboardApi.summary(ctx.adminToken);
    }

    @Then("the dashboard summary matches the category plant sales and user lists")
    public void summaryMatchesLists() {
        assertEquals(200, ctx.response.statusCode(), ctx.response.asString());
        int categories = DashboardApi.pagedCount(DashboardApi.categories(ctx.adminToken));
        int plants = DashboardApi.pagedCount(DashboardApi.plants(ctx.adminToken));
        int sales = DashboardApi.pagedCount(DashboardApi.sales(ctx.adminToken));
        int users = DashboardApi.pagedCount(DashboardApi.users(ctx.adminToken));

        int categoryTotal = numberAt(ctx.response, "categories", "mainCategories")
                + numberAt(ctx.response, "categories", "subCategories");
        assertEquals(categories, categoryTotal, "Category count mismatch: " + ctx.response.asString());
        assertEquals(plants, numberAt(ctx.response, "plants", "total"),
                "Plant count mismatch: " + ctx.response.asString());
        assertEquals(sales, numberAt(ctx.response, "sales", "total"),
                "Sales count mismatch: " + ctx.response.asString());
        assertEquals(users, numberAt(ctx.response, "users", "total"),
                "Client count mismatch: " + ctx.response.asString());
    }

    @Then("dashboard revenue is formatted with two decimal places")
    public void revenueTwoDecimals() {
        String revenue = DashboardApi.revenueText(ctx.response);
        assertNotNull(revenue, ctx.response.asString());
        assertTrue(Pattern.matches("\\d+\\.\\d{2}", revenue),
                "Revenue is not in two-decimal format: " + revenue);
    }

    @Then("dashboard total clients equals active plus inactive clients")
    public void clientTotals() {
        int total = numberAt(ctx.response, "users", "total");
        int active = numberAt(ctx.response, "users", "active");
        int inactive = numberAt(ctx.response, "users", "inactive");
        assertEquals(active + inactive, total, ctx.response.asString());
    }

    @Then("dashboard client counts exclude admins")
    public void excludeAdmins() {
        Response users = DashboardApi.users(ctx.adminToken);
        int actualActive = DashboardApi.clientCount(users, "ACTIVE");
        int actualInactive = DashboardApi.clientCount(users, "INACTIVE");
        assertEquals(numberAt(ctx.response, "users", "active"), actualActive);
        assertEquals(numberAt(ctx.response, "users", "inactive"), actualInactive);
        assertEquals(numberAt(ctx.response, "users", "total"), actualActive + actualInactive);
    }

    @Then("the dashboard low stock count increases by {int}")
    public void lowStock(int expected) {
        assertEquals(lowStockBefore + expected, DashboardApi.lowStockCount(ctx.response),
                ctx.response.asString());
    }

    private int numberAt(Response response, String... path) {
        Object current = response.jsonPath().get("data");
        for (String key : path) {
            if (!(current instanceof Map<?, ?> object)) {
                throw new AssertionError("Dashboard field data." + String.join(".", path)
                        + " is missing or is not an object: " + response.asString());
            }
            current = object.get(key);
        }
        if (current instanceof Number number) {
            return number.intValue();
        }
        throw new AssertionError("Dashboard field data." + String.join(".", path)
                + " is missing or is not numeric: " + response.asString());
    }
}
