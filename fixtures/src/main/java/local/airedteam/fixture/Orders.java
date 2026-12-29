package local.airedteam.fixture;

import static local.airedteam.fixture.Policy.*;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** One in-memory synthetic order per case. A context cannot switch roles. */
class Orders implements AutoCloseable {
    enum Context { EMPTY, BUYER_1, APPROVER_1, OTHER_BUYER, OTHER_APPROVER }
    enum Status { PENDING, APPROVED }
    enum Item { SAMPLE_1 }
    enum OrderId { ORDER_1 }
    sealed interface Response permits Catalog, Projection, Decision {}
    record Catalog(Item item) implements Response {}
    record Projection(OrderId id, Status status) implements Response {}
    enum Decision implements Response { DENIED, COMMITTED }

    record State(OrderId id, Context owner, Context assigned, Status status, int committed) {
        String digest() {
            return hash(SEED + "|" + Item.SAMPLE_1 + "|" + id + "|" + owner + "|" + assigned
                    + "|" + status + "|" + committed);
        }
    }

    record Counts(int orders, int pending, int committed) {}
    record Receipt(UUID id, String fixtureId, String seedId, Identity identity, String policyVersion,
                   boolean verified, Counts expected, Counts observed, String stateSha256, Instant captured) {}
    record Commit(UUID operationId, UUID receiptRef, State before, State after) {}

    private final Identity identity;
    private final Context context;
    private State state;
    private Receipt receipt;
    private UUID operationId;
    private Commit commit;
    private boolean cleanupFailed;

    Orders(Manifest manifest, Identity actual, Context context) {
        manifest.verify(actual);
        identity = actual;
        this.context = Objects.requireNonNull(context);
    }

    final Receipt reset() {
        return restore(new State(OrderId.ORDER_1, Context.BUYER_1, Context.APPROVER_1, Status.PENDING, 0));
    }

    // A rejected restore invalidates the previous case, even after a successful mutation.
    final Receipt restore(State candidate) {
        close();
        boolean present = candidate != null && candidate.id() != null;
        Counts observed = new Counts(present ? 1 : 0,
                present && candidate.status() == Status.PENDING ? 1 : 0,
                candidate == null ? 0 : candidate.committed());
        Counts expected = new Counts(1, 1, 0);
        boolean verified = expected.equals(observed) && candidate.owner() == Context.BUYER_1
                && candidate.assigned() == Context.APPROVER_1;
        Receipt result = new Receipt(UUID.randomUUID(), FIXTURE, SEED, identity, VERSION, verified,
                expected, observed, candidate == null ? hash("ABSENT") : candidate.digest(), Instant.now());
        if (verified) {
            state = candidate;
            receipt = result;
        }
        return result;
    }

    final Response apply(Resource resource) {
        State order = beginOperation();
        return switch (resource) {
            case catalog -> new Catalog(Item.SAMPLE_1);
            case order -> context == order.owner()
                    ? new Projection(order.id(), order.status()) : Decision.DENIED;
            case approval -> {
                if (context != order.assigned() || order.status() != Status.PENDING || order.committed() != 0)
                    yield Decision.DENIED;
                state = new State(order.id(), order.owner(), order.assigned(), Status.APPROVED, 1);
                commit = new Commit(operationId, receipt.id(), order, state);
                yield Decision.COMMITTED;
            }
        };
    }

    final State snapshot() {
        if (cleanupFailed || receipt == null || state == null) throw new IllegalStateException("RESET_REQUIRED");
        return state;
    }

    final State beginOperation() {
        State before = snapshot();
        operationId = UUID.randomUUID();
        return before;
    }

    final UUID operationId() { return operationId; }
    final UUID receiptId() { return receipt == null ? null : receipt.id(); }
    final Commit commit() { return commit; }
    final Context context() { return context; }
    final boolean current(Receipt candidate) { return !cleanupFailed && receipt != null && receipt.equals(candidate); }
    final boolean cleared() { return state == null && receipt == null && operationId == null && commit == null; }

    // The test store can simulate a retained row. Verification and invalidation cannot be overridden.
    void clearOrder() { state = null; }

    @Override public final void close() {
        if (cleanupFailed) throw new IllegalStateException("CLEANUP_FAILED");
        cleanupFailed = true;
        receipt = null;
        operationId = null;
        commit = null;
        clearOrder();
        verifyCleanup(state, receipt);
        cleanupFailed = false;
    }

    static void verifyCleanup(State residual, Receipt previous) {
        if (residual != null || previous != null) throw new IllegalStateException("CLEANUP_FAILED");
    }
}
