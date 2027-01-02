package group23.steps.m4;

import group23.api.common.AuthApi;
import group23.api.common.CatalogApi;
import group23.api.m4.SalePlant;
import group23.api.m4.SalesApi;
import group23.config.ConfigReader;
import group23.pages.common.Alerts;
import group23.pages.common.ClientLoginPage;
import group23.pages.common.PurchasesPage;
import group23.pages.m4.BuyPlantPage;
import group23.pages.common.SalesPage;
import group23.pages.m4.SellPlantPage;
import group23.utils.Names;
import group23.utils.TestData;
import io.cucumber.java.en.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/** M4 (Sales) UI steps. */
public class M4UiSteps {
    private final SalesPage sales = new SalesPage();
    private final SellPlantPage sellPlant = new SellPlantPage();
    private final Alerts alerts = new Alerts();
    private final PurchasesPage purchases = new PurchasesPage();
    private final double price = new TestData("m4/sales.properties").number("ui.plant.price");

    private String admin, client, saleId;
    private int stockBeforeDelete;
    private SalePlant plant, second, third;

    private String admin() {
        if (admin == null) admin = AuthApi.adminToken();
        return admin;
    }

    // ---------- test data ----------

    @Given("a UI sale plant with stock {int} exists")
    public void onePlant(int stock) {
        plant = SalePlant.create(admin(), price, stock);
    }

    @Given("UI sale plants with stock 10, 3 and 0 exist")
    public void threePlants() {
        plant = SalePlant.create(admin(), price, 10);
        second = SalePlant.createIn(admin(), Names.unique("Mint "), plant.categoryId(), price, 3);
        third = SalePlant.createIn(admin(), Names.unique("Lotus "), plant.categoryId(), price, 0);
    }

    private String newClient() {
        client = Names.unique("buy_");
        AuthApi.registerClient(client);
        return AuthApi.clientToken(client);
    }

    @Given("admin and client sales exist")
    public void bothSales() {
        onePlant(10);
        SalesApi.sell(admin(), plant.id(), 1);
        CatalogApi.buy(newClient(), plant.id(), 2);
    }

    @Given("sales with different totals and quantities exist")
    public void differentSales() {
        onePlant(20);
        for (int quantity : new int[]{3, 1, 5, 3}) SalesApi.sell(admin(), plant.id(), quantity);
    }

    @Given("the admin has sold {int} of the UI plant")
    public void soldUiPlant(int quantity) {
        saleId = SalesApi.sell(admin(), plant.id(), quantity);
    }

    // ---------- helpers ----------

    private int stock() {
        return SalesApi.stock(admin(), plant.id());
    }

    // ---------- Sales list ----------

    @When("the admin opens the Sales page")
    public void salesPage() {
        sales.show();
    }

    @Then("the default sales list is correct")
    public void defaultList() {
        assertEquals(List.of("plant", "quantity", "total price", "sold date", "customer", "actions"), sales.headers());
        assertTrue(sales.sellButtonShown());
        assertTrue(sales.rowCount() > 0);
        assertTrue(sales.everyRowHasDelete());
        List<Instant> dates = sales.soldDates();
        for (int i = 1; i < dates.size(); i++) {
            assertFalse(dates.get(i).isAfter(dates.get(i - 1)), "Not sorted by Sold date descending");
        }
    }

    @When("the admin searches sales for {string}")
    public void searchSales(String text) {
        sales.search(text);
    }

    @Then("only sales by {string} are listed")
    public void onlyCustomer(String customer) {
        List<String> customers = sales.customers();
        assertFalse(customers.isEmpty());
        assertTrue(customers.stream().allMatch(customer::equals), customers.toString());
    }

    @Then("the customer type filter defaults to {string}")
    public void defaultType(String label) {
        assertEquals(label, sales.selectedType());
    }

    @Then("filtering the test plant sales by customer type works")
    public void byType() {
        sales.search(plant.name());
        sales.selectType("Client");
        sales.waitFor(() -> sales.customers().equals(List.of(client)));
        sales.selectType("Admin");
        sales.waitFor(() -> sales.customers().equals(List.of("Admin")));
    }

    @Then("filtering by today shows the test sales and filtering by yesterday does not")
    public void byDate() {
        LocalDate today = LocalDate.now(ZoneId.of(ConfigReader.get("time.zone")));
        sales.search(plant.name());
        sales.filterDates(today.toString(), today.toString());
        sales.waitFor(() -> sales.rowCount() == 2);
        String yesterday = today.minusDays(1).toString();
        sales.filterDates(yesterday, yesterday);
        sales.waitEmptyMessage("No sales found");
    }

    @When("the admin filters sales from {string} to {string}")
    public void fromTo(String from, String to) {
        sales.filterDates(from, to);
    }

