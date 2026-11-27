package com.servet.mobilebdd.hooks;

import java.nio.charset.StandardCharsets;

import org.openqa.selenium.OutputType;

import com.servet.mobilebdd.cloud.SessionStatus;
import com.servet.mobilebdd.config.RunConfig;
import com.servet.mobilebdd.device.DevicePool;
import com.servet.mobilebdd.device.DeviceSlot;
import com.servet.mobilebdd.driver.DriverFactory;
import com.servet.mobilebdd.driver.World;

import io.appium.java_client.android.AndroidDriver;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class Hooks {

    private final World world;

    public Hooks(World world) {
        this.world = world;
    }

    @Before
    public void startSession(Scenario scenario) {
        DevicePool pool = DevicePool.shared();
        DeviceSlot slot = pool.borrow();
        try {
            world.start(slot, DriverFactory.create(slot, scenario.getName()));
        } catch (RuntimeException e) {
            // oturum yoksa @After'ın kapatacağı bir şey yoktur, ancak cihaz geri verilmelidir
            pool.release(slot);
            throw e;
        }
        scenario.log("device=" + slot.udid() + " systemPort=" + slot.systemPort());
    }

    @After
    public void endSession(Scenario scenario) {
        if (!world.hasDriver()) {
            return;
        }
        DeviceSlot slot = world.slot();
        try {
            if (scenario.isFailed()) {
                attachEvidence(scenario);
            }
        } finally {
            try {
                reportStatus(scenario);
                world.quit();
            } finally {
                DevicePool.shared().release(slot);
            }
        }
    }

    /** Yalnızca bulut: sonucu BrowserStack panosuna bildirir. Buradaki bir başarısızlık senaryo sonucunu asla değiştirmez. */
    private void reportStatus(Scenario scenario) {
        RunConfig config = RunConfig.current();
        if (!config.isCloud()) {
            return;
        }
        try {
            String reason = scenario.getName() + (scenario.isFailed() ? " failed" : " passed");
            world.driver().executeScript(
                    SessionStatus.script(!scenario.isFailed(), reason, config.userName(), config.accessKey()));
        } catch (RuntimeException e) {
            scenario.log("Could not set BrowserStack session status: " + e.getClass().getSimpleName());
        }
    }

    private void attachEvidence(Scenario scenario) {
        try {
            AndroidDriver driver = world.driver();
            scenario.attach(driver.getScreenshotAs(OutputType.BYTES), "image/png", "screenshot");
            // sayfa kaynağı hangi locator'ın düzeltileceğini gösterir
            scenario.attach(driver.getPageSource().getBytes(StandardCharsets.UTF_8), "text/xml", "page source");
        } catch (RuntimeException e) {
            // kanıt hatayı gizlememeli; ham mesaj kimlik bilgisi içerebilir
            scenario.log("Could not capture evidence: " + e.getClass().getSimpleName());
        }
    }
}
