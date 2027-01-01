package group23.pages.m5;

import group23.base.BasePage;
import group23.config.ConfigReader;

/** Client App: Register. */
public class RegisterPage extends BasePage {

    public void register(String username, String fullName) {
        String password = ConfigReader.get("client.password");
        open("/client/register");
        type(testId("register-full-name"), fullName);
        type(testId("register-email"), username + "@test.com");
        type(testId("register-username"), username);
        type(testId("register-password"), password);
        type(testId("register-confirm-password"), password);
        click(testId("register-submit"));
        waitForUrl("/client/login");
    }
}
