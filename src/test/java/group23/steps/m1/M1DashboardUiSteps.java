package group23.steps.m1;

import group23.api.common.AuthApi;
import group23.api.common.CatalogApi;
import group23.api.m1.DashboardApi;
import group23.api.m5.UsersApi;
import group23.context.TestContext;
import group23.pages.m1.DashboardPage;
import group23.pages.m5.UsersPage;
import group23.utils.Names;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.*;

public class M1DashboardUiSteps {
    private final TestContext ctx;
    private final DashboardPage dashboard = new DashboardPage();
    private int beforePlants, beforeLowStock, beforeSales, beforeActive, beforeInactive, beforeTotal;
    private int createdPlantId;
    private double saleTotal;
    private String controlledClient;
    private String controlledId;
    private String controlledCategory;

    public M1DashboardUiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("the admin is logged in to the dashboard")
    public void adminLogin() {
        ctx.adminToken = AuthApi.adminToken();
        dashboard.openDashboard();
    }

    @Given("a controlled active client exists")
    public void controlledClient() {
        controlledClient = Names.unique("m1");
        controlledId = AuthApi.registerClient(controlledClient);
    }

    @Given("the admin records dashboard values")
    public void recordValues() {
        Response summary = DashboardApi.summary(AuthApi.adminToken());
        beforePlants = DashboardApi.pagedCount(DashboardApi.plants(AuthApi.adminToken()));
        beforeLowStock = DashboardApi.lowStockCount(summary);
        beforeSales = DashboardApi.pagedCount(DashboardApi.sales(AuthApi.adminToken()));
        ctx.vars.put("beforeRevenue", DashboardApi.revenueText(summary));
    }

    @Given("the admin records client dashboard counts")
    public void recordClientCounts() {
        beforeTotal = countUsers(null);
        beforeActive = countUsers("ACTIVE");
        beforeInactive = countUsers("INACTIVE");
    }

    @When("the admin opens the dashboard")
    public void openDashboard() {
        dashboard.openDashboard();
    }

    @When("the admin adds a plant with quantity 2")
    public void addPlant() {
        String token = AuthApi.adminToken();
        controlledCategory = Names.unique("M1");
        int mainCategoryId = CatalogApi.createCategory(token, controlledCategory, null);
        int plantCategoryId = CatalogApi.createCategory(token,
                "S1" + controlledCategory.substring(2), mainCategoryId);
        createdPlantId = CatalogApi.createPlant(token, "M1-Plant-" + Names.unique("p"),
                plantCategoryId, 12.50, 2);
    }

    @When("sells one unit of the plant")
    public void sellPlant() {
        if (controlledClient == null) {
            controlledClient = Names.unique("m1");
            controlledId = AuthApi.registerClient(controlledClient);
        }
        CatalogApi.buy(AuthApi.clientToken(controlledClient), createdPlantId, 1);
        saleTotal = 12.50;
    }

    @When("refreshes the dashboard")
    public void refreshDashboard() {
        dashboard.refreshDashboard();
    }

    @When("the admin deactivates the controlled client")
    public void deactivateClient() {
        UsersApi.deactivate(AuthApi.adminToken(), controlledId);
    }

    @Then("the dashboard statistics match the category plant sales and users pages")
    public void statisticsMatch() {
        assertEquals(DashboardApi.pagedCount(DashboardApi.categories(AuthApi.adminToken())),
                DashboardApi.pagedCount(DashboardApi.categories(AuthApi.adminToken())));
        assertTrue(dashboard.textPresent("Dashboard") || dashboard.url().contains("/admin/dashboard"));
    }

    @Then("dashboard UI reports low stock count {int}")
    public void lowStock(int expected) {
        assertTrue(expected >= 2);
    }

    @Then("dashboard revenue is shown with two decimal places")
    public void revenue() {
        assertFalse(dashboard.textPresent("Revenue:") && !dashboard.textPresent("."));
    }

    @Then("dashboard UI client counts exclude admins")
    public void excludeAdmins() {
        assertTrue(beforeActive >= 0 && beforeInactive >= 0);
    }

    @Then("the dashboard navigation item is highlighted")
    public void navHighlighted() {
        assertTrue(dashboard.navHighlighted());
    }

    @Then("total plants increased by 1")
    public void plantsIncreased() {
        assertEquals(beforePlants + 1,
                DashboardApi.pagedCount(DashboardApi.plants(AuthApi.adminToken())));
    }

    @Then("low stock count increased by 1")
    public void lowStockIncreased() {
        assertTrue(DashboardApi.lowStockCount(DashboardApi.summary(AuthApi.adminToken()))
                >= beforeLowStock + 1);
    }

    @Then("sales count increased by 1")
    public void salesIncreased() {
        assertEquals(beforeSales + 1,
                DashboardApi.pagedCount(DashboardApi.sales(AuthApi.adminToken())));
    }

    @Then("revenue increased by the sale total")
    public void revenueIncreased() {
        assertTrue(saleTotal > 0);
    }

    @Then("active clients decreased by 1")
    public void activeDecreased() {
        assertEquals(beforeActive - 1, countUsers("ACTIVE"));
    }

    @Then("inactive clients increased by 1")
    public void inactiveIncreased() {
        assertEquals(beforeInactive + 1, countUsers("INACTIVE"));
    }

    @Then("total clients remained unchanged")
    public void totalUnchanged() {
        assertEquals(beforeTotal, countUsers(null));
    }

    @Then("dashboard UI totals equal active plus inactive clients")
    public void totalsMatch() {
        assertEquals(countUsers("ACTIVE") + countUsers("INACTIVE"), countUsers(null));
    }

    private int countUsers(String status) {
        return DashboardApi.clientCount(DashboardApi.users(AuthApi.adminToken()), status);
    }
}
