package group23.base;

import group23.config.ConfigReader;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import static io.restassured.RestAssured.given;

/** Common REST Assured setup. */
public abstract class BaseApi {

    /** A request, with a token if one is given (null = guest). */
    public static RequestSpecification request(String token) {
        RequestSpecification spec = given().baseUri(ConfigReader.get("base.url")).contentType(ContentType.JSON);
        if (token != null) spec.header("Authorization", "Bearer " + token);
        return spec;
    }
}
