package group23.steps.common;

import group23.api.common.AuthApi;
import group23.base.BaseApi;
import group23.context.TestContext;
import group23.utils.Names;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import static org.junit.jupiter.api.Assertions.*;

/** Steps used by both M4 and M5 API features. */
public class CommonApiSteps {
    private final TestContext ctx;

    public CommonApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("the admin is logged in")
    public void adminLoggedIn() {
        Response r = AuthApi.adminLogin();
        ctx.adminToken = r.jsonPath().getString("data.token");
        ctx.adminId = r.jsonPath().getString("data.user.id");
        ctx.vars.put("adminId", ctx.adminId);
    }

    @Given("a new active client exists")
    public void newClient() {
        ctx.clientName = Names.unique("cl_");
        ctx.clientId = AuthApi.registerClient(ctx.clientName);
        ctx.vars.put("client", ctx.clientName);
        ctx.vars.put("CLIENT", ctx.clientName.toUpperCase());
        ctx.vars.put("clientId", ctx.clientId);
    }

    @Given("the client is logged in")
    public void clientLoggedIn() {
        ctx.clientToken = AuthApi.clientToken(ctx.clientName);
    }

    private String token(String who) {
        return switch (who) {
            case "admin" -> ctx.adminToken;
            case "client" -> ctx.clientToken;
            case "guest" -> null;
            default -> throw new IllegalArgumentException("Unknown role: " + who);
        };
    }

    @When("the {word} sends {word} {string}")
    public void send(String who, String method, String path) {
        ctx.response = BaseApi.request(token(who)).request(method, ctx.fill(path));
    }

    @When("the {word} sends {word} {string} with body:")
    public void sendWithBody(String who, String method, String path, String body) {
        ctx.response = BaseApi.request(token(who)).body(ctx.fill(body)).request(method, ctx.fill(path));
    }

    @Then("the status code is {int}")
    public void status(int code) {
        assertEquals(code, ctx.response.statusCode(), ctx.response.asString());
    }

    @Then("the message is {string}")
    public void message(String expected) {
        assertEquals(expected, ctx.response.jsonPath().getString("message"), ctx.response.asString());
    }
}