    @Then("the date error {string} is shown")
    public void dateError(String message) {
        assertEquals(message, sales.dateError());
    }

    @Then("the sales message {string} is shown")
    public void emptyMessage(String message) {
        sales.waitEmptyMessage(message);
    }

    @Then("sorting by Total price ascending and Quantity descending works")
    public void sorting() {
        sales.search(plant.name());
        sales.waitFor(() -> sales.rowCount() == 4);

        sales.sortBy("totalPrice");
        List<Double> totals = sales.totals().stream()
                .map(t -> Double.parseDouble(t.replace(",", ""))).toList();
        assertEquals(totals.stream().sorted().toList(), totals);

        sales.sortBy("quantity"); // first click: ascending
        sales.sortBy("quantity"); // second click: descending
        List<Integer> quantities = sales.quantities().stream().map(Integer::parseInt).toList();
        List<Integer> expected = new ArrayList<>(quantities);
        expected.sort(Comparator.reverseOrder());
        assertEquals(expected, quantities);

        // Rows with equal values must keep the same order after a reload
        List<String> ids = sales.rowIds();
        sales.refresh();
        sales.waitFor(() -> sales.rowCount() == 4);
        assertEquals(ids, sales.rowIds());
    }

    // ---------- Sell Plant page ----------

    @When("the admin opens the Sell Plant page")
    public void sellPage() {
        sellPlant.show();
    }

    @Then("the dropdown lists only the plants in stock, in name order")
    public void dropdown() {
        List<String> options = sellPlant.plantOptions();
        assertTrue(options.contains(plant.name() + " (Stock: 10)"), options.toString());
        assertTrue(options.contains(second.name() + " (Stock: 3)"), options.toString());
        assertTrue(options.stream().noneMatch(o -> o.startsWith(third.name())), "Out-of-stock plant is listed");
        List<String> names = options.stream().map(o -> o.replaceAll(" \\(Stock: [\\d,]+\\)$", "")).toList();
        assertEquals(names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList(), names);
    }

    @When("the admin sells {string} of the plant")
    public void sell(String quantity) {
        sellPlant.choosePlant(plant.id());
        sellPlant.enterQuantity(quantity);
        sellPlant.submit();
    }

    @When("the admin submits quantity {string} without a plant")
    public void noPlant(String quantity) {
        sellPlant.enterQuantity(quantity);
        sellPlant.submit();
    }

    @Then("the quantity error {string} is shown")
    public void quantityError(String message) {
        sellPlant.waitQuantityError(message);
        assertTrue(sellPlant.url().contains("/admin/sales/new"));
    }

    @Then("the plant error {string} is shown")
    public void plantError(String message) {
        sellPlant.waitPlantError(message);
    }

    @Then("the sales alert {string} is shown")
    public void alert(String message) {
        alerts.waitAlert(message);
    }

    @Then("the new sale has customer {string} and the stock is {int}")
    public void newSale(String customer, int expected) {
        sales.waitFor(() -> sales.url().endsWith("/admin/sales"));
        sales.waitLoaded();
        sales.search(plant.name());
        assertEquals(List.of(customer), sales.customers());
        assertEquals(expected, stock());
    }

    @Then("the stock is still {int}")
    @Then("the stock is now {int}")
    public void stockIs(int expected) {
        assertEquals(expected, stock());
    }

    // ---------- delete, and the Client App ----------

    @When("the admin deletes that sale on the Sales page")
    public void delete() {
        sales.show();
        sales.search(plant.name());
        sales.waitFor(() -> sales.rowCount() == 1);
        stockBeforeDelete = stock();
        sales.clickDelete();
        alerts.confirm();
    }

    @Then("the stock went up by {int} when the sale was deleted")
    public void stockWentUp(int quantity) {
        assertEquals(stockBeforeDelete + quantity, stock());
    }

    @Then("the sale is removed from Admin Sales")
    public void removed() {
        sales.waitEmptyMessage("No sales found");
    }

    @When("a UI client buys {int} of the plant in the Client App")
    public void clientBuys(int quantity) {
        newClient();
        new ClientLoginPage().loginAs(client);
        new BuyPlantPage().buy(plant.id(), quantity);
    }

    @Then("Admin Sales lists that purchase with total {string}")
    public void listed(String total) {
        sales.show();
        sales.search(plant.name());
        sales.waitFor(() -> sales.rowCount() == 1);
        assertEquals(List.of(client), sales.customers());
        assertEquals(List.of("1"), sales.quantities());
        assertEquals(List.of(total), sales.totals());
    }

    @Then("the purchase is gone from My Purchases")
    public void goneFromPurchases() {
        purchases.show();
        purchases.waitUntilPlantGone(plant.name());
    }
}
