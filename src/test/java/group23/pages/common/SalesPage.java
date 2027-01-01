package group23.pages.common;

import group23.base.BasePage;
import group23.pages.common.AdminLoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import java.time.Instant;
import java.util.List;

/** Admin App: Sales list. */
public class SalesPage extends BasePage {

    public void show() {
        new AdminLoginPage().openAsAdmin("/admin/sales");
        visible(testId("sale-search"));
        waitLoaded();
    }

    public void waitLoaded() {
        waitFor(() -> !driver().findElement(By.id("sales-body")).getText().contains("Loading"));
    }

    public void search(String value) {
        type(testId("sale-search"), value);
        click(testId("sale-search-button"));
        pause(700); // the table is redrawn after the API call
        // Try once more if the request did not reach the server
        if (driver().findElement(By.id("sales-body")).getText().contains("Sales could not be loaded")) {
            click(testId("sale-search-button"));
            pause(700);
        }
    }

    private List<WebElement> rows() {
        return driver().findElements(By.cssSelector("#sales-body tr[data-id]"));
    }

    public int rowCount() {
        return rows().size();
    }

    public List<String> rowIds() {
        return rows().stream().map(r -> r.getAttribute("data-id")).toList();
    }

    public boolean everyRowHasDelete() {
        return rows().stream().allMatch(r -> r.findElements(By.cssSelector(".btn-delete")).size() == 1);
    }

    public List<String> headers() {
        return texts(By.cssSelector("#sales-table th")).stream()
                .map(h -> h.replaceAll("[^A-Za-z ]", "").trim().toLowerCase()).toList();
    }

    public boolean sellButtonShown() {
        return visible(testId("sell-plant")).isDisplayed();
    }

    public List<Instant> soldDates() {
        return driver().findElements(By.cssSelector("#sales-body .sale-date")).stream()
                .map(c -> Instant.parse(c.getAttribute("title"))).toList();
    }

    public String firstSoldDateText() {
        return text(By.cssSelector("#sales-body .sale-date"));
    }

    public List<String> customers() {
        return texts(By.cssSelector("#sales-body .sale-customer"));
    }

    public List<String> quantities() {
        return texts(By.cssSelector("#sales-body .sale-quantity"));
    }

    public List<String> totals() {
        return texts(By.cssSelector("#sales-body .sale-total"));
    }

    private Select typeFilter() {
        return new Select(visible(testId("sale-customer-type")));
    }

    public String selectedType() {
        return typeFilter().getFirstSelectedOption().getText().trim();
    }

    public void selectType(String label) {
        typeFilter().selectByVisibleText(label);
    }

    /** Sets a date input directly, because typing a date depends on the browser language. */
    private void setDate(String field, String isoDate) {
        ((JavascriptExecutor) driver()).executeScript(
                "arguments[0].value = arguments[1];", visible(testId(field)), isoDate);
    }

    public void filterDates(String from, String to) {
        setDate("sale-sold-from", from);
        setDate("sale-sold-to", to);
        click(testId("sale-search-button"));
        pause(700);
    }

    public String dateError() {
        return text(testId("sale-sold-to-error"));
    }

    public void waitEmptyMessage(String message) {
        waitText(testId("sales-empty"), message);
    }

    public void sortBy(String field) {
        click(By.cssSelector("#sales-table th[data-sort='" + field + "'] button"));
        pause(700);
    }

    public void clickDelete() {
        click(By.cssSelector("#sales-body .btn-delete"));
    }

    public void waitForCustomer(String customer) {
        visible(By.xpath("//td[normalize-space()='" + customer + "']"));
    }
}
