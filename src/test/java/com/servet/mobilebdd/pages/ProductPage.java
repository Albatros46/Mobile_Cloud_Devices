package com.servet.mobilebdd.pages;

import java.util.List;

import org.openqa.selenium.WebElement;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;

public final class ProductPage extends BasePage {

    @AndroidFindBy(id = AndroidIds.PREFIX + "productTV")
    private WebElement name;

    @AndroidFindBy(id = AndroidIds.PREFIX + "noTV")
    private WebElement quantityLabel;

    @AndroidFindBy(id = AndroidIds.PREFIX + "plusIV")
    private WebElement plusButton;

    @AndroidFindBy(id = AndroidIds.PREFIX + "minusIV")
    private WebElement minusButton;

    @AndroidFindBy(id = AndroidIds.PREFIX + "cartBt")
    private WebElement addToCartButton;

    @AndroidFindBy(id = AndroidIds.PREFIX + "cartIV")
    private WebElement cartIcon;

    public ProductPage(AndroidDriver driver) {
        super(driver);
    }

    /** Ayrıntı ekranı gösterilene kadar bekler, böylece dokunuşlar önceki ekrana değil bu ekrana isabet eder. */
    public ProductPage waitUntilShown() {
        visible(name);
        visible(addToCartButton);
        return this;
    }

    public String name() {
        return textOf(name);
    }

    public int quantity() {
        return Integer.parseInt(textOf(quantityLabel).trim());
    }

    /** Miktar değişene kadar bekler, böylece sonraki okuma yeni değeri görür. */
    public void increase() {
        changeQuantity(plusButton);
    }

    public void decrease() {
        changeQuantity(minusButton);
    }

    /** Sepet rozeti beklenen sayıyı gösterene kadar bekler, böylece ekleme doğrulanır. */
    public void addToCart() {
        int expected = cartCount() + quantity();
        tap(addToCartButton);
        wait.until(d -> cartCount() == expected);
    }

    public CartPage openCart() {
        tap(cartIcon);
        return new CartPage(driver).waitUntilShown();
    }

    private void changeQuantity(WebElement button) {
        int before = quantity();
        tap(button);
        wait.until(d -> quantity() != before);
    }

    /** Sepet rozeti sayısı; rozet yokken 0'dır, findElements bunu istisna fırlatmadan bildirir. */
    private int cartCount() {
        List<WebElement> badges = driver.findElements(AppiumBy.id(AndroidIds.PREFIX + "cartTV"));
        if (badges.isEmpty() || badges.get(0).getText().isBlank()) {
            return 0;
        }
        return Integer.parseInt(badges.get(0).getText().trim());
    }
}
