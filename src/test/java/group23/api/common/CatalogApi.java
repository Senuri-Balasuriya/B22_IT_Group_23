package group23.api.common;

import group23.base.BaseApi;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.Map;

/** Categories, plants and purchases used as test data by several modules. */
public class CatalogApi extends BaseApi {

    public static int createCategory(String adminToken, String name, Integer parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        if (parentId != null) body.put("parentId", parentId);
        Response r = request(adminToken).body(body).post("/api/admin/categories");
        if (r.statusCode() != 201) {
            throw new AssertionError("Category creation failed with HTTP " + r.statusCode()
                    + ": " + r.asString());
        }
        return r.jsonPath().getInt("data.id");
    }

    public static int createPlant(String adminToken, String name, int categoryId, double price, int stock) {
        Response r = request(adminToken)
                .body(Map.of("name", name, "price", price, "quantity", stock, "categoryId", categoryId))
                .post("/api/admin/plants");
        if (r.statusCode() != 201) {
            throw new AssertionError("Plant creation failed with HTTP " + r.statusCode()
                    + ": " + r.asString());
        }
        return r.jsonPath().getInt("data.id");
    }

    public static void buy(String clientToken, int plantId, int quantity) {
        request(clientToken).body(Map.of("plantId", plantId, "quantity", quantity))
                .post("/api/client/purchases").then().statusCode(201);
    }
}
