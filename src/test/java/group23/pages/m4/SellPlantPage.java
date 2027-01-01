package group23.pages.m4;

import group23.base.BasePage;
import group23.pages.common.AdminLoginPage;
import org.openqa.selenium.support.ui.Select;
import java.util.List;

/** Admin App: Sell Plant. */
public class SellPlantPage extends BasePage {

    public void show() {
        new AdminLoginPage().openAsAdmin("/admin/sales/new");
        visible(testId("sell-plant-select"));
    }

    private Select plants() {
        return new Select(visible(testId("sell-plant-select")));
    }

    /** The plant options, without the first "select" line. */
    public List<String> plantOptions() {
        return plants().getOptions().stream().map(o -> o.getText().trim()).skip(1).toList();
    }

    public void choosePlant(int plantId) {
        plants().selectByValue(String.valueOf(plantId));
    }

    public void enterQuantity(String quantity) {
        type(testId("sell-quantity"), quantity);
    }

    public void submit() {
        click(testId("sell-submit"));
    }

    public void waitQuantityError(String message) {
        waitText(testId("sell-quantity-error"), message);
    }

    public void waitPlantError(String message) {
        waitText(testId("sell-plant-error"), message);
    }
}
