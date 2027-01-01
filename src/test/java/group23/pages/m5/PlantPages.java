package group23.pages.m5;

import group23.base.BasePage;
import org.openqa.selenium.By;

/** Client App: catalog, plant details and header. */
public class PlantPages extends BasePage {

    public void openFromCatalog(String plantName) {
        open("/client/plants");
        type(testId("catalog-search"), plantName);
        click(testId("catalog-search-button"));
        click(By.linkText(plantName));
    }

    public void waitDetails(String name, String category, String price, String badge) {
        waitText(testId("plant-name"), name);
        waitText(testId("plant-category"), category);
        waitText(testId("plant-price"), price);
        waitText(testId("stock-badge"), badge);
    }

    public boolean buyEnabled() {
        return visible(testId("buy-button")).isEnabled();
    }

    public void backToCatalog() {
        click(testId("back-to-catalog"));
    }

    public void waitNotFound(String message) {
        waitText(testId("not-found-message"), message);
    }

    public void waitGuestHeader() {
        visible(testId("header-login"));
        visible(testId("header-register"));
    }

    public void waitClientHeader() {
        visible(testId("header-my-purchases"));
        visible(testId("header-logout"));
    }
}
