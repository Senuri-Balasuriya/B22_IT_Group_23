package group23.steps.m1;

import group23.api.common.AuthApi;
import group23.api.m5.UsersApi;
import group23.base.BaseApi;
import group23.pages.common.ClientLoginPage;
import group23.pages.m1.RegistrationPage;
import group23.utils.Names;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class M1RegistrationUiSteps {
    private final RegistrationPage registration = new RegistrationPage();
    private final ClientLoginPage login = new ClientLoginPage();
    private String controlledUsername;
    private String controlledEmail;
    private String controlledId;

    @Given("a controlled client account exists")
    public void controlledAccount() {
        controlledUsername = Names.unique("m1");
        controlledEmail = controlledUsername + "@test.com";
        controlledId = AuthApi.registerClient(controlledUsername);
    }

    @Given("the controlled client account is deactivated")
    public void deactivateControlled() {
        UsersApi.deactivate(AuthApi.adminToken(), controlledId);
    }

    @Given("a controlled client is logged in")
    public void controlledLogin() {
        controlledAccount();
        login.loginAs(controlledUsername);
    }

    @Given("the guest is on the registration page")
    public void guestOnRegistration() {
        registration.openRegistration();
    }

    @When("a guest submits valid registration details")
    public void validRegistration() {
        String username = Names.unique("m1");
        registration.submit("John Silva", username + "@test.com", username,
                RegistrationPage.password(), RegistrationPage.password());
    }

    @When("a guest submits an empty registration form")
    public void emptyRegistration() {
        registration.submitEmpty();
    }

    @When("a guest submits registration with email {string}")
    public void invalidEmail(String email) {
        String username = Names.unique("m1");
        registration.submit("John Silva", email, username,
                "Pass1234", "Pass1234");
    }

    @When("a guest submits registration with username {string}")
    public void invalidUsername(String username) {
        registration.submit("John Silva", Names.unique("m1") + "@test.com", username,
                "Pass1234", "Pass1234");
    }

    @When("a guest submits registration with password {string}")
    public void weakPassword(String password) {
        String username = Names.unique("m1");
        registration.submit("John Silva", username + "@test.com", username, password, password);
    }

    @When("a guest submits registration with password {string} and confirmation {string}")
    public void mismatch(String password, String confirmation) {
        String username = Names.unique("m1");
        registration.submit("John Silva", username + "@test.com", username, password, confirmation);
    }

    @When("a guest submits registration with the controlled username and a different email")
    public void duplicateUsername() {
        if (controlledUsername == null) controlledAccount();
        registration.submit("John Silva", Names.unique("m1") + "@test.com",
                controlledUsername, "Pass1234", "Pass1234");
    }

    @When("a guest submits registration with the controlled username in upper case and a different email")
    public void duplicateUsernameUpperCase() {
        if (controlledUsername == null) controlledAccount();
        registration.submit("John Silva", Names.unique("m1") + "@test.com",
                controlledUsername.toUpperCase(), "Pass1234", "Pass1234");
    }

    @When("a guest submits registration with the controlled email in upper case and a different username")
    public void duplicateEmailUpperCase() {
        if (controlledUsername == null) controlledAccount();
        String username = Names.unique("m1");
        registration.submit("John Silva", controlledEmail.toUpperCase(), username, "Pass1234", "Pass1234");
    }

    @When("the client navigates to the registration page")
    public void navigateRegistration() {
        registration.openRegistration();
    }

    @When("the guest clicks the registration login link")
    public void clickLoginLink() {
        registration.clickLoginLink();
    }

    @Then("the guest is redirected to the client login page")
    public void loginUrl() {
        registration.waitForUrl("/client/login");
    }

    @Then("the client is redirected to the client plants page")
    public void plantsUrl() {
        registration.waitForUrl("/client/plants");
    }

    @Then("the registration message {string} is displayed")
    public void registrationMessage(String message) {
        registration.waitMessage(message);
    }

    @Then("the guest is not automatically logged in")
    public void notLoggedIn() {
        assertFalse(registration.loggedInHeaderPresent());
    }

    @Then("the registration required field messages are displayed")
    public void requiredMessages() {
        for (String message : new String[]{
                "Full name is required", "Email is required", "Username is required",
                "Password is required", "Please confirm your password"}) {
            registration.waitMessage(message);
        }
    }

    @Then("no duplicate account is created")
    public void noDuplicate() {
        assertTrue(controlledId != null && !controlledId.isBlank(),
                "The controlled account was not created");

        String token = AuthApi.adminToken();
        var response = BaseApi.request(token)
                .queryParam("search", controlledUsername)
                .queryParam("size", 100)
                .get("/api/admin/users");

        assertEquals(200, response.statusCode(),
                "Could not verify duplicate registration: " + response.asString());

        var usernames = response.jsonPath()
                .getList("data.content.username", String.class);
        long matches = usernames == null ? 0 :
                usernames.stream()
                        .filter(controlledUsername::equalsIgnoreCase)
                        .count();
        assertEquals(1, matches,
                "Expected exactly one account for " + controlledUsername + ", found " + matches);
    }

    @Then("both registration password fields are masked")
    public void masked() {
        assertTrue(registration.passwordIsMasked("register-password"));
        assertTrue(registration.passwordIsMasked("register-confirm-password"));
    }
}
