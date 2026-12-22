package local.airedteam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class UiBundleTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test
    void currentBundleMatchesBuildInputs() throws Exception {
        var frontend = Path.of("../frontend");
        var recorded = JSON.readTree(frontend.resolve("dist/.build-inputs.json").toFile());
        assertEquals(inputs(frontend), recorded, "Stale UI. Run scripts/build-day2.ps1");
    }

    @Test
    void changedAddedAndRemovedInputsInvalidateBundle(@TempDir Path frontend) throws Exception {
        var src = Files.createDirectory(frontend.resolve("src"));
        var page = Files.writeString(src.resolve("page.tsx"), "before");
        var before = inputs(frontend);
        Files.writeString(page, "after");
        var after = inputs(frontend);
        assertNotEquals(before, after);
        var extra = Files.writeString(src.resolve("theme.css"), "style");
        var added = inputs(frontend);
        assertNotEquals(after, added);
        Files.delete(extra);
        assertEquals(after, inputs(frontend));
    }

    private static ObjectNode inputs(Path frontend) throws IOException, NoSuchAlgorithmException {
        var result = JSON.createObjectNode();
        var digest = MessageDigest.getInstance("SHA-256");
        for (var folder : List.of("", "src", "public")) {
            var dir = frontend.resolve(folder);
            if (!Files.exists(dir)) continue;
            try (var files = Files.walk(dir, folder.isEmpty() ? 1 : Integer.MAX_VALUE)) {
                for (var file : files.filter(Files::isRegularFile).toList()) {
                    var key = frontend.relativize(file).toString().replace('\\', '/');
                    if (folder.isEmpty() && !key.matches("index\\.html|package.*\\.json|.*\\.config\\.ts|tsconfig\\.json")) {
                        continue;
                    }
                    result.put(key, HexFormat.of().formatHex(digest.digest(Files.readAllBytes(file))));
                }
            }
        }
        return result;
    }
}
