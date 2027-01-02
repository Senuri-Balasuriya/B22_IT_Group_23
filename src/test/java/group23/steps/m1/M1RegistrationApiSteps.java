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
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class M1RegistrationApiSteps {
    private final TestContext ctx;
    private String controlledUsername;
    private String controlledEmail;
    private String lastRegisteredUsername;

    public M1RegistrationApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("a controlled API client account exists")
    public void controlledClient() {
        controlledUsername = Names.unique("m1_");
        controlledEmail = controlledUsername + "@test.com";
        AuthApi.registerClient(controlledUsername);
        ctx.vars.put("controlledUsername", controlledUsername);
        ctx.vars.put("controlledEmail", controlledEmail);
    }

    @When("the guest submits valid registration data")
    public void validRegistration() {
        lastRegisteredUsername = Names.unique("m1");
        Map<String, Object> body = validBody(lastRegisteredUsername);
        ctx.response = BaseApi.request(null).body(body)
                .post("/api/client/public/auth/register");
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

    @When("the guest submits registration with a 100-character email having {int} characters before \"@\"")
    public void exactHundredCharEmail(int localLength) {
        // Total = localLength + 1 ("@") + domainLength + 4 (".com") = 100
        String uniqueDigits = String.valueOf(Math.abs(Names.unique("e").hashCode()));
        String local = ("a".repeat(localLength) + uniqueDigits);
        local = local.substring(local.length() - localLength);
        int domainLength = 100 - localLength - 1 - 4;
        String email = local + "@" + "b".repeat(domainLength) + ".com";
        assertEquals(100, email.length(), "Test email must be exactly 100 characters");
        ctx.response = register(Names.unique("m1"), "John Silva", email, "Pass1234", "Pass1234");
    }

    @When("the guest submits registration with the controlled username in upper case and a different email")
    public void duplicateUsername() {
        if (controlledUsername == null) controlledClient();
        ctx.response = register(controlledUsername.toUpperCase(), "John Silva",
                Names.unique("m1") + "@test.com", "Pass1234", "Pass1234");
    }

    @When("the guest submits registration with the controlled email in upper case and a different username")
    public void duplicateEmail() {
        if (controlledUsername == null) controlledClient();
        ctx.response = register(Names.unique("m1"), "John Silva",
                controlledEmail.toUpperCase(), "Pass1234", "Pass1234");
    }

    @When("the guest submits registration with role {string}")
    public void roleInjection(String role) {
        lastRegisteredUsername = Names.unique("m1");
        Map<String, Object> body = validBody(lastRegisteredUsername);
        body.put("role", role);
        ctx.response = BaseApi.request(null).body(body)
                .post("/api/client/public/auth/register");
    }

    @Then("the response field {string} is true")
    public void trueField(String field) {
        assertTrue(ctx.response.jsonPath().getBoolean(field), ctx.response.asString());
    }

    @Then("the response field {string} is {string}")
    public void stringField(String field, String expected) {
        assertEquals(expected, ctx.response.jsonPath().getString(field), ctx.response.asString());
    }

    @Then("the error for {string} or message is {string}")
    public void fieldErrorOrMessage(String field, String expected) {
        String fieldError = ctx.response.jsonPath().getString("errors." + field);
        String message = ctx.response.jsonPath().getString("message");
        assertTrue(expected.equals(fieldError) || expected.equals(message),
                "Expected errors." + field + " or message to be \"" + expected + "\", but got: "
                        + ctx.response.asString());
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
        String username = ctx.response.jsonPath().getString("data.username");
        assertEquals("CLIENT", ctx.response.jsonPath().getString("data.role"), ctx.response.asString());

        Response users = BaseApi.request(AuthApi.adminToken())
                .queryParam("search", username)
                .get("/api/admin/users");
        assertEquals(200, users.statusCode(), users.asString());
        List<String> usernames = users.jsonPath().getList("data.content.username", String.class);
        assertTrue(usernames != null && usernames.contains(username),
                "Created account should appear in Client users list: " + users.asString());

        Response login = BaseApi.request(null)
                .body(Map.of("username", username, "password", "Pass1234"))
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
