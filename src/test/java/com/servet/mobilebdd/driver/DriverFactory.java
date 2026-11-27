package com.servet.mobilebdd.driver;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.MutableCapabilities;

import com.servet.mobilebdd.cloud.AppUploader;
import com.servet.mobilebdd.cloud.CloudCapabilities;
import com.servet.mobilebdd.cloud.Secrets;
import com.servet.mobilebdd.config.CloudDevice;
import com.servet.mobilebdd.config.RunConfig;
import com.servet.mobilebdd.device.DeviceSlot;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

public final class DriverFactory {

    public static final String APP_PACKAGE = "com.saucelabs.mydemoapp.android";
    private static final Duration NEW_COMMAND_TIMEOUT = Duration.ofSeconds(120);
    private static final String DOWNLOAD_HINT = "run scripts/download-apps.ps1 (Windows) or scripts/download-apps.sh";

    private DriverFactory() {
    }

    private static final String HUB_URL = "https://hub.browserstack.com/wd/hub";

    public static AndroidDriver create(DeviceSlot slot, String scenarioName) {
        RunConfig config = RunConfig.current();
        if (config.isCloud()) {
            return createCloud(config, slot, scenarioName);
        }
        return new AndroidDriver(serverUrl(), options(slot));
    }

    private static AndroidDriver createCloud(RunConfig config, DeviceSlot slot, String scenarioName) {
        String appUrl = AppUploader.appUrl(config);
        CloudDevice device = CloudDevice.parse(slot.udid());
        var caps = CloudCapabilities.build(config, device, appUrl, scenarioName);
        try {
            return new AndroidDriver(URI.create(HUB_URL).toURL(), new MutableCapabilities(caps));
        } catch (MalformedURLException e) {
            throw new IllegalStateException("Bad BrowserStack hub url", e);
        } catch (RuntimeException e) {
            throw sessionFailure(device.label(), e, config);
        }
    }

    static IllegalStateException sessionFailure(String deviceLabel, Exception error, RunConfig config) {
        // neden zinciri sunucu metnini surefire'a taşır; yalnızca sınıf adı ve temiz ilk satır
        String detail = Secrets.strip(error.getMessage(), config);
        String message = "BrowserStack session failed on " + deviceLabel + ": "
                + error.getClass().getSimpleName();
        if (!detail.isBlank()) {
            message = message + ": " + detail;
        }
        return new IllegalStateException(message);
    }

    static UiAutomator2Options options(DeviceSlot slot) {
        Path app = Path.of(System.getProperty("app", "apps/mda-2.3.0-27.apk")).toAbsolutePath();
        if (!Files.exists(app)) {
            throw new IllegalStateException(app + " is missing: " + DOWNLOAD_HINT);
        }
        return new UiAutomator2Options()
                .setUdid(slot.udid())
                // her paralel oturumun ana makinede kendi UiAutomator2 sunucu portuna ihtiyacı vardır
                .setSystemPort(slot.systemPort())
                .setApp(app.toString())
                .setAppPackage(APP_PACKAGE)
                .setAppActivity(".view.activities.SplashActivity")
                .setAppWaitActivity("*.MainActivity")
                .setNoReset(false)
                .setAutoGrantPermissions(true)
                .setNewCommandTimeout(NEW_COMMAND_TIMEOUT)
                .setUiautomator2ServerInstallTimeout(Duration.ofMinutes(3))
                .setAdbExecTimeout(Duration.ofMinutes(1));
    }

    private static URL serverUrl() {
        String url = System.getProperty("appium.url", "http://127.0.0.1:4723");
        try {
            return URI.create(url).toURL();
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalArgumentException("appium.url is not a URL: " + url, e);
        }
    }
}
