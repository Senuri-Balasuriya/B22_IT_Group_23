package group23.pages.m6;

import group23.pages.common.PurchasesPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import java.util.List;

/** Client App: My Purchases (/client/purchases). */
public class MyPurchasesPage extends PurchasesPage {

    private final By dataRows = By.cssSelector("#purchases-body tr[data-id]");
    private final By emptyMessage = testId("purchases-empty");

    public void waitLoaded() {
        waitFor(() -> !driver().findElement(By.id("purchases-body")).getText().contains("Loading"));
    }

    public List<WebElement> rows() {
        waitLoaded();
        return driver().findElements(dataRows);
    }

    public List<String> plantNamesInOrder() {
        return rows().stream()
                .map(r -> r.findElement(By.cssSelector(".purchase-plant")).getText().trim())
                .toList();
    }

    public String unitPriceForPlant(String plantName) {
        return rows().stream()
                .filter(r -> r.findElement(By.cssSelector(".purchase-plant")).getText().trim().equals(plantName))
                .map(r -> r.findElement(By.cssSelector(".purchase-unit-price")).getText().replace(",", "").trim())
                .findFirst()
                .orElseThrow(() -> new AssertionError("Purchase row not found for plant: " + plantName));
    }

    public boolean everyRowHasRequiredColumns() {
        List<WebElement> list = rows();
        if (list.isEmpty()) return false;
        return list.stream().allMatch(r -> {
            String plant = r.findElement(By.cssSelector(".purchase-plant")).getText().trim();
            String qty = r.findElement(By.cssSelector(".purchase-quantity")).getText().trim();
            String unit = r.findElement(By.cssSelector(".purchase-unit-price")).getText().trim();
            String total = r.findElement(By.cssSelector(".purchase-total")).getText().trim();
            String date = r.findElement(By.cssSelector(".purchase-date")).getText().trim();
            return !plant.isEmpty() && !qty.isEmpty() && !unit.isEmpty() && !total.isEmpty() && !date.isEmpty();
        });
    }

    public boolean hasEditOrCancelAction() {
        return rows().stream().anyMatch(r ->
                !r.findElements(By.cssSelector("button")).isEmpty()
                        || r.getText().toLowerCase().contains("edit")
                        || r.getText().toLowerCase().contains("cancel"));
    }

    public void waitEmptyMessage(String expected) {
        waitText(emptyMessage, expected);
    }
}
