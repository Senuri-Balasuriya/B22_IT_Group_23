package group23.pages.m1;

import group23.base.BasePage;
import group23.pages.common.AdminLoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

public class DashboardPage extends BasePage {

    public void openDashboard() {
        new AdminLoginPage().openAsAdmin("/admin/dashboard");
    }

    public void refreshDashboard() {
        refresh();
        waitForLoaded();
    }

    public void waitForLoaded() {
        waitFor(() -> driver().findElements(By.tagName("body")).stream().anyMatch(WebElement::isDisplayed));
    }

    public boolean textPresent(String text) {
        return !driver().findElements(By.xpath("//*[contains(normalize-space(.)," + escapeXpath(text) + ")]")).isEmpty();
    }

    public int statByLabel(String label) {
        WebElement labelElement = visible(By.xpath("//*[normalize-space(.)=" + escapeXpath(label) + "]"));
        WebElement card = labelElement.findElement(By.xpath("./ancestor::*[contains(@class,'card')][1]"));
        return Integer.parseInt(card.getText().replaceAll("[^0-9]", "").trim());
    }

    public boolean navHighlighted() {
        return !driver().findElements(By.xpath(
                "//a[contains(@href,'/admin/dashboard') and (contains(@class,'active') or @aria-current='page')]"))
                .isEmpty();
    }

    private String escapeXpath(String text) {
        return "\"" + text.replace("\"", "&quot;") + "\"";
    }
}
