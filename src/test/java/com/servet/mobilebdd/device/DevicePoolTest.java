package com.servet.mobilebdd.device;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class DevicePoolTest {

    private static final Duration LONG_ENOUGH = Duration.ofSeconds(30);

    @Test
    void slotsGetDistinctSystemPortsStartingAt8200() {
        List<DeviceSlot> slots = DevicePool.slotsFor(List.of("a", "b", "c"));

        assertThat(slots).extracting(DeviceSlot::systemPort).containsExactly(8200, 8201, 8202);
        assertThat(slots).extracting(DeviceSlot::systemPort).doesNotHaveDuplicates();
    }

    @Test
    void duplicateUdidsAreRejected() {
        assertThatThrownBy(() -> new DevicePool(List.of(new DeviceSlot("a", 8200), new DeviceSlot("a", 8201)), LONG_ENOUGH))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate udid");
    }

    @Test
    void duplicatePortsAreRejected() {
        assertThatThrownBy(() -> new DevicePool(List.of(new DeviceSlot("a", 8200), new DeviceSlot("b", 8200)), LONG_ENOUGH))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate systemPort");
    }

    @Test
    void borrowTimeoutNamesTheBusyDevices() {
        DevicePool pool = new DevicePool(DevicePool.slotsFor(List.of("emulator-5554")), Duration.ofMillis(100));
        DeviceSlot held = pool.borrow();

        assertThatThrownBy(pool::borrow)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No free device")
                .hasMessageContaining("emulator-5554")
                .hasMessageContaining("-Ddevice.borrow.timeout.seconds");

        pool.release(held);
        assertThat(pool.available()).isEqualTo(1);
    }

    @Test
    void onlyTheHolderCanRelease() throws Exception {
        DevicePool pool = new DevicePool(DevicePool.slotsFor(List.of("a")), LONG_ENOUGH);
        DeviceSlot slot = pool.borrow();

        ExecutorService other = Executors.newSingleThreadExecutor();
        try {
            Future<?> attempt = other.submit(() -> pool.release(slot));
            assertThatThrownBy(attempt::get).hasCauseInstanceOf(IllegalStateException.class);
        } finally {
            other.shutdownNow();
        }
        assertThat(pool.available()).isZero();

        pool.release(slot);
        assertThat(pool.available()).isEqualTo(1);
        assertThatThrownBy(() -> pool.release(slot)).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void moreThreadsThanSlotsNeverShareADevice() throws Exception {
        int threads = 8;
        DevicePool pool = new DevicePool(DevicePool.slotsFor(List.of("a", "b", "c")), LONG_ENOUGH);
        Map<String, AtomicInteger> holders = new ConcurrentHashMap<>();
        Map<String, AtomicInteger> maxHolders = new ConcurrentHashMap<>();
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<Future<?>> results = new ArrayList<>();
        try {
            for (int i = 0; i < threads; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    for (int round = 0; round < 5; round++) {
                        DeviceSlot slot = pool.borrow();
                        try {
                            int now = holders.computeIfAbsent(slot.udid(), k -> new AtomicInteger()).incrementAndGet();
                            maxHolders.computeIfAbsent(slot.udid(), k -> new AtomicInteger()).accumulateAndGet(now, Math::max);
                            Thread.sleep(5);
                        } finally {
                            holders.get(slot.udid()).decrementAndGet();
                            pool.release(slot);
                        }
                    }
                    return null;
                }));
            }
            start.countDown();
            for (Future<?> result : results) {
                result.get(30, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }

        assertThat(maxHolders).isNotEmpty();
        assertThat(maxHolders.values()).allMatch(max -> max.get() == 1);
        assertThat(pool.available()).isEqualTo(pool.size()).isEqualTo(3);
    }
}
