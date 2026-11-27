package com.servet.mobilebdd.pages;

import java.util.List;

import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;

public final class CartPage extends BasePage {

    @AndroidFindBy(id = AndroidIds.PREFIX + "itemsTV")
    private WebElement itemCount;

    @AndroidFindBy(id = AndroidIds.PREFIX + "titleTV")
    private List<WebElement> names;

    @AndroidFindBy(id = AndroidIds.PREFIX + "removeBt")
    private List<WebElement> removeButtons;

    @AndroidFindBy(uiAutomator = "new UiSelector().text(\"No Items\")")
    private WebElement noItems;

    public CartPage(AndroidDriver driver) {
        super(driver);
    }

    /** Sepet ekranı gösterilene kadar bekler, böylece sonraki okuma bu ekranı görür. */
    public CartPage waitUntilShown() {
        visible(itemCount);
        return this;
    }

    public String itemCountText() {
        return textOf(itemCount);
    }

    public List<String> productNames() {
        return textsOf(names, 1);
    }

    /** Sepette bir ürün eksilene kadar bekler, böylece sonraki okuma değişikliği görür. */
    public void removeFirst() {
        // boyut beklemenin içinde alınır; stale bir liste, textsOf ile aynı şekilde yeniden denenir
        int before = wait.until(d -> {
            dismissNotResponding();
            try {
                int size = names.size();
                return size >= 1 ? size : null;
            } catch (StaleElementReferenceException e) {
                return null;
            }
        });
        tap(atLeast(removeButtons, 1).get(0));
        // names doğrudan okunur: productNames() bir ürün bekler, boşaltılmış sepette ise hiç ürün olmaz
        wait.until(d -> {
            dismissNotResponding();
            try {
                return names.size() < before;
            } catch (StaleElementReferenceException e) {
                return null;
            }
        });
    }

    public boolean isEmpty() {
        try {
            visible(noItems);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
