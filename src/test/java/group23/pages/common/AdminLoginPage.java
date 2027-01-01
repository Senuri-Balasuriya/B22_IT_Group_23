package group23.pages.common;

import group23.base.BasePage;
import group23.config.ConfigReader;

public class AdminLoginPage extends BasePage {

    /** Logs in if needed, then opens the given Admin page. */
    public void openAsAdmin(String path) {
        open("/admin/login");
        waitFor(() -> url().contains("dashboard")
                || !driver().findElements(testId("login-username")).isEmpty());
        if (!url().contains("dashboard")) {
            type(testId("login-username"), ConfigReader.get("admin.username"));
            type(testId("login-password"), ConfigReader.get("admin.password"));
            click(testId("login-submit"));
            waitForUrl("dashboard");
        }
        open(path);
    }
}
