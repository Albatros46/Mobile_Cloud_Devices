package com.servet.mobilebdd.config;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;

/**
 * Bir çalıştırmanın ayarları, JVM başına bir kez okunur. BrowserStack kimlik bilgileri yalnızca ortamdan gelir
 * ve toString içinde maskelenir.
 */
public record RunConfig(Target target, String userName, String accessKey, List<CloudDevice> devices,
        int parallel, String buildName, String appOverride) {

    public static final String USER_ENV = "BROWSERSTACK_USERNAME";
    public static final String KEY_ENV = "BROWSERSTACK_ACCESS_KEY";
    public static final String DEFAULT_DEVICES = "Samsung Galaxy S23:13.0,Google Pixel 8:14.0";
    public static final int DEFAULT_PARALLEL = 2;
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss'Z'");

    private static RunConfig current;

    public static synchronized RunConfig current() {
        if (current == null) {
            current = load(System::getProperty, System::getenv, ZonedDateTime.now(ZoneOffset.UTC));
        }
        return current;
    }

    public static RunConfig load(Function<String, String> props, Function<String, String> env, ZonedDateTime now) {
        Target target = Target.parse(props.apply("target"));
        if (target == Target.LOCAL) {
            return new RunConfig(target, null, null, List.of(), 1, null, null);
        }
        // kimlik bilgilerini her şeyden önce kontrol et; böylece onlar olmadan yükleme veya oturum başlamaz
        String user = require(env, USER_ENV);
        String key = require(env, KEY_ENV);
        List<CloudDevice> devices = CloudDevice.parseList(orDefault(props.apply("browserstack.devices"), DEFAULT_DEVICES));
        int parallel = parseParallel(props.apply("browserstack.parallel"));
        String build = orDefault(props.apply("browserstack.build"), STAMP.format(now.withZoneSameInstant(ZoneOffset.UTC)));
        String app = blankToNull(props.apply("browserstack.app"));
        return new RunConfig(target, user, key, devices, parallel, build, app);
    }

    /** Bulut çalıştırması için thread'ler: cihaz listesinden veya yapılandırılmış üst sınırdan fazla olmaz. */
    public int cloudThreads() {
        return threads(devices.size(), parallel);
    }

    public static int threads(int deviceCount, int cap) {
        return Math.max(1, Math.min(deviceCount, cap));
    }

    public boolean isCloud() {
        return target == Target.BROWSERSTACK;
    }

    @Override
    public String toString() {
        return "RunConfig[target=" + target + ", userName=" + mask(userName) + ", accessKey=" + mask(accessKey)
                + ", devices=" + devices + ", parallel=" + parallel + ", buildName=" + buildName
                + ", appOverride=" + appOverride + "]";
    }

    private static String mask(String secret) {
        return secret == null ? null : "***";
    }

    private static String require(Function<String, String> env, String name) {
        String value = env.apply(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Environment variable " + name + " is not set (needed for -Dtarget=browserstack)");
        }
        return value;
    }

    private static int parseParallel(String value) {
        if (value == null || value.isBlank()) {
            return DEFAULT_PARALLEL;
        }
        int parsed;
        try {
            parsed = Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("-Dbrowserstack.parallel is not a number: " + value, e);
        }
        if (parsed < 1) {
            throw new IllegalArgumentException("-Dbrowserstack.parallel must be at least 1, got: " + value);
        }
        return parsed;
    }

    private static String orDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
