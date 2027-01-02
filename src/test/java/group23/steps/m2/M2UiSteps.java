package group23.steps.m2;

import group23.api.common.AuthApi;
import group23.api.m2.CategoryApi;
import group23.pages.common.AdminLoginPage;
import group23.pages.common.Alerts;
import group23.pages.m2.CategoryPage;
import group23.utils.Names;
import io.cucumber.java.en.*;
import org.openqa.selenium.By;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

public class M2UiSteps {
    private final CategoryPage categories = new CategoryPage();
    private final Alerts alerts = new Alerts();
    private String adminToken, mainName, subName, secondSubName, otherMainName, unusedName, searchName, searchQuery;
    private int mainId, subId, otherMainId, unusedId;

    @Given("the admin is on the M2 Categories page")
    public void onPage() {
        new AdminLoginPage().openAsAdmin("/admin/categories");
        categories.show();
    }

    @Then("the category delete message reports 2 sub-categories")
    public void twoSubcategoriesMessage() {
        String message = "Category cannot be deleted because it has 2 sub-categories.";
        categories.waitFor(() -> categories.bodyText().contains(message));
        assertTrue(categories.bodyText().contains(message), categories.bodyText());
    }

    @Given("M2 UI main and sub-categories exist")
    public void seedCategories() {
        adminToken = AuthApi.adminToken();
        mainName = uniqueCategoryName("Indoor");
        subName = uniqueCategoryName("Cactus");
        mainId = create(mainName, null);
        subId = create(subName, mainId);
        secondSubName = uniqueCategoryName("Fern");
        create(secondSubName, mainId);
        otherMainName = uniqueCategoryName("Outdoor");
        otherMainId = create(otherMainName, null);
        searchName = Names.unique("a");
        searchQuery = "A" + searchName.substring(1, 8);
        create(searchName, null);
    }

    @Given("an unused M2 UI category exists")
    public void unused() {
        adminToken = AuthApi.adminToken();
        unusedName = uniqueCategoryName("Herbs");
        unusedId = create(unusedName, null);
    }

    private int create(String name, Integer parentId) {
        io.restassured.response.Response response = CategoryApi.create(adminToken, name, parentId);
        assertEquals(201, response.statusCode(), response.asString());
        return response.jsonPath().getInt("data.id");
    }

    private String uniqueCategoryName(String prefix) {
        String shortPrefix = prefix.substring(0, Math.min(prefix.length(), 4));
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        return shortPrefix + suffix;
    }

    @When("the admin opens the M2 Add Category page")
    public void addPage() {
        categories.openAdd();
    }

    @When("the admin opens M2 category edit URL 99999")
    public void unknownEdit() {
        categories.openUrl("/admin/categories/edit/99999");
    }

    @When("the admin opens M2 edit page for the main category")
    public void openMainEdit() {
        categories.openEdit(mainId);
    }

    @When("the admin filters M2 categories by parent {string}")
    public void filterParent(String label) {
        if (label.equals("main")) label = mainName;
        categories.selectParentFilter(label);
    }

    @When("the admin sorts M2 categories by Parent")
    public void sortParent() {
        categories.sortByParent();
    }

    @Then("M2 category parents are sorted ascending")
    public void parentSortAscending() {
        List<String> values = categories.parentSortValues();
        assertEquals(values.stream().sorted().toList(), values);
    }

    @When("the admin sorts M2 categories by Parent again")
    public void sortParentAgain() {
        categories.sortByParent();
    }

    @When("the admin sorts M2 categories by Name")
    public void sortByName() {
        categories.sortByName();
    }

    @When("the admin clicks Reset on the M2 Categories page")
    public void clickReset() {
        categories.reset();
    }

    @When("the admin searches for the unused M2 category")
    public void searchUnused() {
        categories.search(unusedName);
    }

    @When("the admin clears the M2 search input and clicks Search without Reset")
    public void clearSearchWithoutReset() {
        categories.clearSearchAndSubmit();
    }

    @Then("the M2 category search input is empty")
    public void searchInputIsEmpty() {
        assertEquals("", categories.searchInputValue(),
                "BUG-M2-003: Reset should clear the Search by name input");
    }

