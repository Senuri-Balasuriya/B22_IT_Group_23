package group23.steps.m6;

import group23.api.common.AuthApi;
import group23.api.common.CatalogApi;
import group23.api.m6.ClientCatalogApi;
import group23.context.TestContext;
import group23.pages.common.Alerts;
import group23.pages.common.ClientLoginPage;
import group23.pages.m6.BuyPlantPage;
import group23.pages.m6.ClientCatalogPage;
import group23.pages.m6.MyPurchasesPage;
import group23.pages.m6.PlantDetailsPage;
import group23.utils.TestData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;

/** Step definitions for M6 UI scenarios (M6-UI-01 through M6-UI-15). */
public class M6UiSteps {
    private final TestContext ctx;
    private final TestData data = new TestData("m6/catalog.properties");

    private final ClientCatalogPage catalogPage = new ClientCatalogPage();
    private final PlantDetailsPage detailsPage = new PlantDetailsPage();
    private final BuyPlantPage buyPage = new BuyPlantPage();
    private final MyPurchasesPage purchasesPage = new MyPurchasesPage();
    private final ClientLoginPage loginPage = new ClientLoginPage();
    private final Alerts alerts = new Alerts();

    private String stock0Plant;
    private String stock3Plant;
    private String stock5Plant;
    private String uiPlantName;
    private int uiPlantId;
    private String firstPurchasePlant;
    private String secondPurchasePlant;
    private String otherPurchasePlant;

    public M6UiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private String ensureAdminToken() {
        if (ctx.adminToken == null) {
            ctx.adminToken = AuthApi.adminToken();
        }
        return ctx.adminToken;
    }

    private int ensureSubCategory() {
        String admin = ensureAdminToken();
        int mainId = ClientCatalogApi.findOrCreateCategory(admin, data.text("category.main.name"), null);
        return ClientCatalogApi.findOrCreateCategory(admin, data.text("category.sub1.name"), mainId);
    }

    private String plantNameForStock(int stock) {
        if (stock == 0) return data.text("plant.buy.zero");
        if (stock <= 3) return data.text("plant.buy.low");
        return data.text("plant.buy.in.stock");
    }

    // ---------- Setup steps ----------

    @Given("M6 UI plants exist with stocks {int}, {int}, and {int}")
    public void createStockBadgePlants(int s0, int s3, int s5) {
        String admin = ensureAdminToken();
        int subId = ensureSubCategory();
        stock0Plant = data.text("plant.stock.zero");
        stock3Plant = data.text("plant.stock.low");
        stock5Plant = data.text("plant.stock.medium");
        ClientCatalogApi.ensurePlant(admin, stock0Plant, subId, 10.00, s0);
        ClientCatalogApi.ensurePlant(admin, stock3Plant, subId, 10.00, s3);
        ClientCatalogApi.ensurePlant(admin, stock5Plant, subId, 10.00, s5);
    }

    @Given("M6 UI plants exist with different prices")
    public void createDifferentPricePlants() {
        String admin = ensureAdminToken();
        int subId = ensureSubCategory();
        ClientCatalogApi.ensurePlant(admin, data.text("plant.price.low"), subId, 5.00, 10);
        ClientCatalogApi.ensurePlant(admin, data.text("plant.price.mid"), subId, 20.00, 10);
        ClientCatalogApi.ensurePlant(admin, data.text("plant.price.high"), subId, 75.00, 10);
    }

    @Given("an M6 UI plant exists with stock {int} and price {double}")
    public void createUiPlant(int stock, double price) {
        String admin = ensureAdminToken();
        int subId = ensureSubCategory();
        uiPlantName = plantNameForStock(stock);
        uiPlantId = ClientCatalogApi.ensurePlant(admin, uiPlantName, subId, price, stock);
        ctx.vars.put("m6PlantId", String.valueOf(uiPlantId));
        ctx.vars.put("m6PlantName", uiPlantName);
    }

    @Given("an M6 UI client is logged in")
    public void createAndLoginUiClient() {
        String admin = ensureAdminToken();
        ctx.clientName = ClientCatalogApi.registerRealisticClient(admin, data.text("client.ui.base"));
        ctx.clientToken = AuthApi.clientToken(ctx.clientName);
        loginPage.loginAs(ctx.clientName);
    }

