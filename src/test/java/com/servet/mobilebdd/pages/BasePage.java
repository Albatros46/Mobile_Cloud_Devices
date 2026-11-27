package com.servet.mobilebdd.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.appium.java_client.support.PageFactory;

public abstract class BasePage {

    protected final AndroidDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Integer.getInteger("wait.seconds", 30)));
        this.wait.ignoring(StaleElementReferenceException.class);
        PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ZERO), this);
    }

    protected WebElement visible(WebElement element) {
        return wait.until(d -> {
            dismissNotResponding();
            return element.isDisplayed() ? element : null;
        });
    }

    protected WebElement visible(By locator) {
        return wait.until(d -> {
            dismissNotResponding();
            return d.findElements(locator).stream().filter(WebElement::isDisplayed).findFirst().orElse(null);
        });
    }

    protected void tap(WebElement element) {
        visible(element).click();
    }

    /** getText beklemenin içinde çalışır, böylece yeniden çizim okumadan önce öğeyi stale hale getiremez. */
    protected String textOf(WebElement element) {
        return wait.until(d -> {
            dismissNotResponding();
            try {
                return element.isDisplayed() ? element.getText() : null;
            } catch (StaleElementReferenceException e) {
                return null; // bekleme bu istisnayı yok saymasa bile yeniden dene
            }
        });
    }

    /** Boyut ve metinler tek bir beklemede okunur, böylece yeniden çizim arada listeyi stale hale getiremez. */
    protected List<String> textsOf(List<WebElement> elements, int atLeast) {
        return wait.until(d -> {
            dismissNotResponding();
            try {
                List<String> texts = elements.stream().map(WebElement::getText).toList();
                // liste okunurken küçülebilir, bu yüzden sayı toplananlar üzerinden kontrol edilir
                return texts.size() >= atLeast ? texts : null;
            } catch (StaleElementReferenceException e) {
                return null; // bekleme bu istisnayı yok saymasa bile yeniden dene
            }
        });
    }

    /** Liste en az count kadar öğe tutana kadar bekler, sonra onu döndürür. */
    protected List<WebElement> atLeast(List<WebElement> elements, int count) {
        wait.until(d -> {
            dismissNotResponding();
            return elements.size() >= count;
        });
        return elements;
    }

    /** Arama, temizleme ve yazma tek bir beklemeyi paylaşır, böylece sendKeys öncesi yeniden çizim yeniden denenir. */
    protected void type(WebElement field, String text) {
        wait.until(d -> {
            dismissNotResponding();
            try {
                if (!field.isDisplayed()) {
                    return null;
                }
                field.clear();
                if (!text.isEmpty()) { // boş girdi "alanı boş bırak" anlamına gelir
                    field.sendKeys(text);
                }
                return true;
            } catch (StaleElementReferenceException e) {
                return null; // bekleme bu istisnayı yok saymasa bile yeniden dene
            }
        });
    }

    // Android, yük altındaki bir emülatörde herhangi bir uygulamanın üzerine "isn't responding" iletişim kutusu gösterir; Wait düğmesi bunu kapatır
    protected void dismissNotResponding() {
        List<WebElement> dialogs = driver.findElements(AppiumBy.id("android:id/aerr_wait"));
        if (!dialogs.isEmpty()) {
            dialogs.get(0).click();
        }
    }
}
