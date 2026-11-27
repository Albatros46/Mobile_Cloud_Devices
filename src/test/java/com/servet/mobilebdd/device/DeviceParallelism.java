package com.servet.mobilebdd.device;

import java.io.IOException;

import com.servet.mobilebdd.cloud.AppUploader;
import com.servet.mobilebdd.cloud.Secrets;
import com.servet.mobilebdd.config.RunConfig;

import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;

/**
 * Cucumber'ın iş parçacığı sayısını cihaz sayısına bağlar: test keşfinden önce çalışır ve sabit
 * paralelliği kullanılabilir cihaz sayısına ayarlar (hiçbiri bulunamazsa 1). Komut satırından
 * geçirilen bir değer (-Dcucumber.execution.parallel.config.fixed.parallelism=...) olduğu gibi bırakılır.
 */
public final class DeviceParallelism implements LauncherSessionListener {

    static final String PARALLELISM = "cucumber.execution.parallel.config.fixed.parallelism";
    static final String MAX_POOL_SIZE = "cucumber.execution.parallel.config.fixed.max-pool-size";

    @Override
    public void launcherSessionOpened(LauncherSession session) {
        if (System.getProperty(PARALLELISM) != null) {
            return;
        }
        String threads = String.valueOf(threadsFor(deviceCount()));
        uploadAppOnce();
        System.setProperty(PARALLELISM, threads);
        System.setProperty(MAX_POOL_SIZE, threads);
    }

    /** Yalnızca bulut: herhangi bir senaryo başlamadan önce yükle; buradaki bir hata, uygulamaya ihtiyaç duyan ilk senaryo tarafından yeniden denenir. */
    private static void uploadAppOnce() {
        RunConfig config = null;
        try {
            config = RunConfig.current();
            if (config.isCloud()) {
                AppUploader.appUrl(config);
            }
        } catch (RuntimeException e) {
            // başlangıç günlüğü anahtarı sızdırmasın
            System.err.println("App upload skipped at startup: " + Secrets.strip(e.getMessage(), config));
        }
    }

    static int threadsFor(int deviceCount) {
        return Math.max(1, deviceCount);
    }

    private static int deviceCount() {
        try {
            RunConfig config = RunConfig.current();
            if (config.isCloud()) {
                return config.cloudThreads();
            }
            return DeviceDiscovery.udids().size();
        } catch (IOException | RuntimeException e) {
            // adb yok, cihaz yok veya hatalı bulut ayarları: tek iş parçacığı, hook'lar gerçek sorunu senaryo başına bildirir
            return 0;
        }
    }
}
