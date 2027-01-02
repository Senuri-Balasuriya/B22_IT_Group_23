package group23.steps.m2;

import group23.api.common.AuthApi;
import group23.api.m2.CategoryApi;
import group23.context.TestContext;
import group23.utils.Names;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

public class M2ApiSteps {
    private final TestContext ctx;
    private int mainId, subId, unusedId;
    private String mainName, subName, unusedName, outdoorName, searchName, searchQuery;

    public M2ApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("the M2 admin is logged in")
    public void login() {
        ctx.adminToken = AuthApi.adminToken();
    }

    @Given("M2 main category {string} and sub-category {string} exist")
    public void categoriesExist(String main, String sub) {
        mainName = uniqueCategoryName(main);
        subName = uniqueCategoryName(sub);
        mainId = createCategory(mainName, null);
        subId = createCategory(subName, mainId);
        ctx.vars.put("mainId", String.valueOf(mainId));
        ctx.vars.put("subId", String.valueOf(subId));
        ctx.vars.put("mainName", mainName);
        ctx.vars.put("subName", subName);
        ctx.vars.put("mainNameUpper", mainName.toUpperCase());
        searchName = Names.unique("a");
        searchQuery = "A" + searchName.substring(1, 8);
        createCategory(searchName, null);
        ctx.vars.put("searchName", searchName);
        ctx.vars.put("searchQuery", searchQuery);
    }

    private String uniqueCategoryName(String prefix) {
        String shortPrefix = prefix.substring(0, Math.min(prefix.length(), 4));
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        return shortPrefix + suffix;
    }

    @Given("an unused M2 category exists")
    public void unusedCategory() {
        unusedName = uniqueCategoryName("Unused");
        unusedId = createCategory(unusedName, null);
        ctx.vars.put("unusedId", String.valueOf(unusedId));
        ctx.vars.put("unusedName", unusedName);
    }

    private int createCategory(String name, Integer parentId) {
        Response response = CategoryApi.create(ctx.adminToken, name, parentId);
        assertEquals(201, response.statusCode(), response.asString());
        return response.jsonPath().getInt("data.id");
    }

    @When("the M2 admin creates main category {string}")
    public void createMain(String name) {
        String unique = uniqueCategoryName(name);
        ctx.response = CategoryApi.create(ctx.adminToken, unique, null);
        ctx.vars.put("createdName", unique);
    }

    @When("the M2 admin creates a unique category with a 10-character name")
    public void createTenCharacterName() {
        ctx.response = CategoryApi.create(ctx.adminToken, uniqueCategoryName("ABCDEF"), null);
    }

    @When("the M2 admin creates sub-category {string} under the M2 main category")
    public void createSub(String name) {
        ctx.response = CategoryApi.create(ctx.adminToken, uniqueCategoryName(name), mainId);
    }

    @When("the M2 admin creates category without a name")
    public void createWithoutName() {
        ctx.response = CategoryApi.create(ctx.adminToken, null, null);
    }

    @When("the M2 admin sends category payload {string}")
    public void categoryPayload(String payload) {
        payload = ctx.fill(payload)
                .replace("MAIN_ID", String.valueOf(mainId))
                .replace("SUB_ID", String.valueOf(subId))
                .replace("UNUSED_ID", String.valueOf(unusedId));
        ctx.response = io.restassured.RestAssured.given()
                .header("Authorization", "Bearer " + ctx.adminToken)
                .contentType(io.restassured.http.ContentType.JSON)
                .body(payload)
                .post("/api/admin/categories");
    }

    @When("the M2 admin searches categories for {string}")
    public void search(String text) {
        ctx.response = CategoryApi.list(ctx.adminToken, "?search=" + ctx.fill(text) + "&size=100");
    }

    @When("the M2 admin updates the M2 main category with itself as parent")
    public void updateSelfParent() {
        ctx.response = CategoryApi.update(ctx.adminToken, mainId, mainName, mainId);
    }

