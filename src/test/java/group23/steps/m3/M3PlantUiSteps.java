package group23.steps.m3;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

public class M3PlantUiSteps {

    private static final String BASE_URL = "http://localhost:8080";
    private WebDriver driver;
    private WebDriverWait wait;
    private String qty4PlantName;
    private String qty5PlantName;
    private String lastUiPlantName;
    private String soldPlantName;

    @Before("@M3-UI")
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(6));
    }

    @After("@M3-UI")
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Given("Admin is logged in to the Admin App UI")
    public void adminLoggedInUi() {
        driver.get(BASE_URL + "/admin");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[name='username'], #username")))
                .sendKeys("admin");
        driver.findElement(By.cssSelector("input[name='password'], #password")).sendKeys("Admin@123");
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("/admin/dashboard"));
    }

    @Given("At least two plants exist with different prices via API")
    public void ensureTwoPlantsExist() {
        String token = getApiToken();
        int subCatId = ensureCactusSubCatId(token);
        long ts = System.currentTimeMillis() % 100000;
        createPlantViaApi(token, "AlphaPl_" + ts, 12.50, 8, subCatId);
        createPlantViaApi(token, "BetaPl_" + ts, 45.00, 12, subCatId);
    }

    @Given("A plant containing {string} exists via API")
    public void ensurePlantContainingExists(String keyword) {
        String token = getApiToken();
        int subCatId = ensureCactusSubCatId(token);
        long ts = System.currentTimeMillis() % 100000;
        createPlantViaApi(token, keyword + "Test_" + ts, 15.00, 10, subCatId);
    }

    @When("Admin navigates to the Plants page")
    public void navigateToPlants() {
        driver.get(BASE_URL + "/admin/plants");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")));
    }

    @Then("Plant table should show columns {string}, {string}, {string}, {string}, {string}")
    public void verifyTableColumns(String c1, String c2, String c3, String c4, String c5) {
        String headerText = driver.findElement(By.cssSelector("table thead")).getText();
        for (String col : new String[] { c1, c2, c3, c4, c5 }) {
            Assertions.assertTrue(headerText.contains(col), "Missing column: " + col);
        }
    }

    @Then("The {string} button should be visible")
    public void verifyButtonVisible(String btnText) {
        WebElement btn = driver
                .findElement(By.xpath("//a[contains(.,'" + btnText + "')] | //button[contains(.,'" + btnText + "')]"));
        Assertions.assertTrue(btn.isDisplayed());
    }

    @Then("Prices should be formatted to 2 decimal places, names sorted ascending, and each row should have Edit and Delete")
    public void verifyDefaultTableDetails() {
        List<WebElement> rows = driver.findElements(By.cssSelector("table tbody tr"));
        Assertions.assertFalse(rows.isEmpty(), "Expected plant rows to be displayed");

        List<String> names = new ArrayList<>();
        for (WebElement row : rows) {
            String name = row.findElement(By.cssSelector("td:nth-child(1)")).getText().trim();
            String priceText = row.findElement(By.cssSelector("td:nth-child(3)")).getText().trim();
            String actionsText = row.findElement(By.cssSelector("td:nth-child(5)")).getText();

            names.add(name.toLowerCase());
            Assertions.assertTrue(priceText.matches("^[0-9,]+\\.[0-9]{2}$"),
                    "Price not formatted to 2 decimals: " + priceText);
            Assertions.assertTrue(actionsText.contains("Edit"), "Missing Edit button");
            Assertions.assertTrue(actionsText.contains("Delete"), "Missing Delete button");
        }

        List<String> sortedNames = new ArrayList<>(names);
        Collections.sort(sortedNames);
        Assertions.assertEquals(sortedNames, names, "Plants should be sorted by Name ascending by default");
    }

    @Given("Plants exist with quantity 4 and quantity 5 via API")
    public void seedLowStockPlantsViaApi() {
        String token = getApiToken();
        int subCatId = ensureCactusSubCatId(token);
        long ts = System.currentTimeMillis() % 100000;
        qty4PlantName = "LowQty4_" + ts;
        qty5PlantName = "NormQty5_" + ts;
        createPlantViaApi(token, qty4PlantName, 15.0, 4, subCatId);
        createPlantViaApi(token, qty5PlantName, 20.0, 5, subCatId);
    }

    @Then("Quantity 4 plant should show the {string} badge")
    public void verifyQty4HasBadge(String badge) {
        searchInUi(qty4PlantName);
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tbody/tr[td[contains(.,'" + qty4PlantName + "')]]")));
        Assertions.assertTrue(row.getText().contains(badge), "Expected Low badge for qty 4");
    }

    @Then("Quantity 5 plant should not show the {string} badge")
    public void verifyQty5HasNoBadge(String badge) {
        searchInUi(qty5PlantName);
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tbody/tr[td[contains(.,'" + qty5PlantName + "')]]")));
        Assertions.assertFalse(row.getText().contains(badge), "BUG-M3-01: Low badge should NOT appear for qty 5");
    }

    @When("Admin searches for {string}")
    public void searchInUi(String term) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("input[name='search'], input[placeholder*='Plant name']")));
        input.clear();
        input.sendKeys(term);
        driver.findElement(By.xpath("//button[contains(.,'Search')]")).click();
        wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
    }

    @Then("All displayed plant names should contain {string}")
    public void verifySearchResults(String expected) {
        List<WebElement> rows = driver.findElements(By.cssSelector("table tbody tr"));
        Assertions.assertFalse(rows.isEmpty(), "Expected at least 1 matching plant");
        for (WebElement row : rows) {
            String name = row.findElement(By.cssSelector("td:first-child")).getText().toLowerCase();
            Assertions.assertTrue(name.contains(expected.toLowerCase()), "Row did not match search: " + name);
        }
    }

    @When("Admin selects category filter containing {string}")
    public void selectCategoryFilterContaining(String keyword) {
        List<WebElement> oldRows = driver.findElements(By.cssSelector("table tbody tr"));
        WebElement oldFirstRow = oldRows.isEmpty() ? null : oldRows.get(0);

        Select dropdown = new Select(
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("select"))));
        boolean selected = false;
        for (WebElement opt : dropdown.getOptions()) {
            String text = opt.getText().trim();
            if (text.equalsIgnoreCase("All " + keyword) || text.equalsIgnoreCase(keyword)) {
                dropdown.selectByVisibleText(text);
                selected = true;
                break;
            }
        }
        Assertions.assertTrue(selected, "Could not find category filter option for: " + keyword);

        if (oldFirstRow != null) {
            try {
                wait.until(ExpectedConditions.stalenessOf(oldFirstRow));
            } catch (TimeoutException ignored) {
            }
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table tbody tr")));
    }

    @Then("Plant table should display plants under {string}")
    public void verifyCategoryFilterResults(String mainCategory) {
        List<String> rowTexts = wait.ignoring(StaleElementReferenceException.class).until(d -> {
            List<WebElement> rows = d.findElements(By.cssSelector("table tbody tr"));
            if (rows.isEmpty())
                return null;
            List<String> texts = new ArrayList<>();
            for (WebElement row : rows) {
                texts.add(row.getText());
            }
            return texts;
        });
        Assertions.assertFalse(rowTexts.isEmpty(), "Expected plants under " + mainCategory);
        for (String text : rowTexts) {
            Assertions.assertTrue(text.contains(mainCategory),
                    "Expected row under " + mainCategory + " but got: " + text);
        }
    }

    @When("Admin clicks the {string} column header")
    public void clickColumnHeader(String colName) {
        List<WebElement> clickables = driver.findElements(
                By.xpath("//thead//th[contains(.,'" + colName + "')]//a | //thead//th[contains(.,'" + colName
                        + "')]//button"));
        WebElement target = !clickables.isEmpty()
                ? clickables.get(0)
                : driver.findElement(By.xpath("//thead//th[contains(.,'" + colName + "')]"));
        target.click();
    }

    @Then("Prices should be sorted ascending")
    public void verifyPricesAscending() {
        List<Double> finalPrices = wait.ignoring(StaleElementReferenceException.class).until(d -> {
            List<Double> prices = getDisplayedPrices();
            if (prices.isEmpty())
                return null;
            List<Double> sorted = new ArrayList<>(prices);
            Collections.sort(sorted);
            return prices.equals(sorted) ? prices : null;
        });
        Assertions.assertNotNull(finalPrices, "Prices were not sorted ascending");
    }

    @Then("Prices should be sorted descending")
    public void verifyPricesDescending() {
        List<Double> finalPrices = wait.ignoring(StaleElementReferenceException.class).until(d -> {
            List<Double> prices = getDisplayedPrices();
            if (prices.isEmpty())
                return null;
            List<Double> sorted = new ArrayList<>(prices);
            sorted.sort(Collections.reverseOrder());
            return prices.equals(sorted) ? prices : null;
        });
        Assertions.assertNotNull(finalPrices, "Prices were not sorted descending");
    }

    @Then("Page should display {string}")
    public void verifyPageContainsText(String expectedText) {
        wait.ignoring(StaleElementReferenceException.class)
                .until(d -> d.findElement(By.tagName("body")).getText().contains(expectedText));
        Assertions.assertTrue(driver.findElement(By.tagName("body")).getText().contains(expectedText));
    }

    @Then("Page should redirect to {string} with message {string}")
    public void verifyRedirectAndMessage(String expectedUrlPart, String expectedMessage) {
        wait.until(d -> d.getCurrentUrl().contains(expectedUrlPart) && !d.getCurrentUrl().contains("/add"));
        verifyPageContainsText(expectedMessage);
    }

    @When("Admin opens the Add Plant page")
    public void openAddPlantPage() {
        driver.get(BASE_URL + "/admin/plants/add");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form")));
    }

    @When("Admin submits plant form with unique name {string}, category {string}, price {string}, quantity {string}")
    public void submitUniquePlantForm(String prefix, String category, String price, String qty) {
        lastUiPlantName = prefix + "_" + (System.currentTimeMillis() % 100000);
        submitPlantForm(lastUiPlantName, category, price, qty);
    }

    @When("Admin submits plant form with name {string}, category {string}, price {string}, quantity {string}")
    public void submitPlantForm(String name, String category, String price, String qty) {
        WebElement nameInput = driver.findElement(By.cssSelector("input[name='name'], #name"));
        nameInput.clear();
        nameInput.sendKeys(name);

        Select catSelect = new Select(
                driver.findElement(By.cssSelector("select[name='categoryId'], #categoryId, select")));
        catSelect.selectByVisibleText(category);

        WebElement priceInput = driver.findElement(By.cssSelector("input[name='price'], #price"));
        priceInput.clear();
        priceInput.sendKeys(price);

        WebElement qtyInput = driver.findElement(By.cssSelector("input[name='quantity'], #quantity"));
        qtyInput.clear();
        qtyInput.sendKeys(qty);

        clickSaveForm();
    }

    @When("Admin clicks Save on the plant form")
    public void clickSaveForm() {
        WebElement saveBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//button[contains(normalize-space(),'Save')] | //form//button[@type='submit']")));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].scrollIntoView({block: 'center'});", saveBtn);
        js.executeScript("arguments[0].click();", saveBtn);
    }

    @Then("The last created UI plant should show price {string}")
    public void verifyLastUiPlantPrice(String expectedPriceText) {
        searchInUi(lastUiPlantName);
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tbody/tr[td[contains(.,'" + lastUiPlantName + "')]]")));
        String actualPrice = row.findElement(By.cssSelector("td:nth-child(3)")).getText().trim();
        Assertions.assertEquals(expectedPriceText, actualPrice);
    }

    @Then("Form should display errors {string}, {string}, {string}, {string}")
    public void verifyFourRequiredErrors(String e1, String e2, String e3, String e4) {
        String body = driver.findElement(By.tagName("body")).getText();
        for (String err : new String[] { e1, e2, e3, e4 }) {
            Assertions.assertTrue(body.contains(err), "Missing error: " + err);
        }
    }

    @Then("Form should display validation message {string}")
    public void verifySingleValidationError(String expectedError) {
        verifyPageContainsText(expectedError);
    }

    @Then("Category dropdown should allow selecting {string} and not main category {string}")
    public void verifySubCategoriesOnly(String subCat, String mainCat) {
        Select catSelect = new Select(
                driver.findElement(By.cssSelector("select[name='categoryId'], #categoryId, select")));
        List<String> selectableTexts = new ArrayList<>();
        for (WebElement opt : catSelect.getOptions()) {
            if (opt.isEnabled()) {
                selectableTexts.add(opt.getText().trim());
            }
        }
        Assertions.assertTrue(selectableTexts.contains(subCat), "Sub-category should be selectable");
        Assertions.assertFalse(selectableTexts.contains(mainCat), "Main category must not be selectable");
    }

    @When("Admin opens URL {string}")
    public void openRelativeUrl(String path) {
        driver.get(BASE_URL + path);
    }

    @When("Admin deletes the last created UI plant and confirms")
    public void deleteLastCreatedUiPlant() {
        deletePlantByName(lastUiPlantName);
    }

    @Then("The last created UI plant should no longer appear in the list")
    public void verifyLastUiPlantRemoved() {
        searchInUi(lastUiPlantName);
        verifyPageContainsText("No plants found");
    }

    @Given("A plant with a sale exists via API for UI delete test")
    public void seedSoldPlantViaApi() {
        String token = getApiToken();
        int subCatId = ensureCactusSubCatId(token);
        soldPlantName = "SoldUI_" + (System.currentTimeMillis() % 100000);
        int plantId = createPlantViaApi(token, soldPlantName, 25.0, 5, subCatId);
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(String.format("{\"plantId\":%d,\"quantity\":1}", plantId))
                .when()
                .post(BASE_URL + "/api/admin/sales");
    }

    @When("Admin deletes the sold plant and confirms")
    public void deleteSoldPlant() {
        deletePlantByName(soldPlantName);
    }

    @Then("The sold plant should still remain in the list")
    public void verifySoldPlantRemains() {
        searchInUi(soldPlantName);
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tbody/tr[td[contains(.,'" + soldPlantName + "')]]")));
        Assertions.assertTrue(row.isDisplayed(), "Sold plant should remain in the list");
    }

    private void deletePlantByName(String plantName) {
        searchInUi(plantName);
        WebElement deleteBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//tbody/tr[td[contains(.,'" + plantName + "')]]//button[contains(.,'Delete')]")));
        deleteBtn.click();
        WebElement confirmBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'modal') or @role='dialog']//button[contains(.,'Delete')]")));
        confirmBtn.click();
    }

    private List<Double> getDisplayedPrices() {
        List<WebElement> cells = driver.findElements(By.cssSelector("table tbody tr td:nth-child(3)"));
        List<Double> prices = new ArrayList<>();
        for (WebElement cell : cells) {
            String raw = cell.getText().replace(",", "").trim();
            prices.add(Double.parseDouble(raw));
        }
        return prices;
    }

    private String getApiToken() {
        RestAssured.baseURI = BASE_URL;
        return given()
                .contentType(ContentType.JSON)
                .body("{\"username\":\"admin\",\"password\":\"Admin@123\"}")
                .when()
                .post("/api/admin/auth/login")
                .jsonPath().getString("data.token");
    }

    private int ensureCactusSubCatId(String token) {
        int mainId = findOrCreateCategory(token, "Indoor", null);
        return findOrCreateCategory(token, "Cactus", mainId);
    }

    private int findOrCreateCategory(String token, String name, Integer parentId) {
        Response res = given()
                .header("Authorization", "Bearer " + token)
                .queryParam("search", name)
                .queryParam("size", 100)
                .when()
                .get("/api/admin/categories");
        var items = res.jsonPath().getList("data.content", Map.class);
        if (items != null) {
            for (Map item : items) {
                if (name.equalsIgnoreCase(String.valueOf(item.get("name")))) {
                    return ((Number) item.get("id")).intValue();
                }
            }
        }
        String body = (parentId == null)
                ? String.format("{\"name\":\"%s\"}", name)
                : String.format("{\"name\":\"%s\",\"parentId\":%d}", name, parentId);
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/admin/categories")
                .jsonPath().getInt("data.id");
    }

    private int createPlantViaApi(String token, String name, double price, int qty, int categoryId) {
        return given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(String.format("{\"name\":\"%s\",\"price\":%.2f,\"quantity\":%d,\"categoryId\":%d}",
                        name, price, qty, categoryId))
                .when()
                .post("/api/admin/plants")
                .jsonPath().getInt("data.id");
    }
}