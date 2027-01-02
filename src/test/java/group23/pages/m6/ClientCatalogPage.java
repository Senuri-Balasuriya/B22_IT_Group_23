package group23.pages.m6;

import group23.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import java.util.List;

/** Client App: Plant Catalog (/client/plants). */
public class ClientCatalogPage extends BasePage {

    private final By searchInput = testId("catalog-search");
    private final By searchButton = testId("catalog-search-button");
    private final By categoryFilter = testId("catalog-category-filter");
    private final By sortSelect = testId("catalog-sort");
    private final By plantGrid = testId("plant-grid");
    private final By plantCards = By.cssSelector("#plant-grid .plant-card");
    private final By cardName = By.cssSelector(".plant-name");
    private final By cardCategory = By.cssSelector(".plant-category");
    private final By cardPrice = By.cssSelector(".plant-price");
    private final By cardStockBadge = By.cssSelector(".stock-badge");
    private final By cardBuyButton = By.cssSelector(".btn-buy");
    private final By pagination = testId("pagination");
    private final By emptyMessage = testId("catalog-empty");
    private final By categoryOptgroups = By.cssSelector("#categoryId optgroup");

    public void show() {
        open("/client/plants");
        visible(searchInput);
        waitLoaded();
    }

    public void waitLoaded() {
        waitFor(() -> {
            String txt = driver().findElement(plantGrid).getText();
            return !txt.contains("Loading")
                    && (!driver().findElements(plantCards).isEmpty()
                    || !driver().findElements(emptyMessage).isEmpty()
                    || txt.contains("Plants could not be loaded."));
        });
    }

    private void waitReload(WebElement previousFirstCard) {
        if (previousFirstCard != null) {
            try {
                waitFor(() -> {
                    try {
                        previousFirstCard.isEnabled();
                        return false;
                    } catch (StaleElementReferenceException e) {
                        return true;
                    }
                });
            } catch (Exception ignored) {
                // Grid may have updated synchronously or retained the same first card.
            }
        }
        waitLoaded();
    }

    public void search(String term) {
        List<WebElement> before = driver().findElements(plantCards);
        WebElement oldFirst = before.isEmpty() ? null : before.get(0);
        type(searchInput, term);
        click(searchButton);
        waitReload(oldFirst);
        waitFor(() -> term.isEmpty()
                || url().toLowerCase().contains("search=")
                || !driver().findElements(emptyMessage).isEmpty());
        waitLoaded();
    }

    public List<WebElement> cards() {
        waitLoaded();
        return driver().findElements(plantCards);
    }

    public List<String> plantNames() {
        return cards().stream()
                .map(c -> c.findElement(cardName).getText().trim())
                .toList();
    }

    public List<Double> plantPrices() {
        return cards().stream()
                .map(c -> c.findElement(cardPrice).getText().replaceAll("[^0-9.]", "").trim())
                .map(Double::parseDouble)
                .toList();
    }

    public boolean everyCardHasRequiredFields() {
        List<WebElement> list = cards();
        if (list.isEmpty()) return false;
        return list.stream().allMatch(c ->
                !c.findElements(cardName).isEmpty()
                        && !c.findElements(cardCategory).isEmpty()
                        && !c.findElements(cardPrice).isEmpty()
                        && !c.findElements(cardStockBadge).isEmpty()
                        && !c.findElements(cardBuyButton).isEmpty());
    }

    public boolean allPricesHaveTwoDecimals() {
        List<WebElement> list = cards();
        return !list.isEmpty() && list.stream().allMatch(c -> {
            String price = c.findElement(cardPrice).getText().replace(",", "").trim();
            return price.matches("^[0-9]+\\.[0-9]{2}$");
        });
    }

    public boolean paginationDisplayed() {
        return driver().findElements(pagination).stream()
                .anyMatch(el -> el.isDisplayed() && !el.findElements(By.cssSelector("li, a, button")).isEmpty());
    }

    public WebElement cardForPlant(String plantName) {
        search(plantName);
        return visible(By.xpath(
                "//div[contains(@class,'plant-card') and .//a[contains(@class,'plant-name') and normalize-space()='"
                        + plantName + "']]"));
    }

    public String badgeText(WebElement card) {
        return card.findElement(cardStockBadge).getText().trim();
    }

    public String badgeClasses(WebElement card) {
        return card.findElement(cardStockBadge).getAttribute("class");
    }

    public boolean isBuyEnabled(WebElement card) {
        WebElement btn = card.findElement(cardBuyButton);
        return btn.isEnabled() && btn.getAttribute("disabled") == null;
    }

    public void clickBuyOnPlant(String plantName) {
        WebElement card = cardForPlant(plantName);
        click(By.cssSelector(".plant-card[data-id='" + card.getAttribute("data-id") + "'] .btn-buy"));
    }

    public List<String> categoryGroupLabels() {
        waitFor(() -> !driver().findElements(categoryOptgroups).isEmpty());
        return driver().findElements(categoryOptgroups).stream()
                .map(g -> g.getAttribute("label").trim())
                .toList();
    }

    public List<String> categoryOptions() {
        waitFor(() -> !driver().findElements(categoryOptgroups).isEmpty());
        Select select = new Select(visible(categoryFilter));
        return select.getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    public void filterByCategory(String label) {
        waitFor(() -> !driver().findElements(categoryOptgroups).isEmpty());
        List<WebElement> before = driver().findElements(plantCards);
        WebElement oldFirst = before.isEmpty() ? null : before.get(0);

        Select select = new Select(visible(categoryFilter));
        boolean selected = false;
        for (WebElement opt : select.getOptions()) {
            String text = opt.getText().trim();
            if (text.equalsIgnoreCase("All " + label) || text.equalsIgnoreCase(label)) {
                select.selectByVisibleText(text);
                selected = true;
                break;
            }
        }
        if (!selected) {
            throw new AssertionError("Category option not found: " + label + " in " + categoryOptions());
        }
        waitReload(oldFirst);
    }

    public void sortByPriceDescending() {
        List<WebElement> before = driver().findElements(plantCards);
        WebElement oldFirst = before.isEmpty() ? null : before.get(0);
        new Select(visible(sortSelect)).selectByValue("price-desc");
        waitFor(() -> url().contains("sortBy=price") && url().contains("sortDir=desc"));
        waitReload(oldFirst);
    }

    public void waitEmptyMessage(String expected) {
        waitText(emptyMessage, expected);
    }
}
