package group23.pages.common;

import group23.base.BasePage;
import org.openqa.selenium.By;

/** Client App: My Purchases. */
public class PurchasesPage extends BasePage {

    public void show() {
        open("/client/purchases");
    }

    public String firstPurchaseDate() {
        return text(By.xpath("//tbody[@id='purchases-body']/tr[1]/td[5]"));
    }

    public void waitForPlant(String plantName) {
        visible(By.xpath("//tbody[@id='purchases-body']//*[normalize-space()='" + plantName + "']"));
    }

    public void waitUntilPlantGone(String plantName) {
        waitFor(() -> {
            String body = driver().findElement(By.id("purchases-body")).getText();
            return !body.contains("Loading") && !body.contains(plantName);
        });
    }
}
