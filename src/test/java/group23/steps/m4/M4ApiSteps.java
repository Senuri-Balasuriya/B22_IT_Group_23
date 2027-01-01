package group23.steps.m4;

import group23.api.common.AuthApi;
import group23.api.common.CatalogApi;
import group23.api.m4.SalePlant;
import group23.api.m4.SalesApi;
import group23.context.TestContext;
import group23.utils.Names;
import io.cucumber.java.en.*;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

/** M4 (Sales) API steps. Common steps are in CommonApiSteps. */
public class M4ApiSteps {
    private final TestContext ctx;

    public M4ApiSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    /** Creates a plant; {alias} is its id and {alias.name} its name. */
    @Given("a sale plant {string} has price {double} and stock {int}")
    public void plant(String alias, double price, int stock) {
        SalePlant p = SalePlant.create(ctx.adminToken, price, stock);
        ctx.vars.put(alias, String.valueOf(p.id()));
        ctx.vars.put(alias + ".name", p.name());
        ctx.vars.put(alias + ".category", String.valueOf(p.categoryId()));
    }

    @Given("the admin has sold {int} of {string}")
    public void sold(int quantity, String alias) {
        ctx.vars.put("saleId", SalesApi.sell(ctx.adminToken, Integer.parseInt(ctx.vars.get(alias)), quantity));
    }

    @Given("a client has bought {int} of {string}")
    public void bought(int quantity, String alias) {
        String name = Names.unique("buy_");
        AuthApi.registerClient(name);
        ctx.vars.put("client", name);
        CatalogApi.buy(AuthApi.clientToken(name), Integer.parseInt(ctx.vars.get(alias)), quantity);
    }

    @When("the admin changes the price of {string} to {double}")
    public void changePrice(String alias, double price) {
        SalesApi.changePrice(ctx.adminToken, Integer.parseInt(ctx.vars.get(alias)), ctx.vars.get(alias + ".name"),
                Integer.parseInt(ctx.vars.get(alias + ".category")), price);
    }

    @Then("the status code is {int} or {int}")
    public void statusEither(int a, int b) {
        int actual = ctx.response.statusCode();
        assertTrue(actual == a || actual == b, ctx.response.asString());
    }

    @Then("the response reports {string}")
    public void reports(String text) {
        // The text may be the message or one of the field errors
        assertTrue(ctx.response.asString().contains("\"" + text + "\""), ctx.response.asString());
    }

    @Then("the field {string} has the error {string}")
    public void fieldError(String field, String error) {
        assertEquals(error, ctx.response.jsonPath().getString("errors." + field), ctx.response.asString());
    }

    @Then("the sale total is {string} and the customer is {string}")
    public void totalAndCustomer(String total, String customer) {
        assertTrue(ctx.response.asString().contains("\"totalPrice\":" + total), ctx.response.asString());
        assertEquals(customer, ctx.response.jsonPath().getString("data.customer"));
    }

    @Then("the stock of {string} is {int}")
    public void stock(String alias, int expected) {
        assertEquals(expected, SalesApi.stock(ctx.adminToken, Integer.parseInt(ctx.vars.get(alias))));
    }

    private List<String> customers() {
        List<String> list = ctx.response.jsonPath().getList("data.content.customer", String.class);
        assertNotNull(list, ctx.response.asString());
        return list;
    }

    @Then("every listed sale has customer {string}")
    public void allCustomers(String customer) {
        String expected = ctx.fill(customer);
        assertFalse(customers().isEmpty(), "No sales were returned");
        assertTrue(customers().stream().allMatch(expected::equals), customers().toString());
    }

    @Then("{int} sales are listed")
    public void count(int expected) {
        assertEquals(expected, customers().size(), ctx.response.asString());
    }

    @Then("the listed sale has total {string}")
    public void listedTotal(String total) {
        assertEquals(1, customers().size(), ctx.response.asString());
        assertTrue(ctx.response.asString().contains("\"totalPrice\":" + total), ctx.response.asString());
    }
}
