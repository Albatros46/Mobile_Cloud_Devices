package com.servet.mobilebdd.cloud;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

import com.servet.mobilebdd.config.RunConfig;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** APK'yı JVM başına bir kez BrowserStack'e yükler ve her senaryoya aynı bs:// url'sini verir. */
public final class AppUploader {

    static final URI UPLOAD_URL = URI.create("https://api-cloud.browserstack.com/app-automate/upload");
    private static final String DEFAULT_APP = "apps/mda-2.3.0-27.apk";
    private static final JsonMapper JSON = JsonMapper.builder().build();

    private static String uploaded;

    private AppUploader() {
    }

    /** İlk çağıran yüklerken diğerleri kilitte bekler; sonraki çağıranlar önbellekteki url'yi alır. */
    public static synchronized String appUrl(RunConfig config) {
        if (uploaded == null) {
            uploaded = resolve(config);
        }
        return uploaded;
    }

    private static String resolve(RunConfig config) {
        String override = config.appOverride();
        if (override != null) {
            if (!override.startsWith("bs://")) {
                throw new IllegalArgumentException("-Dbrowserstack.app must be a bs:// url");
            }
            return override;
        }
        Path app = Path.of(System.getProperty("app", DEFAULT_APP)).toAbsolutePath();
        if (!Files.exists(app)) {
            throw new IllegalStateException(app + " is missing: run scripts/download-apps.ps1 or scripts/download-apps.sh");
        }
        return upload(HttpClient.newHttpClient(), UPLOAD_URL, config, app, customId(app));
    }

    static String customId(Path app) {
        String id = System.getProperty("browserstack.custom.id");
        if (id != null && !id.isBlank()) {
            return id.trim();
        }
        String name = app.getFileName().toString();
        return name.endsWith(".apk") ? name.substring(0, name.length() - 4) : name;
    }

    static String upload(HttpClient client, URI url, RunConfig config, Path app, String customId) {
        try {
            String boundary = "----upload" + UUID.randomUUID();
            HttpRequest request = HttpRequest.newBuilder(url)
                    .timeout(Duration.ofMinutes(5))
                    .header("Authorization", basicAuth(config.userName(), config.accessKey()))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(multipart(boundary, app, customId)))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                // yalnızca durum: gövde veya istek başlıkları kimlik bilgilerini geri yansıtabilir
                throw new IllegalStateException("BrowserStack app upload failed: HTTP " + response.statusCode());
            }
            return parseAppUrl(response.body());
        } catch (IOException e) {
            throw new IllegalStateException("BrowserStack app upload failed: " + e.getClass().getSimpleName());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted during BrowserStack app upload");
        }
    }

    /** Yükleme yanıtından app_url okur, örn. {"app_url":"bs://abc","custom_id":"mda-2.3.0-27"}. */
    static String parseAppUrl(String body) {
        JsonNode root;
        try {
            root = JSON.readTree(body);
        } catch (RuntimeException e) {
            throw new IllegalStateException("BrowserStack upload response is not JSON");
        }
        String url = root.path("app_url").asString("");
        if (!url.startsWith("bs://")) {
            throw new IllegalStateException("BrowserStack upload response has no app_url");
        }
        return url;
    }

    static byte[] multipart(String boundary, Path app, String customId) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        String fileHeader = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\""
                + app.getFileName() + "\"\r\nContent-Type: application/octet-stream\r\n\r\n";
        out.write(fileHeader.getBytes(StandardCharsets.UTF_8));
        out.write(Files.readAllBytes(app));
        String idPart = "\r\n--" + boundary + "\r\nContent-Disposition: form-data; name=\"custom_id\"\r\n\r\n"
                + customId + "\r\n--" + boundary + "--\r\n";
        out.write(idPart.getBytes(StandardCharsets.UTF_8));
        return out.toByteArray();
    }

    private static String basicAuth(String user, String key) {
        return "Basic " + Base64.getEncoder().encodeToString((user + ":" + key).getBytes(StandardCharsets.UTF_8));
    }
}
