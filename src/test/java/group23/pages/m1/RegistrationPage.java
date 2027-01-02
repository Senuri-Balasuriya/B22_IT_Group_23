package group23.pages.m1;

import group23.base.BasePage;
import group23.base.Browser;
import group23.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

public class RegistrationPage extends BasePage {

    public void openRegistration() {
        open("/client/register");
    }

    public void submit(String fullName, String email, String username, String password, String confirmation) {
        openRegistration();
        type(testId("register-full-name"), fullName);
        type(testId("register-email"), email);
        type(testId("register-username"), username);
        type(testId("register-password"), password);
        type(testId("register-confirm-password"), confirmation);
        click(testId("register-submit"));
    }

    public void submitEmpty() {
        openRegistration();
        click(testId("register-submit"));
    }

    public boolean passwordIsMasked(String testId) {
        WebElement field = visible(testId(testId));
        return "password".equals(field.getAttribute("type"));
    }

    public void clickLoginLink() {
        List<WebElement> links = driver().findElements(By.xpath(
                "//a[contains(translate(normalize-space(.),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'log in')]"));
        if (links.isEmpty()) throw new AssertionError("Registration login link not found");
        links.get(0).click();
    }

    public void waitMessage(String message) {
        Browser.waiter().until(d -> d.findElements(By.xpath("//*[contains(normalize-space(.),"
                + escapeXpath(message) + ")]")).stream().anyMatch(WebElement::isDisplayed));
    }

    public boolean loggedInHeaderPresent() {
        return !driver().findElements(testId("header-username")).isEmpty();
    }

    private String escapeXpath(String text) {
        return "\"" + text.replace("\"", "&quot;") + "\"";
    }

    public static String password() {
        return ConfigReader.get("client.password");
    }
}
