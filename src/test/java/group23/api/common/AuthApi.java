package group23.api.common;

import group23.base.BaseApi;
import group23.config.ConfigReader;
import io.restassured.response.Response;
import java.util.Map;

/** Login and client registration. */
public class AuthApi extends BaseApi {

    public static Response login(String path, String username, String password) {
        Response r = request(null).body(Map.of("username", username, "password", password)).post(path);
        r.then().statusCode(200);
        return r;
    }

    public static Response adminLogin() {
        return login("/api/admin/auth/login",
                ConfigReader.get("admin.username"), ConfigReader.get("admin.password"));
    }

    public static String adminToken() {
        return adminLogin().jsonPath().getString("data.token");
    }

    public static String clientToken(String username) {
        return login("/api/client/public/auth/login", username, ConfigReader.get("client.password"))
                .jsonPath().getString("data.token");
    }

    private static Map<String, String> account(String username, String fullName) {
        String password = ConfigReader.get("client.password");
        return Map.of("fullName", fullName, "email", username + "@test.com",
                "username", username, "password", password, "confirmPassword", password);
    }

    /** Registers without any extra header (used to check BUG-M5-011). */
    public static Response registerPlain(String username) {
        return request(null).body(account(username, "Api Client")).post("/api/client/public/auth/register");
    }

    public static Response loginAttempt(String username) {
        return request(null)
                .body(Map.of("username", username, "password", ConfigReader.get("client.password")))
                .post("/api/client/public/auth/login");
    }

    /** Creates a client account that can log in, and returns its id. */
    public static String registerClient(String username) {
        Response r = request(null)
                // Needed because of BUG-M5-011, otherwise this account cannot log in
                .header("X-Requested-With", "XMLHttpRequest")
                .body(account(username, "Test Client"))
                .post("/api/client/public/auth/register");
        r.then().statusCode(201);
        return r.jsonPath().getString("data.id");
    }
}
