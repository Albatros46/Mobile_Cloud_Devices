package com.servet.mobilebdd.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.function.Function;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class RunConfigTest {

    private static final ZonedDateTime NOW = ZonedDateTime.of(2026, 5, 4, 9, 8, 7, 0, ZoneOffset.UTC);
    private static final String USER = "fixture-user";
    private static final String KEY = "fixture-key-123";
    private static final Map<String, String> CREDS = Map.of(RunConfig.USER_ENV, USER, RunConfig.KEY_ENV, KEY);

    private static Function<String, String> map(Map<String, String> values) {
        return values::get;
    }

    @Test
    void localIsTheDefaultAndNeedsNoCredentials() {
        RunConfig config = RunConfig.load(map(Map.of()), map(Map.of()), NOW);

        assertThat(config.target()).isEqualTo(Target.LOCAL);
        assertThat(config.isCloud()).isFalse();
    }

    @Test
    void unknownTargetIsRejected() {
        assertThatThrownBy(() -> RunConfig.load(map(Map.of("target", "saucelabs")), map(Map.of()), NOW))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("local or browserstack");
    }

    @Test
    void missingUserNameFailsNamingOnlyThatVariable() {
        assertThatThrownBy(() -> RunConfig.load(map(Map.of("target", "browserstack")),
                map(Map.of(RunConfig.KEY_ENV, KEY)), NOW))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("BROWSERSTACK_USERNAME")
                .hasMessageNotContaining("BROWSERSTACK_ACCESS_KEY")
                .hasMessageNotContaining(KEY);
    }

    @Test
    void blankAccessKeyFailsNamingTheKeyVariable() {
        assertThatThrownBy(() -> RunConfig.load(map(Map.of("target", "browserstack")),
                map(Map.of(RunConfig.USER_ENV, USER, RunConfig.KEY_ENV, "  ")), NOW))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("BROWSERSTACK_ACCESS_KEY")
                .hasMessageNotContaining(USER);
    }

    @Test
    void cloudDefaultsUseTwoDevicesAndATimestampBuildName() {
        RunConfig config = RunConfig.load(map(Map.of("target", "browserstack")), map(CREDS), NOW);

        assertThat(config.devices()).hasSize(2);
        assertThat(config.parallel()).isEqualTo(2);
        assertThat(config.buildName()).isEqualTo("20260504-090807Z");
        assertThat(config.appOverride()).isNull();
    }

    @Test
    void explicitBuildNameAndAppOverrideAreKept() {
        RunConfig config = RunConfig.load(map(Map.of("target", "browserstack", "browserstack.build", "run-42",
                "browserstack.app", "bs://abc")), map(CREDS), NOW);

        assertThat(config.buildName()).isEqualTo("run-42");
        assertThat(config.appOverride()).isEqualTo("bs://abc");
    }

    @Test
    void toStringMasksTheCredentials() {
        RunConfig config = RunConfig.load(map(Map.of("target", "browserstack")), map(CREDS), NOW);

        assertThat(config.toString()).doesNotContain(USER).doesNotContain(KEY).contains("***");
    }

    @Test
    void parallelismIsCappedAndNeverAboveTheDeviceCount() {
        assertThat(RunConfig.threads(5, 2)).isEqualTo(2);
        assertThat(RunConfig.threads(1, 4)).isEqualTo(1);
        assertThat(RunConfig.threads(0, 2)).isEqualTo(1);

        RunConfig config = RunConfig.load(map(Map.of("target", "browserstack", "browserstack.parallel", "9")),
                map(CREDS), NOW);
        assertThat(config.cloudThreads()).isEqualTo(2);
    }

    @Test
    void badParallelValuesAreRejected() {
        for (String bad : new String[] {"0", "-1", "two"}) {
            assertThatThrownBy(() -> RunConfig.load(map(Map.of("target", "browserstack", "browserstack.parallel", bad)),
                    map(CREDS), NOW)).isInstanceOf(IllegalArgumentException.class);
        }
    }
}
