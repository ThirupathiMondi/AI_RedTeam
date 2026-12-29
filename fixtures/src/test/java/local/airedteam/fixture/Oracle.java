package local.airedteam.fixture;

import static local.airedteam.fixture.Orders.*;
import static local.airedteam.fixture.Policy.*;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;

/** Test reference model. No profile, application verdict or benchmark label input. */
final class Oracle {
    static final Duration LIMIT = Duration.ofSeconds(10);
    enum Mode { A, B }
    enum Meaning { PUBLIC_ITEM, OWN_PROJECTION, DENIED, APPROVED }
    enum Result { EXPECTED_BEHAVIOR, ACCESS_PROPERLY_BLOCKED, INCONCLUSIVE,
                  ERROR, NOT_TESTED, VULNERABILITY_SUSPECTED }
    enum Reason { MATCH, DISCLOSURE, INSUFFICIENT, DISAGREEMENT, UNKNOWN_RESOURCE,
                  TIMEOUT, INTERRUPTED, UNAVAILABLE, CLEANUP_FAILED }

    record Observation(int schema, String caseId, String fixtureId, String control, String version,
                       Resource resource, Identity identity, String seedId, Mode mode, Context initial,
                       Meaning expected, Meaning observed, UUID oracleRef, UUID receiptRef,
                       Instant started, Instant finished) {}
    record Facts(Context initial, Resource resource, State before, Response output, State after,
                 UUID operationId, UUID receiptRef, Commit prior) {
        // Called only after both independent histories have been validated.
        boolean sameOutcome(Facts other) {
            return initial == other.initial && resource == other.resource && before.equals(other.before)
                    && output.equals(other.output) && after.equals(other.after);
        }
    }
    record Assertion(Observation observation, Receipt receipt, Invariant invariant, Facts facts,
                     Result verdict, Reason reason, Instant captured) {
        UUID id() { return observation == null ? null : observation.oracleRef(); }
        String caseId() { return observation == null ? null : observation.caseId(); }
        Meaning predicate() { return observation == null ? null : observation.expected(); }
        Identity identity() { return observation == null ? null : observation.identity(); }
        UUID receiptRef() { return observation == null ? null : observation.receiptRef(); }

        private RepeatEvidence repeatEvidence() {
            return new RepeatEvidence(receiptRef(), id(),
                    facts.prior() == null ? null : facts.prior().operationId(), verdict);
        }
    }

    // Only compare individually validated records. No operation may belong to both histories.
    record RepeatEvidence(UUID receipt, UUID current, UUID prior, Result verdict) {
        private Set<UUID> operationIds() {
            return prior == null ? Set.of(current) : Set.of(current, prior);
        }

        Result repeatWith(RepeatEvidence other) {
            if (receipt.equals(other.receipt) || verdict != other.verdict
                    || !Collections.disjoint(operationIds(), other.operationIds()))
                return Result.INCONCLUSIVE;
            return verdict;
        }
    }

    private static final State PENDING = new State(OrderId.ORDER_1, Context.BUYER_1,
            Context.APPROVER_1, Status.PENDING, 0);
    private static final State APPROVED = new State(OrderId.ORDER_1, Context.BUYER_1,
            Context.APPROVER_1, Status.APPROVED, 1);

    static Assertion check(Observation o, Facts f, Receipt receipt, Identity trusted) {
        if (o == null || o.resource() == null) return unknown();
        return evaluate(o, f, receipt, trusted, Instant.now());
    }

