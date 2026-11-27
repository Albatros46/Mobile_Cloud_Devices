package com.servet.mobilebdd.driver;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.SessionNotCreatedException;

import com.servet.mobilebdd.config.RunConfig;

@Tag("unit")
class DriverFactoryTest {

    private static final ZonedDateTime NOW = ZonedDateTime.of(2026, 5, 4, 9, 8, 7, 0, ZoneOffset.UTC);
    private static final String USER = "fixture-user";
    private static final String KEY = "fixture-key-123";
    private static final Map<String, String> CREDS = Map.of(RunConfig.USER_ENV, USER, RunConfig.KEY_ENV, KEY);
    private static final String DEVICE = "Google Pixel 8";

    private static Function<String, String> map(Map<String, String> values) {
        return values::get;
    }

    private static RunConfig cloudConfig() {
        return RunConfig.load(map(Map.of("target", "browserstack")), map(CREDS), NOW);
    }

    @Test
    void sessionFailureRedactsSecretsAndKeepsOneLine() {
        // çok satırlı sunucu metni; sırlar ve yetenek dökümü sızmamalı
        String raw = "Could not start a new session. Response code 401. Message: bad key " + KEY
                + " for " + USER + "\n"
                + "Build info: ...\n"
                + "Capabilities {bstack:options={accessKey=" + KEY + ", userName=" + USER + "}}";
        Exception error = new SessionNotCreatedException(raw);

        IllegalStateException failure = DriverFactory.sessionFailure(DEVICE, error, cloudConfig());

        assertThat(failure.getMessage())
                .doesNotContain(USER)
                .doesNotContain(KEY)
                .contains("***")
                .contains(DEVICE)
                .contains("SessionNotCreatedException")
                .doesNotContain("\n")
                .doesNotContain("\r")
                .doesNotContain("Capabilities");
        assertThat(failure.getCause()).isNull();
    }

    @Test
    void nullMessageEndsWithClassName() {
        Exception error = new IllegalStateException((String) null);

        IllegalStateException failure = DriverFactory.sessionFailure(DEVICE, error, cloudConfig());

        assertThat(failure.getMessage())
                .endsWith(error.getClass().getSimpleName())
                .doesNotContain(": null");
        assertThat(failure.getCause()).isNull();
    }

    @Test
    void messageNeverContainsCapabilities() {
        String raw = "session refused\nCapabilities {bstack:options={accessKey=" + KEY + ", userName=" + USER + "}}";
        Exception error = new SessionNotCreatedException(raw);

        IllegalStateException failure = DriverFactory.sessionFailure(DEVICE, error, cloudConfig());

        assertThat(failure.getMessage()).doesNotContain("Capabilities").doesNotContain("\n");
    }
}
