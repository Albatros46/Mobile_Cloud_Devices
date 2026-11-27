package com.servet.mobilebdd.device;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class DeviceParallelismTest {

    @Test
    void threadsFollowTheDeviceCountWithAFloorOfOne() {
        assertThat(DeviceParallelism.threadsFor(0)).isEqualTo(1);
        assertThat(DeviceParallelism.threadsFor(1)).isEqualTo(1);
        assertThat(DeviceParallelism.threadsFor(3)).isEqualTo(3);
    }

    @Test
    void sessionListenerSetsBothCucumberLimitsBeforeTests() {
        String parallelism = System.getProperty(DeviceParallelism.PARALLELISM);

        // dinleyici, launcher oturumu açıldığında çalıştı; bu yüzden değerler mevcut ve birbiriyle uyuşuyor
        assertThat(parallelism).isNotNull();
        assertThat(System.getProperty(DeviceParallelism.MAX_POOL_SIZE)).isEqualTo(parallelism);
        String devices = System.getProperty("devices");
        if (devices != null) {
            assertThat(Integer.parseInt(parallelism)).isEqualTo(devices.split(",").length);
        }
    }
}
