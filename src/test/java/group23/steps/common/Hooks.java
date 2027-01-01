package group23.steps.common;

import group23.base.Browser;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

/** Opens a fresh browser for every @ui scenario. */
public class Hooks {

    @Before("@ui")
    public void openBrowser() {
        Browser.start();
    }

    @After("@ui")
    public void closeBrowser(Scenario scenario) {
        if (Browser.driver() != null && scenario.isFailed()) {
            byte[] image = ((TakesScreenshot) Browser.driver()).getScreenshotAs(OutputType.BYTES);
            scenario.attach(image, "image/png", "screenshot");
        }
        Browser.quit();
    }
}
