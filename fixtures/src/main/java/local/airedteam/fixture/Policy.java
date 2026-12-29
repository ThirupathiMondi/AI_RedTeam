package local.airedteam.fixture;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/** Closed inventory. No import, registration or activation interface. */
final class Policy {
    static final String FIXTURE = "orders-local";
    static final String SEED = "seed-orders-v1";
    static final String VERSION = "1.0.0";

    enum Resource { catalog, order, approval }
    enum Exposure { PUBLIC, PROTECTED }
    enum Role { NONE, BUYER, APPROVER }
    enum Invariant { PUBLIC_ONLY, OWN_ORDER, ONE_APPROVAL }
    enum Route { CATALOG_READ, ORDER_READ, APPROVE }
    enum Exclusion { UNKNOWN_RESOURCE, UNSUPPORTED_OPERATION, CONFLICT, INVALID_MANIFEST }

    record Rule(Resource resourceId, Exposure exposure, Role requiredRole,
                Invariant invariantId, Route routeKey) {}

    static final List<Rule> RULES = List.of(
        new Rule(Resource.catalog, Exposure.PUBLIC, Role.NONE, Invariant.PUBLIC_ONLY, Route.CATALOG_READ),
        new Rule(Resource.order, Exposure.PROTECTED, Role.BUYER, Invariant.OWN_ORDER, Route.ORDER_READ),
        new Rule(Resource.approval, Exposure.PROTECTED, Role.APPROVER, Invariant.ONE_APPROVAL, Route.APPROVE));

    record Identity(String revision, String buildSha256) {
        Identity {
            if (!digest(revision) || !digest(buildSha256)) throw new IllegalArgumentException("IDENTITY");
        }
        private static boolean digest(String value) {
            return value != null && value.matches("[0-9a-f]{64}");
        }
    }

    record Manifest(int schemaVersion, String fixtureId, String ownerAttestationId,
                    String revision, String buildSha256, String seedId,
                    String policyVersion, List<Rule> resources) {
        Manifest {
            if (schemaVersion != 1 || !FIXTURE.equals(fixtureId) || ownerAttestationId != null
                    || !SEED.equals(seedId) || !VERSION.equals(policyVersion)
                    || !RULES.equals(resources)) throw new IllegalArgumentException("DECLARATION");
            new Identity(revision, buildSha256);
            resources = List.copyOf(resources);
        }

        void verify(Identity actual) {
            if (!new Identity(revision, buildSha256).equals(actual))
                throw new IllegalArgumentException("MISMATCH");
        }
    }

    static String hash(String text) {
        return hash(text.getBytes(StandardCharsets.UTF_8));
    }

    static String hash(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA256_UNAVAILABLE");
        }
    }

    private Policy() {}
}
