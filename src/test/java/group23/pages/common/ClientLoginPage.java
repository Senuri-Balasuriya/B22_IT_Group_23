package group23.pages.common;

import group23.base.BasePage;
import group23.config.ConfigReader;

public class ClientLoginPage extends BasePage {

    public void loginAs(String username) {
        open("/client/login");
        type(testId("login-username"), username);
        type(testId("login-password"), ConfigReader.get("client.password"));
        click(testId("login-submit"));
        waitText(testId("header-username"), username);
    }
}
