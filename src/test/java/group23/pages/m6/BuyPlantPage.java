package group23.pages.m6;

import group23.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/** Client App: Buy Plant (/client/plants/{id}/buy). */
public class BuyPlantPage extends BasePage {

    private final By buyCard = testId("buy-card");
    private final By plantName = testId("buy-plant-name");
    private final By unitPrice = testId("buy-unit-price");
    private final By availableStock = testId("buy-available-stock");
    private final By outOfStockMessage = testId("out-of-stock-message");
    private final By quantityInput = testId("buy-quantity");
    private final By quantityError = testId("buy-quantity-error");
    private final By totalPrice = testId("buy-total-price");
    private final By confirmButton = testId("confirm-purchase");
    private final By cancelButton = testId("cancel-purchase");
    private final By notFoundPanel = testId("plant-not-found");
    private final By notFoundMessage = testId("not-found-message");

    public void show(int plantId) {
        open("/client/plants/" + plantId + "/buy");
        waitFor(() -> (!driver().findElements(buyCard).isEmpty() && driver().findElement(buyCard).isDisplayed())
                || (!driver().findElements(notFoundPanel).isEmpty() && driver().findElement(notFoundPanel).isDisplayed()));
    }

    public String getPlantName() {
        return text(plantName);
    }

    public String getUnitPrice() {
        return text(unitPrice).replace(",", "").trim();
    }

    public int getAvailableStock() {
        String raw = text(availableStock).replace(",", "").trim();
        return Integer.parseInt(raw);
    }

    public String getQuantityValue() {
        return visible(quantityInput).getAttribute("value").trim();
    }

    public void setQuantity(int quantity) {
        WebElement input = visible(quantityInput);
        input.clear();
        input.sendKeys(String.valueOf(quantity));
    }

    public String getTotalPrice() {
        return text(totalPrice).replace(",", "").trim();
    }

    public void waitTotalPrice(String expected) {
        waitFor(() -> getTotalPrice().equals(expected));
    }

    public void clickConfirmPurchase() {
        click(confirmButton);
    }

    public boolean isConfirmEnabled() {
        WebElement btn = visible(confirmButton);
        return btn.isEnabled() && btn.getAttribute("disabled") == null;
    }

    public void clickCancel() {
        click(cancelButton);
    }

    public void waitMessageVisible(String expected) {
        waitFor(() -> {
            for (WebElement el : driver().findElements(quantityError)) {
                if (el.isDisplayed() && el.getText().trim().equals(expected)) return true;
            }
            for (WebElement el : driver().findElements(outOfStockMessage)) {
                if (el.isDisplayed() && el.getText().trim().contains(expected)) return true;
            }
            for (WebElement el : driver().findElements(notFoundMessage)) {
                if (el.isDisplayed() && el.getText().trim().equals(expected)) return true;
            }
            for (WebElement el : driver().findElements(By.cssSelector("#page-alert .alert-text"))) {
                if (el.isDisplayed() && el.getText().trim().contains(expected)) return true;
            }
            return false;
        });
    }

    public void waitNotFound(String expected) {
        visible(notFoundPanel);
        waitText(notFoundMessage, expected);
    }
}
