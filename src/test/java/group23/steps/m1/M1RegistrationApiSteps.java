package group23.steps.m1;

import group23.api.common.AuthApi;
import group23.base.BaseApi;
import group23.context.TestContext;
import group23.utils.Names;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class M1RegistrationApiSteps {
    private final TestContext ctx;
    private String controlledUsername;
    private String controlledEmail;
    private String createdClientId;

    public M1RegistrationApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("a controlled API client account exists")
    public void controlledClient() {
        controlledUsername = Names.unique("m1_");
        controlledEmail = controlledUsername + "@test.com";
        createdClientId = AuthApi.registerClient(controlledUsername);
        ctx.vars.put("controlledUsername", controlledUsername);
        ctx.vars.put("controlledEmail", controlledEmail);
    }

    @When("the guest submits valid registration data")
    public void validRegistration() {
        String username = Names.unique("m1");
        Map<String, Object> body = validBody(username);
        ctx.response = BaseApi.request(null).body(body)
                .post("/api/client/public/auth/register");
        createdClientId = ctx.response.jsonPath().getString("data.id");
    }

    @When("the guest submits registration fields {string}")
    public void registrationFields(String fields) {
        ctx.response = BaseApi.request(null).body(fields)
                .post("/api/client/public/auth/register");
    }

    @When("the guest submits registration with email {string}")
    public void invalidEmail(String email) {
        ctx.response = register(Names.unique("m1"), "John Silva", email, "Pass1234", "Pass1234");
    }

    @When("the guest submits registration with username {string}")
    public void invalidUsername(String username) {
        ctx.response = register(username, "John Silva", Names.unique("m1") + "@test.com",
                "Pass1234", "Pass1234");
    }

    @When("the guest submits registration with password {string}")
    public void invalidPassword(String password) {
        ctx.response = register(Names.unique("m1"), "John Silva",
                Names.unique("m1") + "@test.com", password, password);
    }

    @When("the guest submits registration with password {string} and confirmation {string}")
    public void mismatch(String password, String confirmation) {
        ctx.response = register(Names.unique("m1"), "John Silva",
                Names.unique("m1") + "@test.com", password, confirmation);
    }

    @When("the guest submits registration with an email longer than 100 characters")
    public void longEmail() {
        String email = "a".repeat(92) + "@test.com";
        ctx.response = register(Names.unique("m1"), "John Silva", email, "Pass1234", "Pass1234");
    }

    @When("the guest submits registration with the controlled username and a different email")
    public void duplicateUsername() {
        if (controlledUsername == null) controlledClient();
        ctx.response = register(controlledUsername, "John Silva",
                Names.unique("m1") + "@test.com", "Pass1234", "Pass1234");
    }

    @When("the guest submits registration with the controlled email and a different username")
    public void duplicateEmail() {
        if (controlledUsername == null) controlledClient();
        ctx.response = register(Names.unique("m1"), "John Silva",
                controlledEmail, "Pass1234", "Pass1234");
    }

    @When("the guest submits registration with role {string}")
    public void roleInjection(String role) {
        String username = Names.unique("m1");
        Map<String, Object> body = validBody(username);
        body.put("role", role);
        ctx.response = BaseApi.request(null).body(body)
                .post("/api/client/public/auth/register");
        createdClientId = ctx.response.jsonPath().getString("data.id");
    }

    @Then("the response field {string} is true")
    public void trueField(String field) {
        assertTrue(ctx.response.jsonPath().getBoolean(field), ctx.response.asString());
    }

    @Then("the response field {string} is {string}")
    public void stringField(String field, String expected) {
        assertEquals(expected, ctx.response.jsonPath().getString(field), ctx.response.asString());
    }

    @Then("the response has no authentication token")
    public void noToken() {
        assertFalse(ctx.response.asString().matches("(?i).*([\"']?token[\"']?\\s*:).*"),
                ctx.response.asString());
    }

    @Then("the created account has role {string}")
    public void createdRole(String role) {
        assertEquals(role, ctx.response.jsonPath().getString("data.role"), ctx.response.asString());
    }

    @Then("the created account cannot obtain admin privileges")
    public void cannotAdmin() {
        assertEquals("CLIENT", ctx.response.jsonPath().getString("data.role"), ctx.response.asString());
        Response login = BaseApi.request(null)
                .body(Map.of("username", ctx.response.jsonPath().getString("data.username"),
                        "password", "Pass1234"))
                .post("/api/admin/auth/login");
        assertNotEquals(200, login.statusCode(), login.asString());
    }

    private Map<String, Object> validBody(String username) {
        String password = "Pass1234";
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", "John Silva");
        body.put("email", username + "@test.com");
        body.put("username", username);
        body.put("password", password);
        body.put("confirmPassword", password);
        return body;
    }

    private Response register(String username, String fullName, String email,
                              String password, String confirmation) {
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", fullName);
        body.put("email", email);
        body.put("username", username);
        body.put("password", password);
        body.put("confirmPassword", confirmation);
        return BaseApi.request(null).body(body).post("/api/client/public/auth/register");
    }
}
