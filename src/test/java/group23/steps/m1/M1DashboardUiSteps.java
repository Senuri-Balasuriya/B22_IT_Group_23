package group23.steps.m1;

import group23.api.common.AuthApi;
import group23.api.common.CatalogApi;
import group23.api.m1.DashboardApi;
import group23.api.m5.UsersApi;
import group23.context.TestContext;
import group23.pages.m1.DashboardPage;
import group23.utils.Names;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class M1DashboardUiSteps {
    private final TestContext ctx;
    private final DashboardPage dashboard = new DashboardPage();

    private int beforePlants;
    private int beforeLowStock;
    private int beforeSales;
    private BigDecimal beforeRevenue;
    private int beforeActive;
    private int beforeInactive;
    private int beforeTotal;
    private int createdPlantId;
    private BigDecimal saleTotal;
    private String controlledClient;
    private String controlledId;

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
        String token = adminToken();
        Response summary = DashboardApi.summary(token);
        beforePlants = DashboardApi.totalPlantsCount(summary);
        beforeLowStock = DashboardApi.lowStockCount(summary);
        beforeSales = DashboardApi.totalSalesCount(summary);
        beforeRevenue = DashboardApi.revenueAmount(summary);
    }

    @Given("the admin records client dashboard counts")
    public void recordClientCounts() {
        String token = adminToken();
        Response summary = DashboardApi.summary(token);
        beforeTotal = DashboardApi.totalUsersCount(summary);
        beforeActive = DashboardApi.activeUsersCount(summary);
        beforeInactive = DashboardApi.inactiveUsersCount(summary);

        assertEquals(beforeActive + beforeInactive, beforeTotal, summary.asString());
        assertTrue(dashboard.cardContainsNumber("Client", beforeTotal),
                "Expected total clients " + beforeTotal + " on dashboard UI");
        assertTrue(dashboard.cardContainsNumber("Client", beforeActive),
                "Expected active clients " + beforeActive + " on dashboard UI");
        assertTrue(dashboard.cardContainsNumber("Client", beforeInactive),
                "Expected inactive clients " + beforeInactive + " on dashboard UI");
    }

    @When("the admin opens the dashboard")
    public void openDashboard() {
        dashboard.openDashboard();
    }

    @When("the admin adds a plant with quantity 2")
    public void addPlant() {
        String token = adminToken();
        String category = Names.unique("M1");
        int mainCategoryId = CatalogApi.createCategory(token, category, null);
        int plantCategoryId = CatalogApi.createCategory(token,
                "S1" + category.substring(2), mainCategoryId);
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
        saleTotal = new BigDecimal("12.50");
    }

    @When("refreshes the dashboard")
    public void refreshDashboard() {
        dashboard.refreshDashboard();
    }

    @When("the admin deactivates the controlled client")
    public void deactivateClient() {
        UsersApi.deactivate(adminToken(), controlledId);
    }

    @Then("the dashboard statistics match the category plant sales and users pages")
    public void statisticsMatch() {
        String token = adminToken();
        Response summary = DashboardApi.summary(token);
        int mainCats = DashboardApi.mainCategoriesCount(summary);
        int subCats = DashboardApi.subCategoriesCount(summary);
        int plants = DashboardApi.pagedCount(DashboardApi.plants(token));
        int sales = DashboardApi.pagedCount(DashboardApi.sales(token));
        int users = DashboardApi.pagedCount(DashboardApi.users(token));

        assertEquals(DashboardApi.pagedCount(DashboardApi.categories(token)), mainCats + subCats);
        assertEquals(plants, DashboardApi.totalPlantsCount(summary));
        assertEquals(sales, DashboardApi.totalSalesCount(summary));
        assertEquals(users, DashboardApi.totalUsersCount(summary));

        assertTrue(dashboard.cardContainsNumber("Categories", mainCats),
                "Dashboard Categories card missing main categories count " + mainCats);
        assertTrue(dashboard.cardContainsNumber("Categories", subCats),
                "Dashboard Categories card missing sub-categories count " + subCats);
        assertTrue(dashboard.cardContainsNumber("Plants", plants),
                "Dashboard Plants card missing total plants count " + plants);
        assertTrue(dashboard.cardContainsNumber("Sales", sales),
                "Dashboard Sales card missing total sales count " + sales);
        assertTrue(dashboard.cardContainsNumber("Client", users),
                "Dashboard Client Users card missing total client count " + users);
    }

    @Then("dashboard UI low stock count increased by {int}")
    public void lowStockIncreasedBy(int expectedDelta) {
        int before = Integer.parseInt(ctx.vars.get("lowStockBefore"));
        int expectedLowStock = before + expectedDelta;
        int actualLowStock = DashboardApi.lowStockCount(DashboardApi.summary(adminToken()));
        assertEquals(expectedLowStock, actualLowStock, "Low stock count mismatch in summary");
        assertTrue(dashboard.cardContainsNumber("Plants", expectedLowStock),
                "Dashboard Plants card missing expected low stock count " + expectedLowStock);
    }

    @Then("dashboard revenue is shown with two decimal places")
    public void revenue() {
        BigDecimal expectedRevenue = DashboardApi.revenueAmount(DashboardApi.summary(adminToken()));
        assertTrue(dashboard.hasTwoDecimalRevenue(),
                "Dashboard Sales card does not show revenue with two decimal places: " + dashboard.cardText("Sales"));
        assertTrue(dashboard.cardContainsMoney("Sales", expectedRevenue),
                "Dashboard Sales card missing formatted revenue " + DashboardPage.formatMoney(expectedRevenue));
    }

    @Then("dashboard UI client counts exclude admins")
    public void excludeAdmins() {
        String token = adminToken();
        int active = DashboardApi.clientCount(token, "ACTIVE");
        int inactive = DashboardApi.clientCount(token, "INACTIVE");
        int total = active + inactive;

        assertEquals(0, DashboardApi.pagedCount(DashboardApi.usersSearch(token, "admin@qatraining.local")),
                "Admin account must not be included in client users");
        assertTrue(dashboard.cardContainsNumber("Client", total),
                "Dashboard Client Users card missing total " + total);
        assertTrue(dashboard.cardContainsNumber("Client", active),
                "Dashboard Client Users card missing active " + active);
        assertTrue(dashboard.cardContainsNumber("Client", inactive),
                "Dashboard Client Users card missing inactive " + inactive);
    }

    @Then("the dashboard navigation item is highlighted")
    public void navHighlighted() {
        assertTrue(dashboard.navHighlighted(), "Dashboard navigation item is not highlighted");
    }

    @Then("total plants increased by 1")
    public void plantsIncreased() {
        int expected = beforePlants + 1;
        assertEquals(expected, DashboardApi.totalPlantsCount(DashboardApi.summary(adminToken())));
        assertTrue(dashboard.cardContainsNumber("Plants", expected),
                "Dashboard Plants card did not update total plants to " + expected);
    }

    @Then("low stock count increased by 1")
    public void lowStockIncreased() {
        int expected = beforeLowStock + 1;
        assertEquals(expected, DashboardApi.lowStockCount(DashboardApi.summary(adminToken())));
        assertTrue(dashboard.cardContainsNumber("Plants", expected),
                "Dashboard Plants card did not update low stock count to " + expected);
    }

    @Then("sales count increased by 1")
    public void salesIncreased() {
        int expected = beforeSales + 1;
        assertEquals(expected, DashboardApi.totalSalesCount(DashboardApi.summary(adminToken())));
        assertTrue(dashboard.cardContainsNumber("Sales", expected),
                "Dashboard Sales card did not update sales count to " + expected);
    }

    @Then("revenue increased by the sale total")
    public void revenueIncreased() {
        BigDecimal expected = beforeRevenue.add(saleTotal);
        BigDecimal actual = DashboardApi.revenueAmount(DashboardApi.summary(adminToken()));
        assertEquals(0, expected.compareTo(actual),
                "Expected revenue " + expected + " but API returned " + actual);
        assertTrue(dashboard.cardContainsMoney("Sales", expected),
                "Dashboard Sales card did not update revenue to " + DashboardPage.formatMoney(expected));
    }

    @Then("active clients decreased by 1")
    public void activeDecreased() {
        int expected = beforeActive - 1;
        assertEquals(expected, DashboardApi.activeUsersCount(DashboardApi.summary(adminToken())));
        assertTrue(dashboard.cardContainsNumber("Client", expected),
                "Dashboard Client Users card did not update active clients to " + expected);
    }

    @Then("inactive clients increased by 1")
    public void inactiveIncreased() {
        int expected = beforeInactive + 1;
        assertEquals(expected, DashboardApi.inactiveUsersCount(DashboardApi.summary(adminToken())));
        assertTrue(dashboard.cardContainsNumber("Client", expected),
                "Dashboard Client Users card did not update inactive clients to " + expected);
    }

    @Then("total clients remained unchanged")
    public void totalUnchanged() {
        assertEquals(beforeTotal, DashboardApi.totalUsersCount(DashboardApi.summary(adminToken())));
        assertTrue(dashboard.cardContainsNumber("Client", beforeTotal),
                "Dashboard Client Users card total changed from " + beforeTotal);
    }

    @Then("dashboard UI totals equal active plus inactive clients")
    public void totalsMatch() {
        Response summary = DashboardApi.summary(adminToken());
        int active = DashboardApi.activeUsersCount(summary);
        int inactive = DashboardApi.inactiveUsersCount(summary);
        int total = DashboardApi.totalUsersCount(summary);
        assertEquals(active + inactive, total);
        assertTrue(dashboard.cardContainsNumber("Client", total));
    }

    @Then("the Admin App top bar reads {string} on all admin pages")
    public void topBarMatchesOnAllAdminPages(String expectedTitle) {
        List<String> adminPages = List.of(
                "/admin/dashboard",
                "/admin/categories",
                "/admin/plants",
                "/admin/sales",
                "/admin/users");
        for (String page : adminPages) {
            String topBar = dashboard.topBarText(page);
            assertTrue(topBar.contains(expectedTitle),
                    "BUG-M1-001 on " + page + ": expected top bar to contain \""
                            + expectedTitle + "\", but found \"" + topBar + "\"");
        }
    }

    private String adminToken() {
        if (ctx.adminToken == null) ctx.adminToken = AuthApi.adminToken();
        return ctx.adminToken;
    }
}
