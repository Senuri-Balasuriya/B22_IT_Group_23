package group23.api.m4;

import group23.base.BaseApi;
import io.restassured.response.Response;
import java.util.Map;

/** Admin sales and the plant stock they change. */
public class SalesApi extends BaseApi {

    public static int stock(String adminToken, int plantId) {
        Response r = request(adminToken).get("/api/admin/plants/" + plantId);
        r.then().statusCode(200);
        return r.jsonPath().getInt("data.quantity");
    }

    /** Sells as Admin and returns the sale id. */
    public static String sell(String adminToken, int plantId, int quantity) {
        Response r = request(adminToken).body(Map.of("plantId", plantId, "quantity", quantity))
                .post("/api/admin/sales");
        r.then().statusCode(201);
        return r.jsonPath().getString("data.id");
    }

    public static void changePrice(String adminToken, int plantId, String name, int categoryId, double price) {
        request(adminToken)
                .body(Map.of("name", name, "price", price,
                        "quantity", stock(adminToken, plantId), "categoryId", categoryId))
                .put("/api/admin/plants/" + plantId).then().statusCode(200);
    }
}
