package group23.steps.m5;

import group23.api.common.AuthApi;
import group23.api.common.CatalogApi;
import group23.api.m5.UsersApi;
import group23.config.ConfigReader;
import group23.pages.common.Alerts;
import group23.pages.common.ClientLoginPage;
import group23.pages.common.PurchasesPage;
import group23.pages.common.SalesPage;
import group23.pages.m5.PlantPages;
import group23.pages.m5.RegisterPage;
import group23.pages.m5.UsersPage;
import group23.utils.TestData;
import io.cucumber.java.en.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

/** M5 (Users, plant details) UI steps. */
public class M5UiSteps {
    private final UsersPage users = new UsersPage();
    private final PlantPages plantPages = new PlantPages();
    private final PurchasesPage purchases = new PurchasesPage();
    private final ClientLoginPage clientLogin = new ClientLoginPage();
    private final Alerts alerts = new Alerts();
    private final TestData data = new TestData("m5/users.properties");

    private final String tag = "t" + (System.currentTimeMillis() % 100_000_000);
    private String client, activeClient, inactiveClient, plantName, categoryPath;
    private int plantId;

    private String newClient(String suffix, boolean active) {
        String name = tag + suffix;
        String id = AuthApi.registerClient(name);
        if (!active) UsersApi.deactivate(AuthApi.adminToken(), id);
        return name;
    }

    // ---------- test data ----------

    @Given("an active UI client exists")
    public void activeClient() {
        client = newClient("", true);
        activeClient = client;
    }

    @Given("an active and an inactive UI client exist")
    public void bothClients() {
        activeClient = newClient("_a", true);
        inactiveClient = newClient("_i", false);
        client = activeClient;
    }

    @Given("an inactive UI client exists")
    public void inactiveClient() {
        client = newClient("", false);
    }

    @Given("a UI test plant exists")
    public void plant() {
        String admin = AuthApi.adminToken();
        String main = "M" + tag.substring(1), sub = "S" + tag.substring(1);
        int mainId = CatalogApi.createCategory(admin, main, null);
        int subId = CatalogApi.createCategory(admin, sub, mainId);
        plantName = "Plant " + tag;
        plantId = CatalogApi.createPlant(admin, plantName, subId,
                data.number("plant.price"), (int) data.number("plant.stock"));
        categoryPath = main + " > " + sub;
    }

    @Given("the UI client has bought the plant")
    public void buy() {
        CatalogApi.buy(AuthApi.clientToken(client), plantId, 1);
    }

    @Given("the admin is on the Users page")
    public void onUsersPage() {
        users.show();
    }

    @Given("the client is logged in on the Client App")
    public void clientOnApp() {
        clientLogin.loginAs(client);
    }

    // ---------- M5-UI-01 to 09: Users page ----------

    @Then("the default users list is correct")
    public void defaultList() {
        assertEquals(List.of("Username", "Full Name", "Email", "Registered Date", "Status", "Action"), users.headers());
        List<Instant> dates = users.registeredDates();
        for (int i = 1; i < dates.size(); i++) {
            assertFalse(dates.get(i).isAfter(dates.get(i - 1)), "Not sorted by Registered Date descending");
        }
        assertTrue(users.badgeClass(activeClient).contains("text-bg-success"), "Active badge is not green");
        assertTrue(users.badgeClass(inactiveClient).contains("text-bg-secondary"), "Inactive badge is not grey");

        users.search("admin@qatraining.local");
        users.waitEmptyMessage("No users found");
    }

    @Then("searching is partial and ignores case")
    public void search() {
        users.search(client.toUpperCase());
        users.waitFor(() -> users.rowCount() == 1);
        users.waitForRow(client);
        users.search("QATRAINING");
        users.waitFor(() -> users.everyEmailContains("qatraining"));
    }

    @Then("the status filter shows the right users")
    public void filter() {
        users.search(tag);
        users.waitFor(() -> users.rowCount() == 2);
        users.filterStatus("Inactive");
        users.waitFor(() -> users.rowCount() == 1 && users.has(inactiveClient));
        users.filterStatus("Active");
        users.waitFor(() -> users.rowCount() == 1 && users.has(activeClient));
        users.filterStatus("All");
        users.waitFor(() -> users.rowCount() == 2);
    }

    @When("the admin searches users for {string}")
    public void searchFor(String text) {
        users.search(text);
    }

    @Then("the users message {string} is shown")
    public void emptyMessage(String message) {
        users.waitEmptyMessage(message);
    }

    @Then("the action button matches each status")
    public void actions() {
        users.search(tag);
        users.waitFor(() -> users.rowCount() == 2);
        assertEquals("Deactivate", users.buttonText(activeClient));
        assertEquals("Activate", users.buttonText(inactiveClient));
    }

