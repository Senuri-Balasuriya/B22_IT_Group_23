package group23.api.m1;

import group23.base.BaseApi;
import io.restassured.response.Response;
import java.util.List;
import java.util.Map;

public class DashboardApi extends BaseApi {

    public static Response summary(String adminToken) {
        return request(adminToken).get("/api/admin/dashboard/summary");
    }

    public static Response categories(String adminToken) {
        return request(adminToken).queryParam("size", 100).get("/api/admin/categories");
    }

    public static Response plants(String adminToken) {
        return request(adminToken).queryParam("size", 100).get("/api/admin/plants");
    }

    public static Response sales(String adminToken) {
        return request(adminToken).queryParam("size", 100).get("/api/admin/sales");
    }

    public static Response users(String adminToken) {
        return request(adminToken).queryParam("size", 100).get("/api/admin/users");
    }

    public static int pagedCount(Response response) {
        Integer total = integerValue(response, "data.totalElements", "data.total");
        if (total != null) return total;

        List<?> content = response.jsonPath().getList("data.content");
        if (content == null) {
            throw new IllegalStateException("List response has neither a total nor data.content: "
                    + response.asString());
        }
        return content.size();
    }

    public static int lowStockCount(Response response) {
        Integer count = integerValue(response,
                "data.plants.lowStock", "data.lowStock", "data.lowStockCount");
        if (count != null) return count;

        List<?> content = response.jsonPath().getList("data.content");
        if (content == null) {
            throw new IllegalStateException("Response contains no low-stock count or data.content: "
                    + response.asString());
        }
        int low = 0;
        for (Object item : content) {
            if (!(item instanceof Map<?, ?> plant)) {
                throw new IllegalStateException("Plant list contains an invalid item: " + item);
            }
            Object quantity = plant.get("quantity");
            if (quantity instanceof Number && ((Number) quantity).intValue() < 5) low++;
        }
        return low;
    }

    public static String revenueText(Response response) {
        Object revenue = response.jsonPath().get("data.sales.revenue");
        if (revenue == null) revenue = response.jsonPath().get("data.revenue");
        if (revenue == null) revenue = response.jsonPath().get("data.totalRevenue");
        return revenue == null ? null : revenue.toString();
    }

    public static int clientCount(Response response, String status) {
        List<?> content = response.jsonPath().getList("data.content");
        if (content == null) {
            throw new IllegalStateException("User list response has no data.content: "
                    + response.asString());
        }
        int count = 0;
        for (Object item : content) {
            if (!(item instanceof Map<?, ?> user)) {
                throw new IllegalStateException("User list contains an invalid item: " + item);
            }
            Object role = user.get("role");
            if (!"CLIENT".equalsIgnoreCase(String.valueOf(role))) continue;
            if (status == null || status.equalsIgnoreCase(String.valueOf(user.get("status")))) count++;
        }
        return count;
    }

    private static Integer integerValue(Response response, String... paths) {
        for (String path : paths) {
            Object value = response.jsonPath().get(path);
            if (value instanceof Number number) return number.intValue();
        }
        return null;
    }
}
