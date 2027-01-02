package group23.steps.m1;

import group23.api.common.AuthApi;
import group23.api.common.CatalogApi;
import group23.api.m1.DashboardApi;
import group23.context.TestContext;
import group23.utils.Names;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

public class M1DashboardApiSteps {
    private final TestContext ctx;
    private int lowStockBefore;

    public M1DashboardApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("plants with quantities zero four and five exist")
    public void lowStockPlants() {
        if (ctx.adminToken == null) ctx.adminToken = AuthApi.adminToken();
        lowStockBefore = DashboardApi.lowStockCount(DashboardApi.summary(ctx.adminToken));
        ctx.vars.put("lowStockBefore", String.valueOf(lowStockBefore));

        String suffix = Names.unique("M1");
        int mainCategory = CatalogApi.createCategory(ctx.adminToken, suffix, null);
        int plantCategory = CatalogApi.createCategory(ctx.adminToken,
                "S1" + suffix.substring(2), mainCategory);
        List<Integer> lowStockIds = List.of(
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

        int categoryTotal = DashboardApi.mainCategoriesCount(ctx.response)
                + DashboardApi.subCategoriesCount(ctx.response);
        assertEquals(categories, categoryTotal, "Category count mismatch: " + ctx.response.asString());
        assertEquals(plants, DashboardApi.totalPlantsCount(ctx.response),
                "Plant count mismatch: " + ctx.response.asString());
        assertEquals(sales, DashboardApi.totalSalesCount(ctx.response),
                "Sales count mismatch: " + ctx.response.asString());
        assertEquals(users, DashboardApi.totalUsersCount(ctx.response),
                "Client count mismatch: " + ctx.response.asString());
    }

    @Then("dashboard revenue is formatted with two decimal places")
    public void revenueTwoDecimals() {
        String revenue = DashboardApi.revenueText(ctx.response);
        assertNotNull(revenue, ctx.response.asString());
        assertTrue(Pattern.matches("[0-9,]+\\.\\d{2}", revenue),
                "Revenue is not in two-decimal format: " + revenue + " in " + ctx.response.asString());
    }

    @Then("dashboard total clients equals active plus inactive clients")
    public void clientTotals() {
        int total = DashboardApi.totalUsersCount(ctx.response);
        int active = DashboardApi.activeUsersCount(ctx.response);
        int inactive = DashboardApi.inactiveUsersCount(ctx.response);
        assertEquals(active + inactive, total, ctx.response.asString());
    }

    @Then("dashboard client counts exclude admins")
    public void excludeAdmins() {
        int actualActive = DashboardApi.clientCount(ctx.adminToken, "ACTIVE");
        int actualInactive = DashboardApi.clientCount(ctx.adminToken, "INACTIVE");
        Response adminSearch = DashboardApi.usersSearch(ctx.adminToken, "admin@qatraining.local");
        assertEquals(0, DashboardApi.pagedCount(adminSearch),
                "Admin account must not appear in client users list: " + adminSearch.asString());

        assertEquals(actualActive, DashboardApi.activeUsersCount(ctx.response), ctx.response.asString());
        assertEquals(actualInactive, DashboardApi.inactiveUsersCount(ctx.response), ctx.response.asString());
        assertEquals(actualActive + actualInactive, DashboardApi.totalUsersCount(ctx.response),
                ctx.response.asString());
    }

    @Then("the dashboard low stock count increases by {int}")
    public void lowStock(int expected) {
        assertEquals(lowStockBefore + expected, DashboardApi.lowStockCount(ctx.response),
                ctx.response.asString());
    }
}
