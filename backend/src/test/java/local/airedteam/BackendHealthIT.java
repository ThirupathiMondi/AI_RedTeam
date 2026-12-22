package local.airedteam;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Exercise the packaged process, without loading the Quarkus test platform. */
class BackendHealthIT {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Path APP = Path.of("runtime/target/quarkus-app").toAbsolutePath();
    private static final String MARKER = "synthetic-config-marker";
    private static final Pattern LISTENER = Pattern.compile("Listening on:\\s+http://127\\.0\\.0\\.1:(\\d+)\\s*$");
    private static final Set<String> CHILD_ENV = Set.of("SYSTEMROOT", "TEMP", "TMP", "TMPDIR");

    @TempDir
    Path workingDirectory;

    @Test
    void keepsTheRuntimeAndTestClasspathsSeparate() throws IOException {
        assertEquals("5.14.4", Test.class.getPackage().getImplementationVersion());
        assertNull(getClass().getResource("/io/quarkus/runtime/Quarkus.class"));
        var dependencies = Files.readAllLines(APP.resolve("quarkus-app-dependencies.txt"));
        assertTrue(dependencies.stream().anyMatch(line -> line.startsWith("io.quarkus:quarkus-core:")));
        assertFalse(dependencies.stream().anyMatch(line -> line.contains("junit")));
    }

    @Test
    void packagedBackendReportsHealthOnLoopback() throws Exception {
        long start = System.nanoTime();
        Process server = launch();
        var port = new CompletableFuture<Integer>();
        var logs = readLogs(server, port);
        try (var client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY)
                .connectTimeout(Duration.ofSeconds(3)).build()) {
            int boundPort = port.get(30, TimeUnit.SECONDS);
            for (String path : List.of("/q/health", "/q/health/live", "/q/health/ready")) {
                URI uri = URI.create("http://127.0.0.1:" + boundPort + path);
                var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET().build();
                var response = client.send(request, HttpResponse.BodyHandlers.ofString());
                assertEquals(200, response.statusCode(), path);
                assertEquals("application/json", response.headers().firstValue("Content-Type")
                        .orElse("").split(";", 2)[0].strip().toLowerCase(Locale.ROOT));
                var payload = parse(response.body());
                assertEquals("UP", payload.path("status").asText(), path);
                assertTrue(payload.path("checks").isArray());
                for (var check : payload.path("checks")) {
                    assertTrue(check.path("name").isTextual());
                    assertEquals("UP", check.path("status").asText());
                    assertTrue(!check.has("data") || check.path("data").isObject());
                }
                assertTrue(server.isAlive());
            }
            System.out.println("BOOT_MS=" + Duration.ofNanos(System.nanoTime() - start).toMillis());
            verifyServedUi(client, boundPort);
        } finally {
            stop(server);
        }
        logs.get(5, TimeUnit.SECONDS);
    }

    private static void verifyServedUi(HttpClient client, int port) throws Exception {
        Path dist = Path.of("../frontend/dist");
        var html = Files.readString(dist.resolve("index.html"));
        var refs = Pattern.compile("(?:src|href)=\"(/assets/[a-zA-Z0-9_.-]+)\"").matcher(html);
        var paths = new HashSet<String>();
        while (refs.find()) paths.add(refs.group(1));
        assertTrue(paths.stream().anyMatch(p -> p.endsWith(".js")), "Missing application script");
        assertTrue(paths.stream().anyMatch(p -> p.endsWith(".css")), "Missing stylesheet");
        paths.add("/");
        for (var path : paths) {
            var file = dist.resolve(path.equals("/") ? "index.html" : path.substring(1));
            assertTrue(Files.size(file) > 0);
            var uri = URI.create("http://127.0.0.1:" + port + path);
            var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET().build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
            assertEquals(200, response.statusCode(), path);
            assertArrayEquals(Files.readAllBytes(file), response.body(), path);
        }
    }

    @Test
    void rejectsAnOverriddenBindAddressBeforeListening() throws Exception {
        // Even the rejection case stays on the loopback network.
        Process server = launch("-Dquarkus.http.host=127.0.0.2");
        var port = new CompletableFuture<Integer>();
        var logs = readLogs(server, port);
        try {
            assertTrue(server.waitFor(30, TimeUnit.SECONDS), "Unexpected listener or startup timeout");
            assertNotEquals(0, server.exitValue());
            assertTrue(logs.get(5, TimeUnit.SECONDS), "Missing bind rejection record");
            assertTrue(port.isCompletedExceptionally(), "Unexpected listener");
        } finally {
            stop(server);
        }
    }

    private Process launch(String... overrides) throws IOException {
        var builder = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-Dquarkus.http.port=0", "-Dbaseline.private-value=" + MARKER);
        builder.command().addAll(List.of(overrides));
        builder.command().addAll(List.of("-jar", APP.resolve("quarkus-run.jar").toString()));
        // Do not inherit developer credentials, proxy settings or Quarkus overrides.
        builder.environment().keySet().removeIf(key -> !CHILD_ENV.contains(key.toUpperCase(Locale.ROOT)));
        return builder.directory(workingDirectory.toFile()).redirectErrorStream(true).start();
    }

    // Drain both startup paths while the process runs. Retain no raw log text.
    private static CompletableFuture<Boolean> readLogs(Process server, CompletableFuture<Integer> port) {
        return CompletableFuture.supplyAsync(() -> checkLogs(server, port))
                .whenComplete((rejected, error) -> port.completeExceptionally(
                        error != null ? error : new AssertionError("No verified loopback startup record")));
    }

    private static boolean checkLogs(Process server, CompletableFuture<Integer> port) {
        boolean rejected = false;
        try (var reader = server.inputReader()) {
            for (String line; (line = reader.readLine()) != null;) {
                assertFalse(line.contains(MARKER));
                JsonNode event = parse(line);
                for (String field : List.of("timestamp", "level", "message")) {
                    assertFalse(event.path(field).asText().isBlank(), "Missing log field " + field);
                }
                for (String field : List.of("hostName", "processName", "processId", "mdc", "ndc", "stackTrace", "exception")) {
                    assertFalse(event.has(field), "Unexpected log field " + field);
                }
                String message = event.path("message").asText();
                rejected |= message.equals("Rejected HTTP bind address");
                assertFalse(message.contains("Unrecognized configuration key"));
                if (message.contains("Listening on:")) {
                    var match = LISTENER.matcher(message);
                    assertTrue(match.find(), "Expected only a loopback listener");
                    port.complete(Integer.parseInt(match.group(1)));
                }
            }
        } catch (IOException e) {
            if (server.isAlive()) {
                throw new AssertionError("Could not read service logs");
            }
        }
        return rejected;
    }

    private static JsonNode parse(String text) {
        try {
            return JSON.readTree(text);
        } catch (JsonProcessingException e) {
            // Avoid copying potentially sensitive output into test reports.
            throw new AssertionError("Expected a JSON record");
        }
    }

    private static void stop(Process server) throws InterruptedException {
        if (server.isAlive()) {
            server.destroy();
            if (!server.waitFor(5, TimeUnit.SECONDS)) {
                server.destroyForcibly();
                assertTrue(server.waitFor(5, TimeUnit.SECONDS), "Backend did not stop");
            }
        }
    }
}