    @When("the admin clicks {word} for the client")
    public void clickAction(String action) {
        users.clickAction(action, client);
    }

    @Then("the deactivate prompt is shown")
    public void prompt() {
        alerts.waitPrompt("Are you sure you want to deactivate " + client + "?");
    }

    @When("the admin cancels the prompt")
    public void cancel() {
        alerts.cancel();
        users.pause(2000); // give a wrong request (BUG-M5-010) time to reach the server
    }

    @When("the admin confirms the prompt")
    public void confirm() {
        alerts.confirm();
    }

    @Then("no confirmation prompt appears")
    public void noPrompt() {
        assertFalse(alerts.promptShown());
    }

    @Then("the alert {string} is shown")
    public void alert(String message) {
        alerts.waitAlert(message);
    }

    @Then("the client status is {string}")
    public void status(String status) {
        users.waitStatus(client, status);
    }

    @Then("the client status is still {string} after a reload")
    public void statusAfterReload(String status) {
        users.refresh();
        users.waitStatus(client, status);
    }

    @Then("the only row action is Activate or Deactivate")
    public void onlyActions() {
        for (List<String> controls : users.rowActions()) {
            assertEquals(1, controls.size());
            assertTrue(List.of("Activate", "Deactivate").contains(controls.get(0)));
        }
    }

    // ---------- M5-UI-10 to 12: both apps ----------

    @When("the admin deactivates the client in the Admin App")
    public void deactivateInUi() {
        users.show();
        clickAction("Deactivate");
        prompt();
        confirm();
        users.waitStatus(client, "Inactive");
    }

    @When("the client opens My Purchases")
    public void openPurchases() {
        purchases.show();
    }

    @Then("the client is sent to the login page with {string}")
    public void sentToLogin(String message) {
        users.waitForUrl("/client/login");
        alerts.waitAlert(message);
    }

    @Then("the admin still sees the client's past sale")
    public void pastSale() {
        SalesPage sales = new SalesPage();
        sales.open("/admin/sales");
        sales.waitForCustomer(client);
    }

    @When("the admin reactivates the client in the Admin App")
    public void reactivate() {
        users.open("/admin/users");
        users.waitFor(() -> users.rowCount() > 0);
        clickAction("Activate");
        users.waitStatus(client, "Active");
    }

    @Then("the old client session is not restored")
    public void oldSession() {
        purchases.show();
        purchases.waitForUrl("/client/login");
    }

    @Then("after a new login the purchase history is visible")
    public void history() {
        clientLogin.loginAs(client);
        purchases.show();
        purchases.waitForPlant(plantName);
    }

    @When("a guest registers a new account in the Client App")
    public void register() {
        client = tag + "_r";
        new RegisterPage().register(client, data.text("client.full.name"));
    }

    @Then("the new client is listed as Active with today's date")
    public void listedToday() {
        users.show();
        users.search(client);
        users.waitStatus(client, "Active");
        String today = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.UK)
                .format(ZonedDateTime.now(ZoneId.of(ConfigReader.get("time.zone"))));
        assertEquals(today, users.registeredDate(client));
    }

    // ---------- M5-UI-13 to 15: Client App ----------

    @When("a guest opens the plant from the catalog")
    public void openPlant() {
        plantPages.openFromCatalog(plantName);
    }

    @Then("the plant details page is correct")
    public void details() {
        plantPages.waitDetails(plantName, categoryPath, data.text("plant.price"), "In Stock");
        assertTrue(plantPages.buyEnabled());
    }

    @Then("Back to Catalog returns to the catalog")
    public void back() {
        plantPages.backToCatalog();
        plantPages.waitFor(() -> plantPages.url().contains("/client/plants")
                && !plantPages.url().contains("/client/plants/" + plantId));
    }

    @When("a guest opens an unknown plant")
    public void unknownPlant() {
        plantPages.open("/client/plants/99999");
    }

    @Then("{string} is displayed")
    public void displayed(String message) {
        plantPages.waitNotFound(message);
    }

    @Then("a guest at \\/client sees the catalog with Login and Register")
    public void guestHeader() {
        plantPages.open("/client");
        plantPages.waitGuestHeader();
        assertTrue(plantPages.url().contains("/client/plants"));
    }

    @Then("a logged-in client sees username, My Purchases and Logout")
    public void clientHeader() {
        clientLogin.loginAs(client);
        plantPages.waitClientHeader();
    }
    // ---------- BUG-M5-012 ----------

    @Then("the purchase time is the same in Admin Sales and My Purchases")
    public void sameTime() {
        users.show();
        SalesPage sales = new SalesPage();
        sales.open("/admin/sales?search=" + client);
        String adminTime = sales.firstSoldDateText();
        clientLogin.loginAs(client);
        purchases.show();
        assertEquals(adminTime, purchases.firstPurchaseDate());
    }
}
