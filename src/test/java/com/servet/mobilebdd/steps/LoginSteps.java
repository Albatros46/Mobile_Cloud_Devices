package com.servet.mobilebdd.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.servet.mobilebdd.driver.World;
import com.servet.mobilebdd.pages.LoginPage;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class LoginSteps {

    private final World world;
    private LoginPage login;

    public LoginSteps(World world) {
        this.world = world;
    }

    @Given("the login screen is open")
    public void theLoginScreenIsOpen() {
        login = new LoginPage(world.driver()).openFromMenu();
    }

    @When("I log in with username {string} and password {string}")
    public void iLogInWith(String username, String password) {
        login.logIn(username, password);
    }

    @Then("I am logged in")
    public void iAmLoggedIn() {
        assertThat(login.isLoggedIn()).as("the menu offers Log Out").isTrue();
    }

    @Then("the message {string} is shown")
    public void theMessageIsShown(String message) {
        assertThat(login.showsMessage(message)).as("message \"%s\" on screen", message).isTrue();
    }
}
