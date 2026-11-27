package com.servet.mobilebdd.cloud;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.servet.mobilebdd.config.RunConfig;
import com.sun.net.httpserver.HttpServer;

@Tag("unit")
class AppUploaderTest {

    private static final String USER = "fixture-user";
    private static final String KEY = "fixture-key-123";

    private static RunConfig config(Map<String, String> extra) {
        Map<String, String> props = new java.util.HashMap<>(extra);
        props.put("target", "browserstack");
        return RunConfig.load(props::get, Map.of(RunConfig.USER_ENV, USER, RunConfig.KEY_ENV, KEY)::get,
                ZonedDateTime.now(ZoneOffset.UTC));
    }

    private static String fixture() throws IOException {
        try (var in = AppUploaderTest.class.getResourceAsStream("/fixtures/upload-response.json")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Test
    void appUrlIsReadFromTheUploadResponse() throws IOException {
        assertThat(AppUploader.parseAppUrl(fixture())).isEqualTo("bs://a1b2c3d4e5f6a1b2c3d4e5f6a1b2c3d4e5f6a1b2");
    }

    @Test
    void responsesWithoutAnAppUrlAreRejected() {
        assertThatThrownBy(() -> AppUploader.parseAppUrl("{\"error\":\"bad\"}")).hasMessageContaining("no app_url");
        assertThatThrownBy(() -> AppUploader.parseAppUrl("<html>")).hasMessageContaining("not JSON");
    }

    @Test
    void customIdDefaultsToTheApkNameWithoutExtension() {
        assertThat(AppUploader.customId(Path.of("apps", "mda-2.3.0-27.apk"))).isEqualTo("mda-2.3.0-27");
    }

    @Test
    void multipartCarriesTheFileAndTheCustomId(@TempDir Path dir) throws IOException {
        Path apk = Files.write(dir.resolve("app.apk"), new byte[] {1, 2, 3});

        String body = new String(AppUploader.multipart("B", apk, "mda-2.3.0-27"), StandardCharsets.ISO_8859_1);

        assertThat(body).contains("name=\"file\"; filename=\"app.apk\"", "name=\"custom_id\"", "mda-2.3.0-27")
                .endsWith("--B--\r\n");
    }

    @Test
    void uploadPostsWithBasicAuthAndReturnsTheAppUrl(@TempDir Path dir) throws Exception {
        Path apk = Files.write(dir.resolve("app.apk"), new byte[] {1, 2, 3});
        AtomicReference<String> auth = new AtomicReference<>();
        AtomicInteger calls = new AtomicInteger();
        HttpServer server = serve(200, fixture(), auth, calls);
        try {
            String url = AppUploader.upload(HttpClient.newHttpClient(), uri(server), config(Map.of()), apk, "mda-2.3.0-27");

            assertThat(url).startsWith("bs://");
            assertThat(calls.get()).isEqualTo(1);
            assertThat(auth.get()).startsWith("Basic ");
        } finally {
            server.stop(0);
        }
    }

    @Test
    void failedUploadReportsOnlyTheStatus(@TempDir Path dir) throws Exception {
        Path apk = Files.write(dir.resolve("app.apk"), new byte[] {1});
        HttpServer server = serve(401, "{\"error\":\"" + KEY + " " + USER + "\"}", new AtomicReference<>(), new AtomicInteger());
        try {
            assertThatThrownBy(() -> AppUploader.upload(HttpClient.newHttpClient(), uri(server), config(Map.of()), apk, "id"))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("BrowserStack app upload failed: HTTP 401");
        } finally {
            server.stop(0);
        }
    }

    @Test
    void appOverrideSkipsTheUploadAndIsCachedForTheJvm() {
        // override yok sayılsaydı gerçek uç noktaya istek giderdi
        assertThat(AppUploader.appUrl(config(Map.of("browserstack.app", "bs://cached")))).isEqualTo("bs://cached");
        assertThat(AppUploader.appUrl(config(Map.of()))).isEqualTo("bs://cached");
    }

    private static URI uri(HttpServer server) {
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/upload");
    }

    private static HttpServer serve(int status, String body, AtomicReference<String> auth, AtomicInteger calls)
            throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/upload", exchange -> {
            calls.incrementAndGet();
            auth.set(exchange.getRequestHeaders().getFirst("Authorization"));
            exchange.getRequestBody().readAllBytes();
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        return server;
    }
}
