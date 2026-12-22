package local.airedteam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ContractTest {
    @Test
    void reservesV1AndDocumentsOnlyLocalHealthReads() throws IOException {
        var api = new YAMLMapper().readTree(Path.of("../docs/api-contract.yaml").toFile());
        assertEquals("3.0.3", api.path("openapi").asText());
        assertEquals("/api/v1", api.at("/servers/0/url").asText());
        var paths = api.path("paths");
        var expected = Set.of("/q/health", "/q/health/live", "/q/health/ready");
        assertEquals(expected.size(), paths.size());
        for (String path : expected) {
            var route = paths.path(path);
            assertEquals("/", route.at("/servers/0/url").asText());
            assertEquals(2, route.size());
            for (String status : Set.of("200", "503")) {
                String ref = route.at("/get/responses/" + status + "/$ref").asText();
                assertTrue(ref.startsWith("#/components/responses/"));
                assertEquals("#/components/schemas/Health",
                        api.at(ref.substring(1)).at("/content/application~1json/schema/$ref").asText());
            }
        }
        var health = api.at("/components/schemas/Health");
        assertEquals("object", health.path("type").asText());
        assertPair(health.path("required"), "status", "checks");
        assertStatus(health.at("/properties/status"));
        var checks = health.at("/properties/checks");
        assertEquals("array", checks.path("type").asText());
        var item = checks.path("items");
        assertEquals("object", item.path("type").asText());
        assertPair(item.path("required"), "name", "status");
        assertStatus(item.at("/properties/status"));
        assertEquals("string", item.at("/properties/name/type").asText());
        assertEquals("object", item.at("/properties/data/type").asText());
    }

    private static void assertStatus(JsonNode status) {
        assertEquals("string", status.path("type").asText());
        assertPair(status.path("enum"), "UP", "DOWN");
    }

    private static void assertPair(JsonNode values, String first, String second) {
        assertTrue(values.isArray());
        assertEquals(2, values.size());
        assertEquals(Set.of(first, second), Set.of(values.get(0).asText(), values.get(1).asText()));
    }
}
