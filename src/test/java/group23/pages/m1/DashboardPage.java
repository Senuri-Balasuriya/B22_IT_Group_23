package group23.pages.m1;

import group23.base.BasePage;
import group23.pages.common.AdminLoginPage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class DashboardPage extends BasePage {

    private static final Pattern TWO_DECIMAL_NUMBER = Pattern.compile("\\d[0-9,]*\\.\\d{2}");

    public void openDashboard() {
        new AdminLoginPage().openAsAdmin("/admin/dashboard");
        waitForLoaded();
    }

    public void refreshDashboard() {
        refresh();
        waitForLoaded();
    }

    public void waitForLoaded() {
        waitFor(() -> {
            String body = bodyText();
            return body.contains("Categories")
                    && body.contains("Plants")
                    && body.contains("Sales")
                    && !body.contains("Loading")
                    && TWO_DECIMAL_NUMBER.matcher(body).find();
        });
    }

    public String bodyText() {
        List<WebElement> bodies = driver().findElements(By.tagName("body"));
        return bodies.isEmpty() ? "" : bodies.get(0).getText();
    }

    public String cardText(String heading) {
        String lower = heading.toLowerCase(Locale.ROOT);
        return driver().findElements(By.cssSelector(".card")).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .filter(t -> t.toLowerCase(Locale.ROOT).contains(lower))
                .min(Comparator.comparingInt(String::length))
                .orElseGet(this::bodyText);
    }

    public boolean cardContainsNumber(String heading, int value) {
        String formatted = formatInt(value);
        String text = cardText(heading);
        Pattern exact = Pattern.compile("(?<!\\d)" + Pattern.quote(formatted) + "(?!\\d)");
        return exact.matcher(text).find();
    }

    public boolean cardContainsMoney(String heading, BigDecimal value) {
        String formatted = formatMoney(value);
        String text = cardText(heading);
        return text.contains(formatted);
    }

    public boolean hasTwoDecimalRevenue() {
        return TWO_DECIMAL_NUMBER.matcher(cardText("Sales")).find();
    }

    public boolean navHighlighted() {
        return !driver().findElements(By.xpath(
                "//a[contains(@href,'/admin/dashboard') and (contains(@class,'active') or @aria-current='page')]"))
                .isEmpty();
    }

    public String topBarText(String adminPath) {
        open(adminPath);
        waitFor(() -> !driver().findElements(By.cssSelector("header, nav, .navbar, .navbar-brand")).isEmpty());
        List<WebElement> brands = driver().findElements(By.cssSelector(".navbar-brand, header .brand, nav a.navbar-brand"));
        for (WebElement brand : brands) {
            if (brand.isDisplayed() && !brand.getText().isBlank()) {
                return brand.getText().trim();
            }
        }
        List<WebElement> bars = driver().findElements(By.cssSelector("header, nav, .navbar"));
        for (WebElement bar : bars) {
            if (bar.isDisplayed() && !bar.getText().isBlank()) {
                return bar.getText().trim();
            }
        }
        return bodyText();
    }

    public static String formatInt(int value) {
        return NumberFormat.getIntegerInstance(Locale.US).format(value);
    }

    public static String formatMoney(BigDecimal value) {
        DecimalFormat df = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(value);
    }
}