    @Given("an M6 UI primary client with two purchases exists")
    public void createUiPrimaryWithPurchases() {
        String admin = ensureAdminToken();
        ctx.clientName = ClientCatalogApi.registerRealisticClient(admin, data.text("client.primary.base"));
        ctx.clientToken = AuthApi.clientToken(ctx.clientName);

        int subId = ensureSubCategory();
        firstPurchasePlant = data.text("plant.purchase.first");
        int p1 = ClientCatalogApi.ensurePlant(admin, firstPurchasePlant, subId, data.number("price.standard"), 10);
        CatalogApi.buy(ctx.clientToken, p1, 1);

        // Change price after purchase to verify My Purchases keeps the price at purchase time.
        ClientCatalogApi.updatePlantPrice(admin, p1, firstPurchasePlant, subId, data.number("price.updated"));

        try {
            Thread.sleep(1100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        secondPurchasePlant = data.text("plant.purchase.second");
        int p2 = ClientCatalogApi.ensurePlant(admin, secondPurchasePlant, subId, data.number("price.updated"), 10);
        CatalogApi.buy(ctx.clientToken, p2, 2);
    }

    @Given("another M6 UI client with a purchase exists")
    public void createUiOtherClientWithPurchase() {
        String admin = ensureAdminToken();
        String otherUser = ClientCatalogApi.registerRealisticClient(admin, data.text("client.other.base"));
        String otherToken = AuthApi.clientToken(otherUser);

        int subId = ensureSubCategory();
        otherPurchasePlant = data.text("plant.purchase.other");
        int pOther = ClientCatalogApi.ensurePlant(admin, otherPurchasePlant, subId, 30.00, 10);
        CatalogApi.buy(otherToken, pOther, 1);
    }

    @Given("the M6 UI primary client logs in")
    public void loginPrimaryClient() {
        loginPage.loginAs(ctx.clientName);
    }

    // ---------- Catalog UI steps (M6-UI-01..05, 14) ----------

    @When("a guest opens the M6 client catalog page")
    public void openCatalogAsGuest() {
        catalogPage.show();
    }

    @Then("exactly {int} plants are displayed on page 1 sorted by name ascending")
    public void assertPageOneSorted(int expectedPerPage) {
        List<String> names = catalogPage.plantNames();
        assertEquals(expectedPerPage, names.size(), "Expected " + expectedPerPage + " plants on page 1: " + names);
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals(sorted, names, "Catalog cards are not sorted by name ascending: " + names);
    }

    @Then("each M6 catalog card shows name, category, 2-decimal price, stock badge, and Buy button")
    public void assertCardsComplete() {
        assertTrue(catalogPage.everyCardHasRequiredFields(), "One or more catalog cards are missing required fields");
        assertTrue(catalogPage.allPricesHaveTwoDecimals(), "One or more catalog prices are not formatted with 2 decimals");
    }

    @Then("M6 catalog pagination is displayed")
    public void assertPaginationDisplayed() {
        assertTrue(catalogPage.paginationDisplayed(), "Expected catalog pagination to be displayed");
    }

    @Then("the M6 stock 0 plant shows a red {string} badge with Buy disabled")
    public void assertOutOfStockBadge(String expectedText) {
        WebElement card = catalogPage.cardForPlant(stock0Plant);
        assertEquals(expectedText, catalogPage.badgeText(card));
        String cls = catalogPage.badgeClasses(card);
        assertTrue(cls.contains("danger") || cls.contains("red"), "Expected red badge class, got: " + cls);
        assertFalse(catalogPage.isBuyEnabled(card), "Buy button should be disabled for stock 0");
    }

    @Then("the M6 stock 3 plant shows an orange {string} badge with Buy enabled")
    public void assertLowStockBadge(String expectedText) {
        WebElement card = catalogPage.cardForPlant(stock3Plant);
        assertEquals(expectedText, catalogPage.badgeText(card));
        String cls = catalogPage.badgeClasses(card);
        assertTrue(cls.contains("badge-orange") || cls.contains("warning") || cls.contains("orange"),
                "Expected orange badge class, got: " + cls);
        assertTrue(catalogPage.isBuyEnabled(card), "Buy button should be enabled for stock 3");
    }

    @Then("the M6 stock 5 plant shows a green {string} badge with Buy enabled")
    public void assertInStockBadge(String expectedText) {
        WebElement card = catalogPage.cardForPlant(stock5Plant);
        assertEquals(expectedText, catalogPage.badgeText(card));
        String cls = catalogPage.badgeClasses(card);
        assertTrue(cls.contains("success") || cls.contains("green"), "Expected green badge class, got: " + cls);
        assertTrue(catalogPage.isBuyEnabled(card), "Buy button should be enabled for stock 5");
    }

    @When("the guest searches the M6 catalog for {string}")
    public void searchCatalog(String term) {
        catalogPage.search(term);
    }

    @Then("every displayed M6 catalog plant name contains {string} ignoring case")
    public void assertDisplayedNamesContain(String keyword) {
        List<String> names = catalogPage.plantNames();
        assertFalse(names.isEmpty(), "Expected matching plants for '" + keyword + "'");
        String lower = keyword.toLowerCase(Locale.ROOT);
        for (String name : names) {
            assertTrue(name.toLowerCase(Locale.ROOT).contains(lower),
                    "Displayed plant '" + name + "' does not contain '" + keyword + "'");
        }
    }

    @Then("the M6 catalog displays {string}")
    public void assertCatalogEmptyMessage(String expected) {
        catalogPage.waitEmptyMessage(expected);
    }

    @Then("the M6 category filter shows main categories and subcategories")
    public void assertCategoryFilterShowsHierarchy() {
        List<String> groups = catalogPage.categoryGroupLabels();
        List<String> options = catalogPage.categoryOptions();
        String main = data.text("category.main.name");
        String sub1 = data.text("category.sub1.name");
        String sub2 = data.text("category.sub2.name");
        assertTrue(groups.stream().anyMatch(g -> g.equalsIgnoreCase(main)),
                "Missing main category optgroup '" + main + "' in " + groups);
        assertTrue(options.stream().anyMatch(o -> o.contains(sub1)),
                "Missing subcategory '" + sub1 + "' in " + options);
        assertTrue(options.stream().anyMatch(o -> o.contains(sub2)),
                "Missing subcategory '" + sub2 + "' in " + options);
    }

    @When("the guest filters the M6 catalog by category {string}")
    public void filterCatalogByCategory(String category) {
        catalogPage.filterByCategory(category);
    }

    @Then("plants from all Indoor subcategories are displayed in the M6 catalog")
    public void assertIndoorSubcategoriesDisplayed() {
        List<String> names = catalogPage.plantNames();
        String sub1 = ctx.vars.get("sub1PlantName");
        String sub2 = ctx.vars.get("sub2PlantName");
        assertTrue(names.contains(sub1), "Missing subcategory 1 plant '" + sub1 + "' in " + names);
        assertTrue(names.contains(sub2), "Missing subcategory 2 plant '" + sub2 + "' in " + names);
    }

    @When("the guest sorts the M6 catalog by Price descending")
    public void sortCatalogPriceDesc() {
        catalogPage.sortByPriceDescending();
    }

    @Then("displayed M6 catalog prices are ordered from highest to lowest")
    public void assertPricesDescending() {
        List<Double> prices = catalogPage.plantPrices();
        assertTrue(prices.size() >= 2, "Expected at least 2 plants to verify price sorting");
        List<Double> expected = new ArrayList<>(prices);
        expected.sort(Collections.reverseOrder());
        assertEquals(expected, prices, "Catalog prices are not sorted descending: " + prices);
    }

    @When("the guest clicks Buy on the available M6 plant")
    public void guestClicksBuy() {
        catalogPage.clickBuyOnPlant(uiPlantName);
    }

    @Then("the M6 browser is redirected to {string}")
    public void assertRedirectedTo(String pathPart) {
        catalogPage.waitForUrl(pathPart);
        assertTrue(catalogPage.url().contains(pathPart),
                "Expected URL containing " + pathPart + ", got: " + catalogPage.url());
    }

    @Then("the M6 Buy Plant page is not displayed")
    public void assertNotOnBuyPage() {
        assertFalse(catalogPage.url().contains("/buy"),
                "Guest should not see Buy Plant page: " + catalogPage.url());
    }

    // ---------- Buy Plant UI steps (M6-UI-06..11) ----------

    @When("the client opens the M6 Buy Plant page for that plant")
    public void openBuyPageForUiPlant() {
        buyPage.show(uiPlantId);
    }

    @When("the client opens M6 path {string}")
    public void openClientUrl(String path) {
        buyPage.open(path);
    }

    @Then("the M6 Buy Plant page shows plant name, unit price {string}, and available stock {int}")
    public void assertBuyPageInfo(String expectedPrice, int expectedStock) {
        assertEquals(uiPlantName, buyPage.getPlantName());
        assertEquals(expectedPrice, buyPage.getUnitPrice());
        assertEquals(expectedStock, buyPage.getAvailableStock());
    }

    @Then("the M6 quantity input defaults to {int} and total price is {string}")
    public void assertDefaultQtyAndTotal(int expectedQty, String expectedTotal) {
        assertEquals(String.valueOf(expectedQty), buyPage.getQuantityValue());
        assertEquals(expectedTotal, buyPage.getTotalPrice());
    }

    @When("the client changes the M6 buy quantity to {int}")
    public void changeBuyQuantity(int qty) {
        buyPage.setQuantity(qty);
    }

    @Then("the displayed M6 total price updates to {string}")
    public void assertTotalUpdated(String expectedTotal) {
        buyPage.waitTotalPrice(expectedTotal);
    }

    @When("the client clicks Cancel on the M6 Buy Plant page")
    public void clickCancelOnBuyPage() {
        buyPage.clickCancel();
    }

    @Then("the browser returns to the M6 Plant Details page")
    public void assertReturnedToDetails() {
        detailsPage.waitForUrl("/client/plants/" + uiPlantId);
        assertFalse(detailsPage.url().contains("/buy"),
                "Expected Plant Details URL without /buy: " + detailsPage.url());
    }

    @When("the client enters M6 quantity {int} and clicks Confirm Purchase")
    public void enterQtyAndConfirm(int qty) {
        buyPage.setQuantity(qty);
        buyPage.clickConfirmPurchase();
    }

    @Then("the M6 page alert {string} is displayed")
    public void assertAlertDisplayed(String expectedMessage) {
        alerts.waitAlert(expectedMessage);
    }

    @Then("the purchased M6 plant is listed in My Purchases")
    public void assertPurchasedPlantListed() {
        purchasesPage.waitForPlant(uiPlantName);
    }

    @Then("the M6 Buy Plant page displays {string}")
    public void assertBuyPageDisplays(String expected) {
        buyPage.waitMessageVisible(expected);
    }

    @Then("the M6 Confirm Purchase button is disabled")
    public void assertConfirmDisabled() {
        assertFalse(buyPage.isConfirmEnabled(), "Confirm Purchase should be disabled for out-of-stock plant");
    }

    @Then("the M6 Buy Plant page stays open and displays {string}")
    public void assertBuyPageStaysAndDisplays(String expected) {
        assertTrue(buyPage.url().contains("/buy"), "Expected to stay on Buy Plant page: " + buyPage.url());
        buyPage.waitMessageVisible(expected);
    }

    // ---------- My Purchases UI steps (M6-UI-12, 13, 15) ----------

    @When("the client navigates to M6 My Purchases")
    public void openMyPurchases() {
        purchasesPage.show();
    }

    @When("a guest navigates directly to M6 path {string}")
    public void guestNavigatesDirectly(String path) {
        purchasesPage.open(path);
    }

    @Then("only the M6 UI primary client's purchases are listed newest first")
    public void assertUiPrimaryPurchasesNewestFirst() {
        List<String> names = purchasesPage.plantNamesInOrder();
        assertEquals(List.of(secondPurchasePlant, firstPurchasePlant), names,
                "Expected only primary client's purchases newest first, got: " + names);
        assertFalse(names.contains(otherPurchasePlant),
                "Privacy violation: other client's purchase appeared in UI: " + names);
    }

    @Then("each M6 purchase row shows plant name, quantity, unit price at purchase time, total price, and date")
    public void assertUiPurchaseColumns() {
        assertTrue(purchasesPage.everyRowHasRequiredColumns(), "One or more purchase rows are missing required data");
        assertEquals(data.text("price.standard"), purchasesPage.unitPriceForPlant(firstPurchasePlant),
                "Unit price should reflect the price at the time of purchase");
    }

    @Then("no edit or cancel option is available on M6 My Purchases")
    public void assertNoEditOrCancel() {
        assertFalse(purchasesPage.hasEditOrCancelAction(), "My Purchases must not offer edit or cancel options");
    }

    @Then("M6 My Purchases displays {string}")
    public void assertMyPurchasesEmpty(String expected) {
        purchasesPage.waitEmptyMessage(expected);
    }
}
