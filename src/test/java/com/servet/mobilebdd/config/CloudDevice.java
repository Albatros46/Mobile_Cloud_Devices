package com.servet.mobilebdd.config;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Bir BrowserStack cihazı ve çalıştırması gereken Android sürümü. */
public record CloudDevice(String name, String osVersion) {

    private static final Pattern VERSION = Pattern.compile("\\d+(\\.\\d+)*");

    public CloudDevice {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Device name must not be blank");
        }
        if (osVersion == null || !VERSION.matcher(osVersion).matches()) {
            throw new IllegalArgumentException("Bad OS version for " + name + ": " + osVersion);
        }
    }

    /** "Samsung Galaxy S23:13.0,Google Pixel 8:14.0" - sürüm her girdinin son iki noktasından sonra gelir. */
    public static List<CloudDevice> parseList(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("-Dbrowserstack.devices is empty; use name:osVersion,name:osVersion");
        }
        List<CloudDevice> devices = new ArrayList<>();
        for (String token : value.split(",", -1)) {
            devices.add(parse(token));
        }
        return List.copyOf(devices);
    }

    public static CloudDevice parse(String token) {
        String entry = token.trim();
        int colon = entry.lastIndexOf(':');
        if (colon <= 0 || colon == entry.length() - 1) {
            throw new IllegalArgumentException("Bad device entry '" + entry + "'; expected name:osVersion");
        }
        return new CloudDevice(entry.substring(0, colon).trim(), entry.substring(colon + 1).trim());
    }

    /** Ayrıştırıcının kabul ettiği aynı metin; böylece bir havuz yuvası cihazı düz bir string olarak taşıyabilir. */
    public String label() {
        return name + ":" + osVersion;
    }
}
