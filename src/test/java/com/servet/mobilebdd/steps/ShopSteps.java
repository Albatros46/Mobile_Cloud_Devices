package com.servet.mobilebdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.servet.mobilebdd.driver.World;
import com.servet.mobilebdd.pages.CartPage;
import com.servet.mobilebdd.pages.CatalogPage;
import com.servet.mobilebdd.pages.ProductPage;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class ShopSteps {

    private final World world;
    private CatalogPage catalog;
    private ProductPage product;
    private CartPage cart;
    private String firstProductName;

    public ShopSteps(World world) {
        this.world = world;
    }

    @Given("the catalog is shown")
    public void theCatalogIsShown() {
        catalog = new CatalogPage(world.driver()).waitUntilShown();
    }

    @Then("the first product shows a name and a price")
    public void theFirstProductShowsANameAndAPrice() {
        assertThat(catalog.firstProductName()).isNotBlank();
        assertThat(catalog.firstProductPrice()).matches("\\$\\s?\\d+([.,]\\d{2})?");
    }

    @When("I open the first product")
    public void iOpenTheFirstProduct() {
        firstProductName = catalog.firstProductName();
        product = catalog.openFirstProduct();
    }

    @Then("the product page shows the name of the first product")
    public void theProductPageShowsTheNameOfTheFirstProduct() {
        assertThat(product.name()).isEqualTo(firstProductName);
    }

    @When("I increase the quantity")
    public void iIncreaseTheQuantity() {
        product.increase();
    }

    @When("I decrease the quantity")
    public void iDecreaseTheQuantity() {
        product.decrease();
    }

    @Then("the quantity is {int}")
    public void theQuantityIs(int expected) {
        assertThat(product.quantity()).isEqualTo(expected);
    }

    @When("I add the product to the cart")
    public void iAddTheProductToTheCart() {
        product.addToCart();
    }

    @When("I open the cart")
    public void iOpenTheCart() {
        cart = product.openCart();
    }

    @Then("the cart contains the first product")
    public void theCartContainsTheFirstProduct() {
        assertThat(cart.productNames()).containsExactly(firstProductName);
    }

    @Then("the cart shows {string}")
    public void theCartShows(String text) {
        assertThat(cart.itemCountText()).isEqualTo(text);
    }

    @When("I remove the product from the cart")
    public void iRemoveTheProductFromTheCart() {
        cart.removeFirst();
    }

    @Then("the cart is empty")
    public void theCartIsEmpty() {
        assertThat(cart.isEmpty()).as("the cart shows \"No Items\"").isTrue();
    }
}
