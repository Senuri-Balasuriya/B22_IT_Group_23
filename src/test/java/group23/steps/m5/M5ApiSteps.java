package group23.steps.m5;

import group23.api.common.AuthApi;
import group23.api.common.CatalogApi;
import group23.context.TestContext;
import group23.utils.Names;
import group23.utils.TestData;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class M5ApiSteps {
    private final TestContext ctx;
    private final TestData data = new TestData("m5/users.properties");
    private String plantName, categoryPath;

    public M5ApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("a plant exists in a new sub-category")
    public void newPlant() {
        String main = Names.unique("M"), sub = Names.unique("S");
        int mainId = CatalogApi.createCategory(ctx.adminToken, main, null);
        int subId = CatalogApi.createCategory(ctx.adminToken, sub, mainId);
        plantName = Names.unique("Plant ");
        int plantId = CatalogApi.createPlant(ctx.adminToken, plantName, subId,
                data.number("plant.price"), (int) data.number("plant.stock"));
        ctx.vars.put("plantId", String.valueOf(plantId));
        categoryPath = main + " > " + sub;
    }

    @When("a client registers through the API without extra headers")
    public void registerPlain() {
        ctx.clientName = Names.unique("api_");
        ctx.response = AuthApi.registerPlain(ctx.clientName);
    }

    @When("that client logs in")
    public void plainLogin() {
        ctx.response = AuthApi.loginAttempt(ctx.clientName);
    }

    private List<String> column(String field) {
        List<String> values = ctx.response.jsonPath().getList("data.content." + field, String.class);
        assertNotNull(values, "No list in response: " + ctx.response.asString());
        return values;
    }

    @Then("the user list includes {string}")
    public void includes(String username) {
        assertTrue(column("username").contains(ctx.fill(username)), ctx.response.asString());
    }

    @Then("the user list does not include {string}")
    public void excludes(String username) {
        assertFalse(column("username").contains(ctx.fill(username)), ctx.response.asString());
    }

    @Then("only {string} is listed")
    public void onlyListed(String username) {
        assertEquals(List.of(ctx.fill(username)), column("username"), ctx.response.asString());
    }

    @Then("every listed user has status {string}")
    public void allStatus(String status) {
        List<String> statuses = column("status");
        assertFalse(statuses.isEmpty());
        assertTrue(statuses.stream().allMatch(status::equals), statuses.toString());
    }

    @Then("every listed email contains {string}")
    public void allEmails(String text) {
        List<String> emails = column("email");
        assertFalse(emails.isEmpty());
        assertTrue(emails.stream().allMatch(e -> e.toLowerCase().contains(text)), emails.toString());
    }

    @Then("the plant details are correct")
    public void plantDetails() {
        assertEquals(plantName, ctx.response.jsonPath().getString("data.name"));
        assertEquals(categoryPath, ctx.response.jsonPath().getString("data.categoryPath"));
        // Check the raw text, so that 12.5 does not pass as two decimals
        assertTrue(ctx.response.asString().contains("\"price\":" + data.text("plant.price")), ctx.response.asString());
    }
}
