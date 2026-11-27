package com.servet.mobilebdd.device;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class AdbDevicesTest {

    @Test
    void headerAndBlankLinesAreDropped() {
        String output = "List of devices attached\nemulator-5554\tdevice\n\n";

        assertThat(AdbDevices.parse(output)).containsExactly("emulator-5554");
    }

    @Test
    void offlineAndUnauthorizedDevicesAreDropped() {
        String output = """
                List of devices attached
                emulator-5556\toffline
                R58M1234ABC\tunauthorized
                emulator-5554\tdevice
                """;

        assertThat(AdbDevices.parse(output)).containsExactly("emulator-5554");
    }

    @Test
    void emulatorAndUsbSerialsAreBothKept() {
        String output = "List of devices attached\r\nemulator-5554\tdevice\r\nR58M1234ABC\tdevice\r\n";

        assertThat(AdbDevices.parse(output)).containsExactly("emulator-5554", "R58M1234ABC");
    }

    @Test
    void daemonStartupLinesAreIgnored() {
        String output = "* daemon not running; starting now at tcp:5037\n* daemon started successfully\n"
                + "List of devices attached\nemulator-5554\tdevice\n";

        assertThat(AdbDevices.parse(output)).containsExactly("emulator-5554");
    }

    @Test
    void longFormatKeepsOnlyTheSerial() {
        String output = "List of devices attached\nR58M1234ABC device usb:1-1 product:x model:Pixel_6 transport_id:1\n";

        assertThat(AdbDevices.parse(output)).containsExactly("R58M1234ABC");
    }

    @Test
    void emptyOrNullOutputGivesNoDevices() {
        assertThat(AdbDevices.parse("")).isEmpty();
        assertThat(AdbDevices.parse(null)).isEmpty();
    }

    @Test
    @Tag("unit")
    void systemPropertyOverridesAdbExecutable() {
        String previous = System.getProperty("adb");
        System.setProperty("adb", "/opt/android/platform-tools/adb");
        try {
            assertThat(AdbDevices.adbExecutable()).isEqualTo("/opt/android/platform-tools/adb");
        } finally {
            if (previous == null) {
                System.clearProperty("adb");
            } else {
                System.setProperty("adb", previous);
            }
        }
    }
}
