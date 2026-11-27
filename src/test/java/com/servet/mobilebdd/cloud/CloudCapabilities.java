package com.servet.mobilebdd.cloud;

import java.util.LinkedHashMap;
import java.util.Map;

import com.servet.mobilebdd.config.CloudDevice;
import com.servet.mobilebdd.config.RunConfig;

/** Bir BrowserStack oturumu için W3C capabilities oluşturur; loglanan her şey için masked() kullanın. */
public final class CloudCapabilities {

    static final String OPTIONS = "bstack:options";
    private static final String MASK = "***";
    private static final String PROJECT_NAME = "Mobile Cloud Devices";
    private static final int IDLE_TIMEOUT_SECONDS = 120;

    private CloudCapabilities() {
    }

    public static Map<String, Object> build(RunConfig config, CloudDevice device, String appUrl, String sessionName) {
        Map<String, Object> options = new LinkedHashMap<>();
        options.put("userName", config.userName());
        options.put("accessKey", config.accessKey());
        options.put("projectName", PROJECT_NAME);
        options.put("buildName", config.buildName());
        options.put("sessionName", sessionName);
        options.put("deviceName", device.name());
        options.put("osVersion", device.osVersion());
        options.put("debug", true);
        options.put("networkLogs", false);
        options.put("idleTimeout", IDLE_TIMEOUT_SECONDS);

        Map<String, Object> caps = new LinkedHashMap<>();
        caps.put("platformName", "Android");
        caps.put("appium:automationName", "UiAutomator2");
        caps.put("appium:app", appUrl);
        caps.put(OPTIONS, options);
        return caps;
    }

    /** Yazdırılması güvenli bir kopya: userName ve accessKey *** ile değiştirilir. */
    public static Map<String, Object> masked(Map<String, Object> caps) {
        Map<String, Object> copy = new LinkedHashMap<>(caps);
        Object options = copy.get(OPTIONS);
        if (options instanceof Map<?, ?> source) {
            Map<Object, Object> safe = new LinkedHashMap<>(source);
            safe.computeIfPresent("userName", (k, v) -> MASK);
            safe.computeIfPresent("accessKey", (k, v) -> MASK);
            copy.put(OPTIONS, safe);
        }
        return copy;
    }
}
