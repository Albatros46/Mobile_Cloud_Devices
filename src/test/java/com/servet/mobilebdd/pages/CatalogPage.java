package com.servet.mobilebdd.pages;

import java.util.List;

import org.openqa.selenium.WebElement;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;

/**
 * Yalnızca ilk karta dokunulabilir: başka herhangi bir kartı açmak uygulamayı çökertir (bilinen hata MDA-03),
 * bu yüzden bu sayfa başka birini açmanın yolunu sunmaz.
 */
public final class CatalogPage extends BasePage {

    @AndroidFindBy(uiAutomator = "new UiSelector().text(\"Products\")")
    private WebElement screen;

    @AndroidFindBy(id = AndroidIds.PREFIX + "titleTV")
    private List<WebElement> names;

    @AndroidFindBy(id = AndroidIds.PREFIX + "priceTV")
    private List<WebElement> prices;

    // uygulama bir ürünü resminden açar
    @AndroidFindBy(id = AndroidIds.PREFIX + "productIV")
    private List<WebElement> pictures;

    public CatalogPage(AndroidDriver driver) {
        super(driver);
    }

    public CatalogPage waitUntilShown() {
        visible(screen);
        return this;
    }

    public String firstProductName() {
        return textsOf(names, 1).get(0);
    }

    public String firstProductPrice() {
        return textsOf(prices, 1).get(0);
    }

    public ProductPage openFirstProduct() {
        tap(atLeast(pictures, 1).get(0));
        return new ProductPage(driver).waitUntilShown();
    }
}
