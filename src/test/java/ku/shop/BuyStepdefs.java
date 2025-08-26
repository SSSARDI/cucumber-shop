package ku.shop;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import static org.junit.jupiter.api.Assertions.*;

public class BuyStepdefs {
    private ProductCatalog catalog;
    private Order order;
    private Order customerAOrder;
    private Order customerBOrder;
    private Exception lastException;
    private boolean customerASuccess = false;
    private boolean customerBSuccess = false;

    @Given("the store is ready to service customers")
    public void the_store_is_ready_to_service_customers() {
        catalog = new ProductCatalog();
        order = new Order();
        customerAOrder = new Order();
        customerBOrder = new Order();
        lastException = null;
        customerASuccess = false;
        customerBSuccess = false;
    }

    @Given("a product {string} with price {float} and stock of {int} exists")
    public void a_product_exists(String name, double price, int stock) {
        catalog.addProduct(name, price, stock);
    }

    @When("I buy {string} with quantity {int}")
    public void i_buy_with_quantity(String name, int quantity) {
        try {
            Product product = catalog.getProduct(name);
            order.addItem(product, quantity);
            lastException = null;
        } catch (IllegalArgumentException e) {
            lastException = e;
        }
    }

    @When("I try to buy {string} with quantity {int}")
    public void i_try_to_buy_with_quantity(String name, int quantity) {
        try {
            Product product = catalog.getProduct(name);
            order.addItem(product, quantity);
            lastException = null;
        } catch (IllegalArgumentException e) {
            lastException = e;
        }
    }

    @When("customer A buys {string} with quantity {int}")
    public void customer_a_buys_with_quantity(String name, int quantity) {
        try {
            Product product = catalog.getProduct(name);
            customerAOrder.addItem(product, quantity);
            customerASuccess = true;
        } catch (IllegalArgumentException e) {
            customerASuccess = false;
        }
    }

    @When("customer B tries to buy {string} with quantity {int}")
    public void customer_b_tries_to_buy_with_quantity(String name, int quantity) {
        try {
            Product product = catalog.getProduct(name);
            customerBOrder.addItem(product, quantity);
            customerBSuccess = true;
        } catch (IllegalArgumentException e) {
            customerBSuccess = false;
        }
    }

    @Then("total should be {float}")
    public void total_should_be(double expectedTotal) {
        assertEquals(expectedTotal, order.getTotal(), 0.01);
    }

    @Then("I should get insufficient stock error")
    public void i_should_get_insufficient_stock_error() {
        assertNotNull(lastException, "Expected IllegalArgumentException but got none");
        assertTrue(lastException instanceof IllegalArgumentException,
                "Expected IllegalArgumentException but got: " + lastException.getClass().getSimpleName());
    }

    @Then("the error message should contain {string}")
    public void the_error_message_should_contain(String expectedText) {
        assertNotNull(lastException, "No exception was thrown");
        assertTrue(lastException.getMessage().contains(expectedText),
                "Error message '" + lastException.getMessage() + "' does not contain '" + expectedText + "'");
    }

    @Then("remaining stock for {string} should be {int}")
    public void remaining_stock_should_be(String productName, int expectedStock) {
        Product product = catalog.getProduct(productName);
        assertEquals(expectedStock, product.getStock(),
                "Expected stock for " + productName + " to be " + expectedStock + " but was " + product.getStock());
    }

    @Then("customer A should succeed")
    public void customer_a_should_succeed() {
        assertTrue(customerASuccess, "Customer A should have succeeded in purchasing");
    }

    @Then("customer B should get insufficient stock error")
    public void customer_b_should_get_insufficient_stock_error() {
        assertFalse(customerBSuccess, "Customer B should have failed due to insufficient stock");
    }

    @Then("the purchase should be {string}")
    public void the_purchase_should_be(String expectedResult) {
        if (expectedResult.equals("successful")) {
            assertNull(lastException, "Expected successful purchase but got exception: " +
                    (lastException != null ? lastException.getMessage() : "none"));
        } else if (expectedResult.equals("failed")) {
            assertNotNull(lastException, "Expected failed purchase but no exception was thrown");
            assertTrue(lastException instanceof IllegalArgumentException,
                    "Expected IllegalArgumentException but got: " + lastException.getClass().getSimpleName());
        }
    }
}