package group23.steps.m6;

import group23.api.common.AuthApi;
import group23.api.common.CatalogApi;
import group23.api.m6.ClientCatalogApi;
import group23.context.TestContext;
import group23.utils.TestData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/** Step definitions for M6 API scenarios (M6-API-01 through M6-API-15). */
public class M6ApiSteps {
    private final TestContext ctx;
    private final TestData data = new TestData("m6/catalog.properties");

    private int m6PlantId;
    private String m6PlantName;
    private String sub1PlantName;
    private String sub2PlantName;
    private String outsideCategoryPlantName;
    private String firstPurchasePlant;
    private String secondPurchasePlant;
    private String otherClientPlant;

    public M6ApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    private String ensureAdminToken() {
        if (ctx.adminToken == null) {
            ctx.adminToken = AuthApi.adminToken();
        }
        return ctx.adminToken;
    }

    private int ensureSubCategory(String mainName, String subName) {
        String admin = ensureAdminToken();
        int mainId = ClientCatalogApi.findOrCreateCategory(admin, mainName, null);
        return ClientCatalogApi.findOrCreateCategory(admin, subName, mainId);
    }

    private String plantNameForStock(int stock) {
        if (stock == 0) return data.text("plant.buy.zero");
        if (stock <= 3) return data.text("plant.buy.low");
        return data.text("plant.buy.in.stock");
    }

    private int ensureNamedPlant(String name, int categoryId, double price, int stock) {
        m6PlantName = name;
        m6PlantId = ClientCatalogApi.ensurePlant(ensureAdminToken(), name, categoryId, price, stock);
        ctx.vars.put("m6PlantId", String.valueOf(m6PlantId));
        ctx.vars.put("m6PlantName", m6PlantName);
        return m6PlantId;
    }

    // ---------- Setup steps ----------

    @Given("at least {int} plants exist for M6 catalog")
    public void ensureMinimumPlants(int minCount) {
        String admin = ensureAdminToken();
        Response r = ClientCatalogApi.getPublicPlants(Map.of("size", 100));
        r.then().statusCode(200);
        List<Map<String, Object>> items = ClientCatalogApi.extractContent(r);
        int existing = items == null ? 0 : items.size();
        if (existing < minCount) {
            int subId = ensureSubCategory(data.text("category.main.name"), data.text("category.sub1.name"));
            String[] seedNames = data.text("plant.seed.names").split(",");
            for (int i = 0; i < seedNames.length && existing < minCount; i++) {
                String name = seedNames[i].trim();
                if (ClientCatalogApi.findPlantIdByName(admin, name) == null) {
                    CatalogApi.createPlant(admin, name, subId,
                            data.number("price.standard"), (int) data.number("stock.in.stock"));
                    existing++;
                }
            }
        }
    }

    @Given("an M6 aloe test plant exists")
    public void createAloeAndControlPlants() {
        int subId = ensureSubCategory(data.text("category.main.name"), data.text("category.sub1.name"));
        ensureNamedPlant(data.text("plant.aloe"), subId,
                data.number("price.standard"), (int) data.number("stock.in.stock"));
        ClientCatalogApi.ensurePlant(ensureAdminToken(), data.text("plant.fern"), subId,
                data.number("price.standard"), (int) data.number("stock.in.stock"));
    }

    @Given("an Indoor main category exists with plants in two subcategories")
    public void createIndoorSubcategoryPlants() {
        String admin = ensureAdminToken();
        int indoorId = ClientCatalogApi.findOrCreateCategory(admin, data.text("category.main.name"), null);
        int sub1Id = ClientCatalogApi.findOrCreateCategory(admin, data.text("category.sub1.name"), indoorId);
        int sub2Id = ClientCatalogApi.findOrCreateCategory(admin, data.text("category.sub2.name"), indoorId);
        int otherMainId = ClientCatalogApi.findOrCreateCategory(admin, data.text("category.other.name"), null);
        int otherSubId = ClientCatalogApi.findOrCreateCategory(admin, data.text("category.other.sub.name"), otherMainId);

        sub1PlantName = data.text("plant.indoor.sub1");
        sub2PlantName = data.text("plant.indoor.sub2");
        outsideCategoryPlantName = data.text("plant.outdoor");

        ClientCatalogApi.ensurePlant(admin, sub1PlantName, sub1Id, 12.00, 10);
        ClientCatalogApi.ensurePlant(admin, sub2PlantName, sub2Id, 18.00, 10);
        ClientCatalogApi.ensurePlant(admin, outsideCategoryPlantName, otherSubId, 22.00, 10);

        ctx.vars.put("indoorCategoryId", String.valueOf(indoorId));
        ctx.vars.put("sub1PlantName", sub1PlantName);
        ctx.vars.put("sub2PlantName", sub2PlantName);
    }

