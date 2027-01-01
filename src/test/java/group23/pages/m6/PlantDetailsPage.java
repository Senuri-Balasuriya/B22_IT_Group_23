package group23.pages.m6;

import group23.pages.m5.PlantPages;

/** Client App: Plant Details (/client/plants/{id}). */
public class PlantDetailsPage extends PlantPages {

    public void show(int plantId) {
        open("/client/plants/" + plantId);
        visible(testId("plant-name"));
    }

    public String plantName() {
        return text(testId("plant-name"));
    }

    public String stockBadge() {
        return text(testId("stock-badge"));
    }

    public void clickBuy() {
        click(testId("buy-button"));
    }
}
