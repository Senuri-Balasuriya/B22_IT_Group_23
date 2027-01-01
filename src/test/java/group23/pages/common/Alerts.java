package group23.pages.common;

import group23.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** The page message and the confirmation popup, used in both apps. */
public class Alerts extends BasePage {

    public void waitAlert(String message) {
        waitText(By.cssSelector("#page-alert .alert-text"), message);
    }

    public void waitPrompt(String message) {
        waitText(testId("confirm-message"), message);
        pause(500); // let the popup finish its animation
    }

    public void confirm() {
        visible(testId("confirm-message"));
        pause(500);
        click(testId("confirm-ok"));
    }

    public void cancel() {
        click(testId("confirm-cancel"));
    }

    public boolean promptShown() {
        return driver().findElements(testId("confirm-dialog")).stream().anyMatch(WebElement::isDisplayed);
    }
}