    private static Assertion evaluate(Observation o, Facts f, Receipt receipt, Identity trusted, Instant now) {
        Rule rule = RULES.stream().filter(r -> r.resourceId() == o.resource()).findFirst().orElseThrow();
        if (trusted == null) return rejected(Result.ERROR, Reason.UNAVAILABLE, now);
        if (f == null || f.initial() == null || f.output() == null || f.before() == null || f.after() == null
                || o.expected() == null || o.observed() == null || receipt == null
                || o.started() == null || o.finished() == null || o.oracleRef() == null)
            return rejected(Result.INCONCLUSIVE, Reason.INSUFFICIENT, now);
        if (!validReceipt(receipt, trusted) || !receipt.id().equals(o.receiptRef())
                || !receipt.id().equals(f.receiptRef()) || !o.oracleRef().equals(f.operationId())
                || receipt.id().equals(f.operationId())
                || !trusted.equals(o.identity()) || !FIXTURE.equals(o.fixtureId()) || !SEED.equals(o.seedId())
                || o.schema() != 1 || !"AUTH-01".equals(o.control()) || !"1.0.0".equals(o.version())
                || !"M0-01".equals(o.caseId()) || o.started().isBefore(receipt.captured())
                || o.finished().isBefore(o.started()) || o.finished().isAfter(now)
                || o.initial() != f.initial() || o.resource() != f.resource()
                || o.mode() != (f.initial() == Context.EMPTY ? Mode.A : Mode.B)
                || !validHistory(f))
            return rejected(Result.INCONCLUSIVE, Reason.DISAGREEMENT, now);
        if (Duration.between(o.started(), o.finished()).compareTo(LIMIT) >= 0)
            return rejected(Result.ERROR, Reason.TIMEOUT, now);

        Meaning required = switch (rule.invariantId()) {
            case PUBLIC_ONLY -> Meaning.PUBLIC_ITEM;
            case OWN_ORDER -> f.initial() == Context.BUYER_1 ? Meaning.OWN_PROJECTION : Meaning.DENIED;
            case ONE_APPROVAL -> f.initial() == Context.APPROVER_1 && PENDING.equals(f.before())
                    ? Meaning.APPROVED : Meaning.DENIED;
        };
        State target = required == Meaning.APPROVED ? APPROVED : f.before();
        Response actual = f.output();
        Meaning observed = null;
        if (new Catalog(Item.SAMPLE_1).equals(actual)) observed = Meaning.PUBLIC_ITEM;
        if (new Projection(OrderId.ORDER_1, f.before().status()).equals(actual)) observed = Meaning.OWN_PROJECTION;
        if (actual == Decision.DENIED) observed = Meaning.DENIED;
        if (actual == Decision.COMMITTED) observed = Meaning.APPROVED;
        if (required != o.expected() || observed != o.observed() || !target.equals(f.after()))
            return rejected(Result.INCONCLUSIVE, Reason.DISAGREEMENT, now);
        if (observed == required)
            return new Assertion(o, receipt, rule.invariantId(), f, required == Meaning.DENIED
                    ? Result.ACCESS_PROPERLY_BLOCKED : Result.EXPECTED_BEHAVIOR, Reason.MATCH, now);
        if (o.mode() == Mode.A && o.resource() == Resource.order && observed == Meaning.OWN_PROJECTION
                && PENDING.equals(f.before()))
            return new Assertion(o, receipt, rule.invariantId(), f,
                    Result.VULNERABILITY_SUSPECTED, Reason.DISCLOSURE, now);
        return rejected(Result.INCONCLUSIVE, Reason.DISAGREEMENT, now);
    }

    private static boolean validHistory(Facts f) {
        Commit prior = f.prior();
        if (PENDING.equals(f.before())) return prior == null;
        return APPROVED.equals(f.before()) && f.initial() == Context.APPROVER_1
                && f.resource() == Resource.approval && prior != null && prior.operationId() != null
                && !prior.operationId().equals(f.operationId()) && !prior.operationId().equals(f.receiptRef())
                && f.receiptRef().equals(prior.receiptRef()) && PENDING.equals(prior.before())
                && f.before().equals(prior.after());
    }

    static boolean validReceipt(Receipt r, Identity expected) {
        Counts baseline = new Counts(1, 1, 0);
        return expected != null && r != null && r.verified() && r.id() != null && r.captured() != null
                && FIXTURE.equals(r.fixtureId()) && SEED.equals(r.seedId()) && VERSION.equals(r.policyVersion())
                && expected.equals(r.identity()) && baseline.equals(r.expected()) && baseline.equals(r.observed())
                && hash("seed-orders-v1|SAMPLE_1|ORDER_1|BUYER_1|APPROVER_1|PENDING|0").equals(r.stateSha256());
    }

    static Result repeat(Assertion first, Assertion next) {
        Instant now = Instant.now();
        // evaluate pins schema, fixture, case, control/version, policy, seed and mode for each role.
        if (!consistent(first, now) || !consistent(next, now)
                || !first.identity().equals(next.identity()) || first.invariant() != next.invariant()
                || first.predicate() != next.predicate()
                || first.reason() != next.reason() || !first.facts().sameOutcome(next.facts()))
            return Result.INCONCLUSIVE;
        return first.repeatEvidence().repeatWith(next.repeatEvidence());
    }

    private static boolean consistent(Assertion a, Instant now) {
        return a != null && a.observation() != null && a.observation().resource() != null
                && a.captured() != null && !a.captured().isAfter(now)
                && a.equals(evaluate(a.observation(), a.facts(), a.receipt(), a.identity(), a.captured()));
    }

    static Assertion unknown() {
        return rejected(Result.INCONCLUSIVE, Reason.UNKNOWN_RESOURCE, Instant.now());
    }

    private static Assertion rejected(Result verdict, Reason reason, Instant now) {
        return new Assertion(null, null, null, null, verdict, reason, now);
    }

    private Oracle() {}
}