    @When("the M2 admin creates the M2 sub-category name under an Outdoor category")
    public void createSameNameUnderOutdoor() {
        outdoorName = uniqueCategoryName("Outdoor");
        int outdoorId = createCategory(outdoorName, null);
        ctx.response = CategoryApi.create(ctx.adminToken, subName, outdoorId);
    }

    @When("the M2 admin lists categories with page {int}")
    public void listPage(int page) {
        ctx.response = CategoryApi.list(ctx.adminToken, "?page=" + page);
    }

    @When("the M2 admin deletes the unused category")
    public void deleteUnused() {
        ctx.response = CategoryApi.delete(ctx.adminToken, unusedId);
    }

    @When("the M2 admin gets the unused category")
    public void getUnused() {
        ctx.response = CategoryApi.get(ctx.adminToken, unusedId);
    }

    @When("the M2 admin deletes the M2 main category")
    public void deleteMain() {
        ctx.response = CategoryApi.delete(ctx.adminToken, mainId);
    }

    @Then("the M2 status is {int}")
    public void status(int code) {
        assertEquals(code, ctx.response.statusCode(), ctx.response.asString());
    }

    @Then("the M2 status is {int} or {int}")
    public void statusEither(int first, int second) {
        int actual = ctx.response.statusCode();
        assertTrue(actual == first || actual == second,
                "Expected " + first + " or " + second + ", but was " + actual + ": " + ctx.response.asString());
    }

    @Then("the M2 created category is returned")
    public void createdCategoryReturned() {
        assertEquals(ctx.vars.get("createdName"), ctx.response.jsonPath().getString("data.name"),
                ctx.response.asString());
        assertTrue(ctx.response.jsonPath().getInt("data.id") > 0, ctx.response.asString());
    }

    @Then("the M2 created category has the M2 main category as parent")
    public void createdCategoryHasParent() {
        assertEquals(mainId, ctx.response.jsonPath().getInt("data.parentId"), ctx.response.asString());
        assertEquals(mainName, ctx.response.jsonPath().getString("data.parentName"), ctx.response.asString());
    }

    @Then("the M2 category message is {string}")
    public void message(String message) {
        assertEquals(message, ctx.response.jsonPath().getString("message"), ctx.response.asString());
    }

    @Then("the M2 category name error is {string}")
    public void nameError(String error) {
        assertEquals(error, ctx.response.jsonPath().getString("errors.name"), ctx.response.asString());
    }

    @Then("the M2 category {string} error or message is {string}")
    public void fieldErrorOrMessage(String field, String expected) {
        String fieldError = ctx.response.jsonPath().getString("errors." + field);
        String message = ctx.response.jsonPath().getString("message");
        assertTrue(expected.equals(fieldError) || expected.equals(message)
                        || (message != null && message.contains(expected))
                        || ctx.response.asString().contains(expected),
                ctx.response.asString());
    }

    @Then("the M2 category message contains {string}")
    public void messageContains(String text) {
        String message = ctx.response.jsonPath().getString("message");
        assertTrue(message != null && message.contains(text),
                ctx.response.asString());
    }

    @Then("the M2 main category still exists")
    public void mainStillExists() {
        Response getResponse = CategoryApi.get(ctx.adminToken, mainId);
        assertEquals(200, getResponse.statusCode(), getResponse.asString());
    }

    @Then("the M2 category {string} error is {string}")
    public void fieldError(String field, String error) {
        assertEquals(error, ctx.response.jsonPath().getString("errors." + field), ctx.response.asString());
    }

    @Then("the M2 category result includes {string}")
    public void includes(String name) {
        String resolved = ctx.fill(name);
        assertTrue(ctx.response.asString().toLowerCase().contains(resolved.toLowerCase()),
                ctx.response.asString());
    }

    @Then("the M2 category result does not include {string}")
    public void doesNotInclude(String name) {
        List<String> names = ctx.response.jsonPath().getList("data.content.name", String.class);
        assertNotNull(names, ctx.response.asString());
        assertFalse(names.contains(ctx.fill(name)), ctx.response.asString());
    }

    @Then("the M2 category result is no longer found")
    public void notFound() {
        assertEquals(404, ctx.response.statusCode(), ctx.response.asString());
    }
}
