package com.servet.mobilebdd.cloud;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Map;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.servet.mobilebdd.config.CloudDevice;
import com.servet.mobilebdd.config.RunConfig;

@Tag("unit")
class CloudCapabilitiesTest {

    private static final String USER = "fixture-user";
    private static final String KEY = "fixture-key-123";

    private static Map<String, Object> caps() {
        RunConfig config = RunConfig.load(Map.of("target", "browserstack", "browserstack.build", "b1")::get,
                Map.of(RunConfig.USER_ENV, USER, RunConfig.KEY_ENV, KEY)::get, ZonedDateTime.now(ZoneOffset.UTC));
        return CloudCapabilities.build(config, new CloudDevice("Google Pixel 8", "14.0"), "bs://abc", "Login works");
    }

    @Test
    void capabilitiesCarryTheDeviceAppAndSessionName() {
        Map<String, Object> caps = caps();

        assertThat(caps).containsEntry("platformName", "Android")
                .containsEntry("appium:automationName", "UiAutomator2")
                .containsEntry("appium:app", "bs://abc");
        @SuppressWarnings("unchecked")
        Map<String, Object> options = (Map<String, Object>) caps.get("bstack:options");
        assertThat(options).containsEntry("sessionName", "Login works")
                .containsEntry("deviceName", "Google Pixel 8").containsEntry("osVersion", "14.0")
                .containsEntry("buildName", "b1").containsEntry("projectName", "Mobile Cloud Devices")
                .containsEntry("idleTimeout", 120).containsEntry("networkLogs", false).containsEntry("debug", true);
    }

    @Test
    void maskedCopyHidesCredentialsAndLeavesTheOriginalUsable() {
        Map<String, Object> caps = caps();

        String printed = CloudCapabilities.masked(caps).toString();

        assertThat(printed).doesNotContain(USER).doesNotContain(KEY).contains("userName=***", "accessKey=***");
        assertThat(caps.toString()).contains(KEY);
    }
}