    @Given("at least {int} M6 plants exist with different prices")
    public void ensurePlantsWithDifferentPrices(int minCount) {
        String admin = ensureAdminToken();
        int subId = ensureSubCategory(data.text("category.main.name"), data.text("category.sub1.name"));
        ClientCatalogApi.ensurePlant(admin, data.text("plant.price.low"), subId, 5.00, 10);
        ClientCatalogApi.ensurePlant(admin, data.text("plant.price.mid"), subId, 20.00, 10);
        ClientCatalogApi.ensurePlant(admin, data.text("plant.price.high"), subId, 75.00, 10);
    }

    @Given("an M6 plant exists with stock {int} and price {double}")
    public void createPlantWithStockAndPrice(int stock, double price) {
        int subId = ensureSubCategory(data.text("category.main.name"), data.text("category.sub1.name"));
        ensureNamedPlant(plantNameForStock(stock), subId, price, stock);
    }

    @Given("an M6 primary client with two purchases exists")
    public void createPrimaryClientWithTwoPurchases() {
        String admin = ensureAdminToken();
        ctx.clientName = ClientCatalogApi.registerRealisticClient(admin, data.text("client.api.base"));
        ctx.clientToken = AuthApi.clientToken(ctx.clientName);

        int subId = ensureSubCategory(data.text("category.main.name"), data.text("category.sub1.name"));
        firstPurchasePlant = data.text("plant.purchase.first");
        int p1 = ClientCatalogApi.ensurePlant(admin, firstPurchasePlant, subId, 10.00, 10);
        CatalogApi.buy(ctx.clientToken, p1, 1);

        try {
            Thread.sleep(1100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        secondPurchasePlant = data.text("plant.purchase.second");
        int p2 = ClientCatalogApi.ensurePlant(admin, secondPurchasePlant, subId, 15.00, 10);
        CatalogApi.buy(ctx.clientToken, p2, 2);
    }

    @Given("another client {string} with a purchase exists")
    public void createOtherClientWithPurchase(String preferredUsername) {
        String admin = ensureAdminToken();
        String otherToken;
        Response loginAttempt = AuthApi.loginAttempt(preferredUsername);
        if (loginAttempt.statusCode() == 200) {
            otherToken = loginAttempt.jsonPath().getString("data.token");
        } else {
            String otherUser = ClientCatalogApi.registerRealisticClient(admin, preferredUsername);
            otherToken = AuthApi.clientToken(otherUser);
        }

        int subId = ensureSubCategory(data.text("category.main.name"), data.text("category.sub1.name"));
        otherClientPlant = data.text("plant.purchase.other");
        int pOther = ClientCatalogApi.ensurePlant(admin, otherClientPlant, subId, 20.00, 10);
        CatalogApi.buy(otherToken, pOther, 1);
    }

    // ---------- Request steps ----------

    @When("the guest sends GET {string} with invalid bearer token {string}")
    public void sendWithInvalidToken(String path, String badToken) {
        ctx.response = ClientCatalogApi.request(badToken).get(ctx.fill(path));
    }

    // ---------- Assertions: Catalog (M6-API-01..07) ----------

    @Then("the M6 catalog contains at most {int} plants")
    public void assertCatalogMaxSize(int maxSize) {
        List<Map<String, Object>> items = ClientCatalogApi.extractContent(ctx.response);
        assertNotNull(items, "Expected data.content list in response: " + ctx.response.asString());
        assertFalse(items.isEmpty(), "Expected at least one plant in catalog: " + ctx.response.asString());
        assertTrue(items.size() <= maxSize,
                "Expected at most " + maxSize + " plants, got " + items.size() + ": " + ctx.response.asString());
    }

    @Then("the M6 catalog plants are sorted by name ascending")
    public void assertSortedByNameAscending() {
        List<Map<String, Object>> items = ClientCatalogApi.extractContent(ctx.response);
        assertNotNull(items, "Expected data.content list in response: " + ctx.response.asString());
        List<String> names = items.stream()
                .map(m -> String.valueOf(m.get("name")))
                .toList();
        List<String> sorted = new ArrayList<>(names);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals(sorted, names, "Catalog plants are not sorted by name ascending: " + names);
    }

    @Then("the M6 catalog plants are sorted by price descending")
    public void assertSortedByPriceDescending() {
        List<Map<String, Object>> items = ClientCatalogApi.extractContent(ctx.response);
        assertNotNull(items, "Expected data.content list in response: " + ctx.response.asString());
        assertTrue(items.size() >= 3,
                "Expected at least 3 plants to verify price sorting, got " + items.size() + ": " + ctx.response.asString());
        List<BigDecimal> prices = items.stream()
                .map(m -> {
                    assertNotNull(m.get("price"), "Missing price field in plant item: " + m);
                    return new BigDecimal(String.valueOf(m.get("price")));
                })
                .toList();
        List<BigDecimal> sorted = new ArrayList<>(prices);
        sorted.sort(Comparator.reverseOrder());
        assertEquals(sorted, prices, "Catalog plants are not sorted by price descending: " + prices);
    }

    @Then("every returned M6 plant name contains {string} ignoring case")
    public void assertNamesContain(String keyword) {
        List<Map<String, Object>> items = ClientCatalogApi.extractContent(ctx.response);
        assertNotNull(items, "Expected data.content list in response: " + ctx.response.asString());
        assertFalse(items.isEmpty(), "Expected at least one matching plant for '" + keyword + "'");
        String lower = keyword.toLowerCase(Locale.ROOT);
        for (Map<String, Object> item : items) {
            String name = String.valueOf(item.get("name"));
            assertTrue(name.toLowerCase(Locale.ROOT).contains(lower),
                    "Plant name '" + name + "' does not contain '" + keyword + "'");
        }
    }

    @Then("only plants from Indoor subcategories are returned")
    public void assertOnlyIndoorSubcategoriesReturned() {
        List<Map<String, Object>> items = ClientCatalogApi.extractContent(ctx.response);
        assertNotNull(items, "Expected data.content list in response: " + ctx.response.asString());
        List<String> names = items.stream().map(m -> String.valueOf(m.get("name"))).toList();
        assertTrue(names.contains(sub1PlantName), "Missing subcategory 1 plant '" + sub1PlantName + "' in " + names);
        assertTrue(names.contains(sub2PlantName), "Missing subcategory 2 plant '" + sub2PlantName + "' in " + names);
        assertFalse(names.contains(outsideCategoryPlantName),
                "Non-Indoor plant '" + outsideCategoryPlantName + "' should not be returned in " + names);
    }

    @Then("the M6 public plant stock status is {string}")
    public void assertPublicStockStatus(String expectedLabel) {
        String actualLabel = ctx.response.jsonPath().getString("data.stockLabel");
        assertEquals(expectedLabel, actualLabel,
                "Unexpected data.stockLabel in response: " + ctx.response.asString());
    }

    @Then("the M6 exact stock quantity is not exposed")
    public void assertStockQuantityNotExposed() {
        assertNull(ctx.response.jsonPath().get("data.availableQuantity"),
                "data.availableQuantity must not be exposed: " + ctx.response.asString());
        assertNull(ctx.response.jsonPath().get("data.quantity"),
                "data.quantity must not be exposed: " + ctx.response.asString());
    }

    @Then("the M6 exact stock quantity {int} is exposed")
    public void assertExactStockQuantityExposed(int expectedQty) {
        Integer actual = ctx.response.jsonPath().get("data.availableQuantity");
        assertNotNull(actual, "Expected data.availableQuantity in response: " + ctx.response.asString());
        assertEquals(expectedQty, actual, ctx.response.asString());
    }

    @Then("the M6 response is handled as guest")
    public void assertHandledAsGuest() {
        List<Map<String, Object>> items = ClientCatalogApi.extractContent(ctx.response);
        assertNotNull(items, "Expected catalog data.content for guest handling: " + ctx.response.asString());
        for (Map<String, Object> item : items) {
            String status = String.valueOf(item.get("stockStatus"));
            if ("IN_STOCK".equals(status) || "OUT_OF_STOCK".equals(status)) {
                assertNull(item.get("availableQuantity"),
                        "Guest view must not expose availableQuantity for " + item);
            }
        }
    }

    // ---------- Assertions: Buy Plant (M6-API-08..12) ----------

    @Then("the M6 buy info shows plant name, unit price {double}, and available stock {int}")
    public void assertBuyInfo(double expectedPrice, int expectedStock) {
        assertEquals(m6PlantName, ctx.response.jsonPath().getString("data.plantName"), ctx.response.asString());
        String priceStr = ctx.response.jsonPath().getString("data.unitPrice");
        assertNotNull(priceStr, "Missing data.unitPrice in buy-info: " + ctx.response.asString());
        assertEquals(0, BigDecimal.valueOf(expectedPrice).compareTo(new BigDecimal(priceStr)),
                "Unexpected data.unitPrice: " + ctx.response.asString());
        assertEquals(expectedStock, ctx.response.jsonPath().getInt("data.availableStock"), ctx.response.asString());
    }

    @Then("the M6 purchase total price is {double}")
    public void assertPurchaseTotal(double expectedTotal) {
        String totalStr = ctx.response.jsonPath().getString("data.totalPrice");
        assertNotNull(totalStr, "Missing data.totalPrice in purchase response: " + ctx.response.asString());
        assertEquals(0, BigDecimal.valueOf(expectedTotal).compareTo(new BigDecimal(totalStr)),
                "Unexpected data.totalPrice: " + ctx.response.asString());
    }

    @Then("the M6 plant stock via Admin API is {int}")
    public void assertAdminPlantStock(int expectedStock) {
        int plantId = Integer.parseInt(ctx.vars.getOrDefault("m6PlantId", String.valueOf(m6PlantId)));
        int actual = ClientCatalogApi.getAdminPlantStock(ensureAdminToken(), plantId);
        assertEquals(expectedStock, actual, "Unexpected stock in Admin API for plant " + plantId);
    }

    @Then("admin sales lists the M6 purchase for the client username")
    public void assertAdminSalesListsClient() {
        List<Map<String, Object>> sales = ClientCatalogApi.extractContent(ctx.response);
        assertNotNull(sales, "Expected data.content in admin sales response: " + ctx.response.asString());
        boolean found = sales.stream().anyMatch(s ->
                ctx.clientName.equals(String.valueOf(s.get("customer")))
                        && m6PlantName.equals(String.valueOf(s.get("plantName"))));
        assertTrue(found, "Sale for customer '" + ctx.clientName + "' and plant '" + m6PlantName
                + "' not found in admin sales: " + ctx.response.asString());
    }

    // ---------- Assertions: My Purchases (M6-API-13) ----------

    @Then("only the M6 primary client's purchases are returned newest first")
    public void assertPrimaryPurchasesNewestFirst() {
        List<Map<String, Object>> purchases = ClientCatalogApi.extractContent(ctx.response);
        assertNotNull(purchases, "Expected data.content in purchases response: " + ctx.response.asString());
        assertEquals(2, purchases.size(), "Expected exactly 2 purchases for " + ctx.clientName + ": " + purchases);

        assertEquals(secondPurchasePlant, String.valueOf(purchases.get(0).get("plantName")),
                "Newest purchase should appear first");
        assertEquals(firstPurchasePlant, String.valueOf(purchases.get(1).get("plantName")),
                "Older purchase should appear second");

        String d0 = String.valueOf(purchases.get(0).get("purchaseDate"));
        String d1 = String.valueOf(purchases.get(1).get("purchaseDate"));
        assertFalse(Instant.parse(d1).isAfter(Instant.parse(d0)),
                "Purchases are not sorted newest first: " + d0 + ", " + d1);
    }

    @Then("each M6 purchase has plant name, quantity, unit price, total price, and date")
    public void assertPurchaseFieldsPresent() {
        List<Map<String, Object>> purchases = ClientCatalogApi.extractContent(ctx.response);
        assertNotNull(purchases, "Expected data.content in purchases response: " + ctx.response.asString());
        for (Map<String, Object> p : purchases) {
            assertNotNull(p.get("plantName"), "Missing plantName: " + p);
            assertNotNull(p.get("quantity"), "Missing quantity: " + p);
            assertNotNull(p.get("unitPrice"), "Missing unitPrice: " + p);
            assertNotNull(p.get("totalPrice"), "Missing totalPrice: " + p);
            assertNotNull(p.get("purchaseDate"), "Missing purchaseDate: " + p);
        }
    }

    @Then("no M6 purchases belonging to the other client are returned")
    public void assertNoOtherClientPurchases() {
        List<Map<String, Object>> purchases = ClientCatalogApi.extractContent(ctx.response);
        assertNotNull(purchases, "Expected data.content in purchases response: " + ctx.response.asString());
        boolean leaked = purchases.stream()
                .anyMatch(p -> otherClientPlant.equals(String.valueOf(p.get("plantName"))));
        assertFalse(leaked, "Privacy violation: another client's purchase appeared in " + purchases);
    }
}
