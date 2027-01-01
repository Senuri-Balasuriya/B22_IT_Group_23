package group23.api.m2;

import group23.base.BaseApi;
import io.restassured.response.Response;
import java.util.Map;

public class CategoryApi extends BaseApi {

    public static Response create(String token, String name, Integer parentId) {
        Map<String, Object> body = new java.util.HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        return request(token).body(body).post("/api/admin/categories");
    }

    public static Response createNameOnly(String token, Integer parentId) {
        return request(token).body(Map.of("parentId", parentId == null ? "" : parentId))
                .post("/api/admin/categories");
    }

    public static Response update(String token, int id, String name, Integer parentId) {
        return request(token).body(Map.of("name", name, "parentId",
                parentId == null ? "" : parentId))
                .put("/api/admin/categories/" + id);
    }

    public static Response delete(String token, int id) {
        return request(token).delete("/api/admin/categories/" + id);
    }

    public static Response get(String token, int id) {
        return request(token).get("/api/admin/categories/" + id);
    }

    public static Response list(String token, String query) {
        return request(token).get("/api/admin/categories" + query);
    }
}