    @Then("the deleted M2 category is not in the Parent filter dropdown")
    public void deletedCategoryNotInParentFilter() {
        assertFalse(categories.parentOptions().contains(unusedName),
                "BUG-M2-004: Deleted main category \"" + unusedName
                        + "\" is still listed in the Parent filter dropdown");
    }

    @Then("M2 category parents are sorted descending")
    public void parentSortDescending() {
        List<String> values = categories.parentSortValues();
        assertEquals(values.stream().sorted(java.util.Comparator.reverseOrder()).toList(), values);
    }

    @Then("all M2 filtered categories have the selected parent")
    public void filteredParent() {
        assertFalse(categories.rows().isEmpty());
        assertTrue(categories.parentSortValues().stream().allMatch(mainName.toLowerCase()::equals));
    }

    @When("the admin moves M2 main category under another main category")
    public void moveMain() {
        categories.openEdit(mainId);
        categories.submit(mainName, otherMainName);
    }

    @When("the admin submits M2 category name {string} under parent {string}")
    public void submit(String name, String parent) {
        if (name.startsWith("unique:")) name = uniqueCategoryName(name.substring(7));
        if (parent.equals("none")) parent = "";
        else if (parent.equals("main")) parent = mainName;
        categories.submit(name, parent);
    }

    @When("the admin searches M2 categories for {string}")
    public void search(String text) {
        categories.search(text);
    }

    @When("the admin searches M2 categories with the partial mixed-case fixture")
    public void searchMixedCaseFixture() {
        categories.search(searchQuery);
    }

    @When("the admin deletes M2 category {string}")
    public void delete(String name) {
        if (name.equals("Herbs")) name = unusedName;
        if (name.equals("Indoor")) name = mainName;
        categories.delete(name);
    }

    @When("the admin confirms the M2 delete prompt")
    public void confirm() {
        categories.confirmDelete();
    }

    @Then("the M2 Category list layout is shown")
    public void layout() {
        assertTrue(categories.addButtonShown());
        assertEquals(List.of("ID", "Name", "Parent", "Actions"), categories.headers());
        assertEquals(10, categories.rows().size());
        List<Integer> ids = categories.rowIds();
        assertEquals(ids.stream().sorted().toList(), ids, "Default category order must be ID ascending");
        assertTrue(categories.everyRowHasEditAndDelete());
        assertTrue(categories.bodyText().contains("Showing 1") && categories.bodyText().contains("of"));
    }

    @Then("only M2 categories containing {string} are shown")
    public void searchResult(String text) {
        for (String row : categories.rowTexts()) {
            assertTrue(row.toLowerCase().contains(text.toLowerCase()), row);
        }
    }

    @Then("the M2 page displays {string}")
    public void pageText(String text) {
        assertTrue(categories.url().contains("/admin/categories"));
        categories.waitFor(() -> categories.bodyText().contains(text));
        assertTrue(categories.bodyText().contains(text));
    }

    @Then("the M2 category form displays {string}")
    public void formError(String error) {
        assertTrue(categories.bodyText().contains(error), categories.bodyText());
    }

    @Then("the M2 parent dropdown contains only the allowed main categories")
    public void dropdown() {
        List<String> options = categories.parentOptions();
        assertTrue(options.contains(otherMainName), options.toString());
        assertFalse(options.contains(mainName), options.toString());
        assertFalse(options.contains(subName), options.toString());
    }

    @Then("M2 category {string} is shown")
    public void shown(String name) {
        if (name.equals("Indoor")) name = mainName;
        if (name.equals("Cactus")) name = subName;
        if (name.equals("Search")) name = searchName;
        categories.waitForName(name);
        assertTrue(categories.namePresent(name), "Expected " + name + " in rows "
                + categories.rowTexts() + "; URL: " + categories.url()
                + "; page text: " + categories.bodyText());
    }

    @Then("M2 category {string} is not shown")
    public void notShown(String name) {
        assertFalse(categories.namePresent(name));
    }

    @Then("the M2 category no longer exists")
    public void deleted() {
        categories.show();
        categories.search(unusedName);
        categories.waitForNoResults();
        assertFalse(categories.namePresent(unusedName));
        assertTrue(categories.bodyText().contains("No category found"));
    }
}
