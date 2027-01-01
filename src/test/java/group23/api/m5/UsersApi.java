package group23.api.m5;

import group23.base.BaseApi;

/** Admin actions on Client users. */
public class UsersApi extends BaseApi {

    public static void deactivate(String adminToken, String userId) {
        request(adminToken).patch("/api/admin/users/" + userId + "/deactivate").then().statusCode(200);
    }
}
