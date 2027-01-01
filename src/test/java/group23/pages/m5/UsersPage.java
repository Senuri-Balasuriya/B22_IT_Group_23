package group23.pages.m5;

import group23.base.BasePage;
import group23.base.Browser;
import group23.pages.common.AdminLoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import java.time.Instant;
import java.util.List;

/** Admin App: Users. */
public class UsersPage extends BasePage {

    public void show() {
        new AdminLoginPage().openAsAdmin("/admin/users");
        waitFor(() -> rowCount() > 0);
    }

    private By row(String username) {
        return By.xpath("//tbody[@id='users-body']/tr[td[1][normalize-space()='" + username + "']]");
    }

    private List<WebElement> rows() {
        return driver().findElements(By.cssSelector("#users-body tr[data-id]"));
    }

    public int rowCount() {
        return rows().size();
    }

    public boolean has(String username) {
        return !driver().findElements(row(username)).isEmpty();
    }

    public void waitForRow(String username) {
        visible(row(username));
    }

    public void search(String value) {
        type(testId("user-search"), value);
        click(testId("user-search-button"));
        waitForUrl("search=");
    }

    public void filterStatus(String label) {
        new Select(visible(testId("user-status-filter"))).selectByVisibleText(label);
    }

    public List<String> headers() {
        return texts(By.cssSelector("#users-table th")).stream()
                .map(h -> h.replaceAll("[^A-Za-z ]", "").trim()).toList();
    }

    public List<Instant> registeredDates() {
        return driver().findElements(By.cssSelector(".user-registered")).stream()
                .map(c -> Instant.parse(c.getAttribute("title"))).toList();
    }

    public String badgeClass(String username) {
        return visible(row(username)).findElement(By.cssSelector(".badge")).getAttribute("class");
    }

    public boolean everyEmailContains(String part) {
        return rowCount() > 0 && rows().stream().allMatch(r -> r.findElement(By.cssSelector(".user-email"))
                .getText().toLowerCase().contains(part));
    }

    public String buttonText(String username) {
        return visible(row(username)).findElement(By.tagName("button")).getText().trim();
    }

    /** For each row, the texts of the buttons and links in its last column. */
    public List<List<String>> rowActions() {
        return rows().stream().map(r -> r
                .findElements(By.cssSelector("td:last-child button, td:last-child a")).stream()
                .map(e -> e.getText().trim()).toList()).toList();
    }

    public void clickAction(String action, String username) {
        search(username);
        waitFor(() -> rowCount() == 1);
        click(By.cssSelector("button[aria-label='" + action + " " + username + "']"));
    }

    public void waitStatus(String username, String status) {
        Browser.waiter().until(d -> d.findElement(row(username))
                .findElement(By.cssSelector(".user-status .badge")).getText().equals(status));
    }

    public String registeredDate(String username) {
        return visible(row(username)).findElement(By.cssSelector(".user-registered")).getText();
    }

    public void waitEmptyMessage(String message) {
        waitText(testId("users-empty"), message);
    }
}
