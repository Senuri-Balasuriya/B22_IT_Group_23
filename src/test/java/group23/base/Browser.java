package group23.base;

import group23.config.ConfigReader;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

/** The Selenium browser used by the page objects. */
public final class Browser {
    private static WebDriver driver;
    private static WebDriverWait wait;

    private Browser() {}

    public static void start() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1400,900", "--lang=en-US");
        if (Boolean.parseBoolean(ConfigReader.get("headless"))) options.addArguments("--headless=new");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(Long.parseLong(ConfigReader.get("wait.seconds"))));
        wait.ignoring(StaleElementReferenceException.class);
        wait.ignoring(org.openqa.selenium.ElementClickInterceptedException.class);
    }

    public static void quit() {
        if (driver != null) driver.quit();
        driver = null;
    }

    public static WebDriver driver() {
        return driver;
    }

    public static WebDriverWait waiter() {
        return wait;
    }
}
