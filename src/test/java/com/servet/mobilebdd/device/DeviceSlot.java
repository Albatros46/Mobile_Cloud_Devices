package com.servet.mobilebdd.device;

/** Bir cihaz ve ona ayrılmış UiAutomator2 systemPort; böylece paralel oturumlar hiçbir zaman bir portu paylaşmaz. */
public record DeviceSlot(String udid, int systemPort) {

    public DeviceSlot {
        if (udid == null || udid.isBlank()) {
            throw new IllegalArgumentException("udid must not be blank");
        }
    }
}
