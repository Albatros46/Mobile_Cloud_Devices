package com.servet.mobilebdd.device;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** adb'nin gördüğü cihazları listeler; yalnızca "device" durumu kullanılabilir. */
public final class AdbDevices {

    private static final long TIMEOUT_SECONDS = 20;

    private AdbDevices() {
    }

    /** "adb devices" çıktısındaki udid'ler; offline, unauthorized ve diğer durumlar elenir. */
    public static List<String> parse(String output) {
        List<String> udids = new ArrayList<>();
        if (output == null) {
            return udids;
        }
        for (String line : output.split("\\R")) {
            String[] parts = line.trim().split("\\s+");
            if (parts.length >= 2 && parts[1].equals("device")) {
                udids.add(parts[0]);
            }
        }
        return udids;
    }

    public static List<String> list() throws IOException {
        String adb = adbExecutable();
        Process process;
        try {
            process = new ProcessBuilder(adb, "devices").redirectErrorStream(true).start();
        } catch (IOException e) {
            throw new IOException(e.getMessage() + " (tried " + adb + ")", e);
        }
        try {
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                throw new IOException("adb devices did not finish within " + TIMEOUT_SECONDS + "s");
            }
            return parse(output);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while waiting for adb", e);
        } finally {
            process.destroyForcibly();
        }
    }

    /** -Dadb, yoksa varsa ANDROID_HOME / ANDROID_SDK_ROOT platform-tools, aksi halde "adb". */
    static String adbExecutable() {
        String override = System.getProperty("adb");
        if (override != null && !override.isBlank()) {
            return override;
        }
        String name = System.getProperty("os.name").startsWith("Windows") ? "adb.exe" : "adb";
        String home = System.getenv("ANDROID_HOME");
        if (home != null && !home.isBlank()) {
            Path path = Path.of(home, "platform-tools", name);
            if (Files.exists(path)) {
                return path.toString();
            }
        }
        String root = System.getenv("ANDROID_SDK_ROOT");
        if (root != null && !root.isBlank()) {
            Path path = Path.of(root, "platform-tools", name);
            if (Files.exists(path)) {
                return path.toString();
            }
        }
        return "adb";
    }
}
