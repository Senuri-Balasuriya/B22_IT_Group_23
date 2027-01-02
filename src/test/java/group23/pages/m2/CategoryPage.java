package group23.pages.m2;

import group23.base.BasePage;
import group23.base.Browser;
import group23.pages.common.Alerts;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.util.ArrayList;
import java.util.List;

public class CategoryPage extends BasePage {

    public void show() {
        open("/admin/categories");
        visible(By.tagName("h1"));
    }

    public void openAdd() {
        open("/admin/categories/add");
        visible(By.cssSelector("form"));
    }

    public void openEdit(int id) {
        open("/admin/categories/edit/" + id);
    }

    public void openUrl(String path) {
        open(path);
    }

    public void search(String value) {
        WebElement input = visible(By.cssSelector("input[name='search'], input[placeholder*='Category'], #category-search"));
        input.clear();
        input.sendKeys(value);
        click(By.cssSelector("button[type='submit'], [data-testid='category-search-button'], #category-search-button"));
        waitForUrl("search=");
    }

    public void selectParentFilter(String label) {
        Select select = new Select(visible(By.cssSelector("select[name='parentId'], #parent-filter, [data-testid='category-parent-filter']")));
        select.selectByVisibleText(label);
        pause(500);
    }

    public void sortBy(String label) {
        By headerBy = By.cssSelector("#categories-table th[data-sort='" + label.toLowerCase() + "']");
        String oldDirection = visible(headerBy).getAttribute("aria-sort");
        String newDirection = "ascending".equals(oldDirection) ? "descending" : "ascending";
        WebElement oldFirstRow = rows().get(0);
        click(By.cssSelector("#categories-table th[data-sort='" + label.toLowerCase() + "'] button"));
        waitFor(() -> newDirection.equals(driver().findElement(headerBy).getAttribute("aria-sort")));
        Browser.waiter().until(ExpectedConditions.stalenessOf(oldFirstRow));
    }

    public void sortByParent() {
        sortBy("Parent");
    }

    public void sortByName() {
        sortBy("Name");
    }

    public void reset() {
        click(By.xpath("//button[normalize-space()='Reset'] | //a[normalize-space()='Reset']"));
        pause(750);
    }

    public String searchInputValue() {
        return visible(By.cssSelector("input[name='search'], input[placeholder*='Category'], #category-search"))
                .getAttribute("value");
    }

    public void clearSearchAndSubmit() {
        WebElement input = visible(By.cssSelector("input[name='search'], input[placeholder*='Category'], #category-search"));
        input.clear();
        click(By.cssSelector("button[type='submit'], [data-testid='category-search-button'], #category-search-button"));
        pause(750);
    }

    public List<WebElement> rows() {
        return driver().findElements(By.cssSelector("table tbody tr"));
    }

    public List<String> rowTexts() {
        return rows().stream().map(WebElement::getText).toList();
    }

    public boolean addButtonShown() {
        return !driver().findElements(By.xpath("//a[contains(.,'Add Category')] | //button[contains(.,'Add Category')]")).isEmpty();
    }

    public List<String> headers() {
        return texts(By.cssSelector("table thead th"));
    }

    public List<Integer> rowIds() {
        return rows().stream().map(row -> Integer.parseInt(
                row.findElement(By.cssSelector("td:first-child")).getText().trim())).toList();
    }

    public boolean everyRowHasEditAndDelete() {
        return rows().stream().allMatch(row ->
                row.findElements(By.cssSelector(".btn-edit")).size() == 1
                && row.findElements(By.cssSelector(".btn-delete")).size() == 1);
    }

    public List<String> parentSortValues() {
        List<String> mainNames = new Select(visible(By.id("parentId"))).getOptions().stream()
                .map(WebElement::getText).map(String::trim).toList();
        List<String> values = new ArrayList<>();
        for (WebElement row : rows()) {
            String parent = row.findElement(By.cssSelector("td:nth-child(3)")).getText().trim();
            values.add(mainNames.contains(parent) ? parent.toLowerCase() : "");
        }
        return values;
    }

    public void submit(String name, String parent) {
        WebElement nameInput = visible(By.cssSelector("input[name='name'], #name"));
        nameInput.clear();
        if (!name.isEmpty()) nameInput.sendKeys(name);
        Select parentSelect = new Select(visible(By.cssSelector("select[name='parentId'], #parentId")));
        if (parent.isEmpty()) {
            parentSelect.selectByIndex(0);
        } else {
            parentSelect.selectByVisibleText(parent);
        }
        click(By.xpath("//button[contains(normalize-space(),'Save')] | //button[@type='submit']"));
    }

    public List<String> parentOptions() {
        Select select = new Select(visible(By.cssSelector("select[name='parentId'], #parentId")));
        return select.getOptions().stream().map(WebElement::getText).map(String::trim).toList();
    }

    public void delete(String name) {
        search(name);
        WebElement row = visible(By.xpath("//tbody/tr[td[contains(normalize-space(),'" + name + "')]]"));
        row.findElement(By.xpath(".//button[contains(.,'Delete')] | .//a[contains(.,'Delete')]")).click();
    }

    public void confirmDelete() {
        new Alerts().confirm();
    }

    public void waitEmptyMessage(String message) {
        new Alerts().waitAlert(message);
    }

    public boolean namePresent(String name) {
        return rowTexts().stream().anyMatch(row -> row.contains(name));
    }

    public void waitForName(String name) {
        waitFor(() -> namePresent(name));
    }

    public void waitForNoResults() {
        waitFor(() -> bodyText().contains("No category found"));
    }

    public String bodyText() {
        return driver().findElement(By.tagName("body")).getText();
    }
}
