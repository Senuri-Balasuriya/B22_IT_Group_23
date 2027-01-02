package group23.api.m6;

import group23.api.common.AuthApi;
import group23.api.common.CatalogApi;
import group23.base.BaseApi;
import io.restassured.response.Response;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** REST Assured helpers for M6 (Client Catalog, Buy Plant, My Purchases). */
public class ClientCatalogApi extends BaseApi {

    public static Response getPublicPlants(Map<String, ?> queryParams) {
        return request(null).queryParams(queryParams).get("/api/client/public/plants");
    }

    public static int getAdminPlantStock(String adminToken, int plantId) {
        Response r = request(adminToken).get("/api/admin/plants/" + plantId);
        r.then().statusCode(200);
        return r.jsonPath().getInt("data.quantity");
    }

    public static void updatePlantPrice(String adminToken, int plantId, String name, int categoryId, double price) {
        int currentStock = getAdminPlantStock(adminToken, plantId);
        updatePlant(adminToken, plantId, name, categoryId, price, currentStock);
    }

    public static void updatePlant(String adminToken, int plantId, String name, int categoryId, double price, int stock) {
        request(adminToken)
                .body(Map.of("name", name, "price", price, "quantity", stock, "categoryId", categoryId))
                .put("/api/admin/plants/" + plantId)
                .then()
                .statusCode(200);
    }

    /** Finds a plant by exact name (case-insensitive) via Admin API, or returns null. */
    public static Integer findPlantIdByName(String adminToken, String name) {
        Response res = request(adminToken)
                .queryParam("search", name)
                .queryParam("size", 100)
                .get("/api/admin/plants");
        res.then().statusCode(200);

        List<Map<String, Object>> items = res.jsonPath().getList("data.content");
        if (items != null) {
            for (Map<String, Object> item : items) {
                Object itemName = item.get("name");
                if (itemName != null && name.equalsIgnoreCase(itemName.toString())) {
                    return ((Number) item.get("id")).intValue();
                }
            }
        }
        return null;
    }

    /** Reuses an existing plant by realistic name (resetting category, price, and stock) or creates it. */
    public static int ensurePlant(String adminToken, String name, int categoryId, double price, int stock) {
        Integer existingId = findPlantIdByName(adminToken, name);
        if (existingId != null) {
            updatePlant(adminToken, existingId, name, categoryId, price, stock);
            return existingId;
        }
        return CatalogApi.createPlant(adminToken, name, categoryId, price, stock);
    }

    /** Registers a fresh client with a realistic username (base, base_2, base_3, ...). */
    public static String registerRealisticClient(String adminToken, String baseUsername) {
        Response res = request(adminToken)
                .queryParam("search", baseUsername)
                .queryParam("size", 100)
                .get("/api/admin/users");
        res.then().statusCode(200);

        Set<String> taken = new HashSet<>();
        List<Map<String, Object>> items = res.jsonPath().getList("data.content");
        if (items != null) {
            for (Map<String, Object> item : items) {
                Object username = item.get("username");
                if (username != null) {
                    taken.add(username.toString().toLowerCase(Locale.ROOT));
                }
            }
        }

        String candidate = baseUsername;
        int suffix = 2;
        while (taken.contains(candidate.toLowerCase(Locale.ROOT))) {
            candidate = baseUsername + "_" + suffix++;
        }
        AuthApi.registerClient(candidate);
        return candidate;
    }

    /** Finds an existing category by exact name and parent (case-insensitive), or creates it. */
    public static int findOrCreateCategory(String adminToken, String name, Integer parentId) {
        Response res = request(adminToken)
                .queryParam("search", name)
                .queryParam("size", 100)
                .get("/api/admin/categories");
        res.then().statusCode(200);

        List<Map<String, Object>> items = res.jsonPath().getList("data.content");
        if (items != null) {
            for (Map<String, Object> item : items) {
                Object itemName = item.get("name");
                Object itemParent = item.get("parentId");
                boolean nameMatches = itemName != null && name.equalsIgnoreCase(itemName.toString());
                boolean parentMatches = (parentId == null && itemParent == null)
                        || (parentId != null && itemParent != null
                        && parentId.intValue() == ((Number) itemParent).intValue());
                if (nameMatches && parentMatches) {
                    return ((Number) item.get("id")).intValue();
                }
            }
        }
        return CatalogApi.createCategory(adminToken, name, parentId);
    }

    public static List<Map<String, Object>> extractContent(Response response) {
        return response.jsonPath().getList("data.content");
    }
}
