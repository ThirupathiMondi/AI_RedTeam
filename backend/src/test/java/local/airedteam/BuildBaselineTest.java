package local.airedteam;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.DataInputStream;
import java.io.IOException;
import org.junit.jupiter.api.Test;

class BuildBaselineTest {
    @Test
    void runsOnJava21() {
        assertEquals(21, Runtime.version().feature());
    }

    @Test
    void compilesToJava21Bytecode() throws IOException {
        try (var input = new DataInputStream(
                BuildBaselineTest.class.getResourceAsStream("BuildBaselineTest.class"))) {
            input.skipNBytes(6); // Class file magic and minor version.
            assertEquals(65, input.readUnsignedShort());
        }
    }

    @Test
    void usesStandaloneJupiter() {
        assertEquals("5.14.4", Test.class.getPackage().getImplementationVersion());
        assertNull(getClass().getResource("/io/quarkus/test/junit/QuarkusTest.class"),
                "Keep the standalone JUnit 5 suite separate from Quarkus integration tests");
    }
}
