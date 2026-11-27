package com.servet.mobilebdd.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class CloudDeviceTest {

    @Test
    void parsesTheDefaultDeviceList() {
        assertThat(CloudDevice.parseList(RunConfig.DEFAULT_DEVICES)).containsExactly(
                new CloudDevice("Samsung Galaxy S23", "13.0"), new CloudDevice("Google Pixel 8", "14.0"));
    }

    @Test
    void whitespaceAroundEntriesIsIgnored() {
        assertThat(CloudDevice.parseList(" Google Pixel 8 : 14.0 , OnePlus 9:11.0 "))
                .extracting(CloudDevice::name).containsExactly("Google Pixel 8", "OnePlus 9");
    }

    @Test
    void blankListIsRejected() {
        assertThatThrownBy(() -> CloudDevice.parseList("  ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CloudDevice.parseList(null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void malformedEntriesAreRejected() {
        for (String bad : new String[] {"Pixel 8", ":14.0", "Pixel 8:", "Pixel 8:abc", "Pixel 8:14.0,,"}) {
            assertThatThrownBy(() -> CloudDevice.parseList(bad)).as(bad).isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void labelRoundTripsThroughParse() {
        CloudDevice device = new CloudDevice("Samsung Galaxy S23", "13.0");

        assertThat(CloudDevice.parse(device.label())).isEqualTo(device);
    }
}
