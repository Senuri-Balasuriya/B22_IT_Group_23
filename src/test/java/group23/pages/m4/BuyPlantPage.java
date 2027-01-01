package group23.pages.m4;

import group23.base.BasePage;

/** Client App: Buy Plant. */
public class BuyPlantPage extends BasePage {

    public void buy(int plantId, int quantity) {
        open("/client/plants/" + plantId + "/buy");
        type(testId("buy-quantity"), String.valueOf(quantity));
        click(testId("confirm-purchase"));
        waitForUrl("/client/purchases");
    }
}
