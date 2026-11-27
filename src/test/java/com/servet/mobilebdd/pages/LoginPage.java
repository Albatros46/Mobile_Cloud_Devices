package com.servet.mobilebdd.pages;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;

public final class LoginPage extends BasePage {

    @AndroidFindBy(id = AndroidIds.PREFIX + "menuIV")
    private WebElement menuButton;

    @AndroidFindBy(uiAutomator = "new UiSelector().text(\"Log In\")")
    private WebElement logInMenuItem;

    @AndroidFindBy(id = AndroidIds.PREFIX + "nameET")
    private WebElement username;

    @AndroidFindBy(id = AndroidIds.PREFIX + "passwordET")
    private WebElement password;

    @AndroidFindBy(id = AndroidIds.PREFIX + "loginBtn")
    private WebElement loginButton;

    public LoginPage(AndroidDriver driver) {
        super(driver);
    }

    public LoginPage openFromMenu() {
        tap(menuButton);
        tap(logInMenuItem);
        visible(loginButton);
        return this;
    }

    public void logIn(String user, String pass) {
        type(username, user);
        type(password, pass);
        tap(loginButton);
    }

    /** İleti ekrandayken doğrudur; metne göre eşleşir, bu yüzden hangi alanın gösterdiğine bağlı değildir. */
    public boolean showsMessage(String message) {
        requireNoQuote(message);
        try {
            visible(AppiumBy.androidUIAutomator("new UiSelector().text(\"" + message + "\")"));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Oturum açmış bir kullanıcı menüde "Log In" yerine "Log Out" görür. */
    public boolean isLoggedIn() {
        try {
            tap(menuButton);
            visible(AppiumBy.androidUIAutomator("new UiSelector().text(\"Log Out\")"));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // metin bir locator dizesine girer, bu yüzden tırnaklar onu bozar
    private static void requireNoQuote(String text) {
        if (text.contains("\"")) {
            throw new IllegalArgumentException("Message must not contain quotes: " + text);
        }
    }
}
