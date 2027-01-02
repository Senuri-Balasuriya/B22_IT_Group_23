package group23.api.m1;

import group23.base.BaseApi;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DashboardApi extends BaseApi {

    private static final Pattern RAW_REVENUE = Pattern.compile(
            "\"(?:totalRevenue|revenue)\"\\s*:\\s*\"?([0-9,]+(?:\\.\\d+)?)\"?");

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

    public static Response usersByStatus(String adminToken, String status) {
        return request(adminToken)
                .queryParam("status", status)
                .queryParam("size", 1)
                .get("/api/admin/users");
    }

    public static Response usersSearch(String adminToken, String search) {
        return request(adminToken)
                .queryParam("search", search)
                .queryParam("size", 10)
                .get("/api/admin/users");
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

    public static int mainCategoriesCount(Response summary) {
        return requireInt(summary,
                "data.categories.mainCategories",
                "data.categories.main",
                "data.mainCategories");
    }

    public static int subCategoriesCount(Response summary) {
        return requireInt(summary,
                "data.categories.subCategories",
                "data.categories.sub",
                "data.subCategories");
    }

    public static int totalPlantsCount(Response summary) {
        return requireInt(summary,
                "data.plants.total",
                "data.totalPlants");
    }

    public static int lowStockCount(Response response) {
        Integer count = integerValue(response,
                "data.plants.lowStock",
                "data.plants.lowStockCount",
                "data.lowStock",
                "data.lowStockCount");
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

    public static int totalSalesCount(Response summary) {
        return requireInt(summary,
                "data.sales.total",
                "data.totalSales");
    }

    public static int totalUsersCount(Response summary) {
        return requireInt(summary,
                "data.users.total",
                "data.clients.total",
                "data.totalUsers",
                "data.totalClients");
    }

    public static int activeUsersCount(Response summary) {
        return requireInt(summary,
                "data.users.active",
                "data.clients.active",
                "data.activeUsers",
                "data.activeClients");
    }

    public static int inactiveUsersCount(Response summary) {
        return requireInt(summary,
                "data.users.inactive",
                "data.clients.inactive",
                "data.inactiveUsers",
                "data.inactiveClients");
    }

    /** Reads revenue from raw JSON so trailing zeroes like 125.00 are preserved. */
    public static String revenueText(Response response) {
        Matcher m = RAW_REVENUE.matcher(response.asString());
        if (m.find()) {
            return m.group(1);
        }
        Object revenue = response.jsonPath().get("data.sales.revenue");
        if (revenue == null) revenue = response.jsonPath().get("data.sales.totalRevenue");
        if (revenue == null) revenue = response.jsonPath().get("data.revenue");
        if (revenue == null) revenue = response.jsonPath().get("data.totalRevenue");
        return revenue == null ? null : revenue.toString();
    }

    public static BigDecimal revenueAmount(Response response) {
        String text = revenueText(response);
        if (text == null || text.isBlank()) {
            throw new IllegalStateException("Dashboard response has no revenue field: " + response.asString());
        }
        return new BigDecimal(text.replace(",", ""));
    }

    public static int clientCount(String adminToken, String status) {
        if (status == null) {
            return pagedCount(users(adminToken));
        }
        return pagedCount(usersByStatus(adminToken, status));
    }

    private static int requireInt(Response response, String... paths) {
        Integer value = integerValue(response, paths);
        if (value == null) {
            throw new AssertionError("Missing numeric dashboard field " + String.join(" / ", paths)
                    + ": " + response.asString());
        }
        return value;
    }

    private static Integer integerValue(Response response, String... paths) {
        for (String path : paths) {
            Object value = response.jsonPath().get(path);
            if (value instanceof Number number) return number.intValue();
        }
        return null;
    }
}
