package group23.api.m4;

import group23.api.common.CatalogApi;
import group23.utils.Names;

/** A plant made for a Sales test. */
public record SalePlant(int id, String name, int categoryId) {

    public static SalePlant create(String adminToken, double price, int stock) {
        int main = CatalogApi.createCategory(adminToken, Names.unique("M"), null);
        int sub = CatalogApi.createCategory(adminToken, Names.unique("S"), main);
        return createIn(adminToken, Names.unique("Sale "), sub, price, stock);
    }

    public static SalePlant createIn(String adminToken, String name, int categoryId, double price, int stock) {
        return new SalePlant(CatalogApi.createPlant(adminToken, name, categoryId, price, stock), name, categoryId);
    }
}
