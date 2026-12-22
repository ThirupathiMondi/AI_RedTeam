package local.airedteam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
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
        assertEquals("object", api.at("/components/schemas/Health/type").asText());
    }
}
