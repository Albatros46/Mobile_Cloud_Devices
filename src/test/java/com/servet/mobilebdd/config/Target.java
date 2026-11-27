package com.servet.mobilebdd.config;

import java.util.Locale;

/** Oturumların çalıştığı yer: adb cihazlarıyla yerel bir Appium sunucusu veya BrowserStack App Automate. */
public enum Target {
    LOCAL,
    BROWSERSTACK;

    public static Target parse(String value) {
        if (value == null || value.isBlank()) {
            return LOCAL;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "local" -> LOCAL;
            case "browserstack" -> BROWSERSTACK;
            default -> throw new IllegalArgumentException("-Dtarget must be local or browserstack, got: " + value);
        };
    }
}
