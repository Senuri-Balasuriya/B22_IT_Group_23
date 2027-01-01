package group23.base;

import group23.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;
import java.util.function.BooleanSupplier;
import org.openqa.selenium.JavascriptExecutor;

/** Helpers shared by every page object. */
public abstract class BasePage {

    protected WebDriver driver() {
        return Browser.driver();
    }

    protected By testId(String id) {
        return By.cssSelector("[data-testid='" + id + "']");
    }

    public void open(String path) {
        driver().get(ConfigReader.get("base.url") + path);
    }

    public void refresh() {
        driver().navigate().refresh();
    }

    public String url() {
        return driver().getCurrentUrl();
    }

    public void waitFor(BooleanSupplier condition) {
        Browser.waiter().until(d -> condition.getAsBoolean());
    }

    public void waitForUrl(String part) {
        waitFor(() -> url().contains(part));
    }

    public void pause(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    protected WebElement visible(By by) {
        return Browser.waiter().until(d -> {
            WebElement e = d.findElement(by);
            return e.isDisplayed() ? e : null;
        });
    }

    protected void click(By by) {
        Browser.waiter().until(d -> {
            WebElement e = d.findElement(by);
            if (!e.isDisplayed() || !e.isEnabled()) return false;
            // Bring the element to the middle of the window before clicking
            ((JavascriptExecutor) d).executeScript(
                    "arguments[0].scrollIntoView({block: 'center', behavior: 'instant'});", e);
            e.click();
            return true;
        });
    }

    protected void type(By by, String text) {
        WebElement e = visible(by);
        e.clear();
        e.sendKeys(text);
    }

    protected String text(By by) {
        return visible(by).getText().trim();
    }

    protected List<String> texts(By by) {
        return driver().findElements(by).stream().map(e -> e.getText().trim()).toList();
    }

    protected void waitText(By by, String expected) {
        Browser.waiter().until(d -> d.findElement(by).getText().trim().equals(expected));
    }
}
