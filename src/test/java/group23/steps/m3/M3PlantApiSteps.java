package group23.steps.m3;

import java.util.Map;

import org.junit.jupiter.api.Assertions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class M3PlantApiSteps {

    private static final String BASE_URL = "http://localhost:8080";
    private String token;
    private int mainCatId;
    private int subCatId;
    private int lastPlantId;
    private String lastPlantName;
    private Response response;

    @Given("Admin is authenticated via API")
    public void adminIsAuthenticatedViaApi() {
        RestAssured.baseURI = BASE_URL;
        Response loginRes = given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"admin\",\"password\":\"Admin@123\"}")
                .when()
                .post("/api/admin/auth/login");
        Assertions.assertEquals(200, loginRes.statusCode());
        token = loginRes.jsonPath().getString("data.token");
    }

    @Given("Main category {string} and sub-category {string} exist")
    public void categoriesExist(String mainName, String subName) {
        mainCatId = findOrCreateCategory(mainName, null);
        subCatId = findOrCreateCategory(subName, mainCatId);
    }

    private int findOrCreateCategory(String name, Integer parentId) {
        Response res = given()
                .header("Authorization", "Bearer " + token)
                .queryParam("search", name)
                .queryParam("size", 100)
                .when()
                .get("/api/admin/categories");

        var items = res.jsonPath().getList("data.content", Map.class);
        if (items != null) {
            for (Map item : items) {
                if (name.equalsIgnoreCase(String.valueOf(item.get("name")))) {
                    return ((Number) item.get("id")).intValue();
                }
            }
        }
        String body = (parentId == null)
                ? String.format("{\"name\":\"%s\"}", name)
                : String.format("{\"name\":\"%s\",\"parentId\":%d}", name, parentId);
        Response createRes = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/admin/categories");
        return createRes.jsonPath().getInt("data.id");
    }

    @When("Admin sends POST plant with unique name {string}, price {string}, quantity {string} in sub-category")
    public void sendPostUniquePlant(String prefix, String price, String qty) {
        lastPlantName = prefix + "_" + (System.currentTimeMillis() % 100000);
        String body = String.format("{\"name\":\"%s\",\"price\":%s,\"quantity\":%s,\"categoryId\":%d}",
                lastPlantName, price, qty, subCatId);
        response = postPlant(body);
        if (response.statusCode() == 201) {
            lastPlantId = response.jsonPath().getInt("data.id");
        }
    }

    @Given("A plant exists with unique name {string} in sub-category")
    public void plantExists(String prefix) {
        sendPostUniquePlant(prefix, "12.50", "10");
        Assertions.assertEquals(201, response.statusCode());
    }

    @When("Admin sends POST plant with raw body {string}")
    public void sendPostRaw(String rawBody) {
        String uniqueZero = "ZeroPl_" + (System.currentTimeMillis() % 100000);
        String body = rawBody
                .replace("SUB_ID", String.valueOf(subCatId))
                .replace("MAIN_ID", String.valueOf(mainCatId))
                .replace("UNIQUE_ZERO", uniqueZero);
        response = postPlant(body);
    }

    @When("Admin sends POST plant with uppercase duplicate of last plant")
    public void sendDuplicatePlant() {
        String body = String.format("{\"name\":\"%s\",\"price\":10,\"quantity\":5,\"categoryId\":%d}",
                lastPlantName.toUpperCase(), subCatId);
        response = postPlant(body);
    }

    @When("Admin sends PUT to update last plant with price 10.500 and quantity 10")
    public void updateLastPlant() {
        String body = String.format("{\"name\":\"%s\",\"price\":10.500,\"quantity\":10,\"categoryId\":%d}",
                lastPlantName, subCatId);
        response = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .put("/api/admin/plants/" + lastPlantId);
    }

    @Given("A sale of quantity 1 is created for the last plant")
    public void createSaleForLastPlant() {
        Response saleRes = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(String.format("{\"plantId\":%d,\"quantity\":1}", lastPlantId))
                .when()
                .post("/api/admin/sales");
        Assertions.assertEquals(201, saleRes.statusCode());
    }

    @When("Admin sends DELETE for the last plant")
    public void deleteLastPlant() {
        response = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/api/admin/plants/" + lastPlantId);
    }

    @Then("API response status should be {int}")
    public void assertStatus(int expectedStatus) {
        Assertions.assertEquals(expectedStatus, response.statusCode());
    }

    @Then("API response message should be {string}")
    public void assertMessage(String expectedMessage) {
        Assertions.assertEquals(expectedMessage, response.jsonPath().getString("message"));
    }

    @Then("API response data price should be {double} and quantity should be {int}")
    public void assertPriceAndQty(double expectedPrice, int expectedQty) {
        Assertions.assertEquals(expectedPrice, response.jsonPath().getDouble("data.price"), 0.001);
        Assertions.assertEquals(expectedQty, response.jsonPath().getInt("data.quantity"));
    }

    @Then("API field error {string} should be {string}")
    public void assertFieldError(String field, String expectedError) {
        Assertions.assertEquals(expectedError, response.jsonPath().getString("errors." + field));
    }

    @Then("API errors object should contain only {int} field error")
    public void assertErrorsCount(int expectedCount) {
        Map<String, Object> errors = response.jsonPath().getMap("errors");
        Assertions.assertNotNull(errors, "Expected errors map");
        Assertions.assertEquals(expectedCount, errors.size());
    }

    @Then("The last plant should still exist via API")
    public void assertLastPlantStillExists() {
        Response getRes = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/admin/plants/" + lastPlantId);
        Assertions.assertEquals(200, getRes.statusCode(), "Plant should still exist after blocked delete");
    }

    private Response postPlant(String body) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/admin/plants");
    }
}