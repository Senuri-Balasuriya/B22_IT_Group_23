package group23.context;

import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;

/** Data shared by the step classes in one scenario. PicoContainer creates a new one each time. */
public class TestContext {
    public Response response;
    public String adminToken, adminId, clientName, clientId, clientToken;
    /** Values for {placeholders} in feature files. */
    public final Map<String, String> vars = new HashMap<>();

    public String fill(String text) {
        for (Map.Entry<String, String> v : vars.entrySet()) {
            text = text.replace("{" + v.getKey() + "}", v.getValue());
        }
        return text;
    }
}
