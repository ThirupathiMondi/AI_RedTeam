package local.airedteam.fixture;

import static local.airedteam.fixture.Oracle.Result.EXPECTED_BEHAVIOR;
import static local.airedteam.fixture.Oracle.Result.INCONCLUSIVE;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;
import local.airedteam.fixture.Oracle.RepeatEvidence;
import org.junit.jupiter.api.Test;

class EvidenceConsistencyTest {
    private static final UUID RUN_A = new UUID(1, 1);
    private static final UUID RUN_B = new UUID(1, 2);
    private static final UUID A = new UUID(0, 1);
    private static final UUID B = new UUID(0, 2);
    private static final UUID C = new UUID(0, 3);
    private static final UUID D = new UUID(0, 4);
    private static final RepeatEvidence FIRST = new RepeatEvidence(RUN_A, A, B, EXPECTED_BEHAVIOR);

    @Test void sharedPriorIsInconclusive() {
        assertEquals(INCONCLUSIVE, FIRST.repeatWith(new RepeatEvidence(RUN_B, C, B, EXPECTED_BEHAVIOR)));
    }

    @Test void firstCurrentUsedAsSecondPriorIsInconclusive() {
        assertEquals(INCONCLUSIVE, FIRST.repeatWith(new RepeatEvidence(RUN_B, C, A, EXPECTED_BEHAVIOR)));
    }

    @Test void firstPriorUsedAsSecondCurrentIsInconclusive() {
        assertEquals(INCONCLUSIVE, FIRST.repeatWith(new RepeatEvidence(RUN_B, B, D, EXPECTED_BEHAVIOR)));
    }

    @Test void sharedCurrentIsInconclusiveEvenWithoutPrior() {
        var first = new RepeatEvidence(RUN_A, A, null, EXPECTED_BEHAVIOR);
        assertEquals(INCONCLUSIVE, first.repeatWith(new RepeatEvidence(RUN_B, A, null, EXPECTED_BEHAVIOR)));
    }

    @Test void sharedReceiptIsInconclusive() {
        assertEquals(INCONCLUSIVE, FIRST.repeatWith(new RepeatEvidence(RUN_A, C, D, EXPECTED_BEHAVIOR)));
    }

    @Test void disagreementIsInconclusive() {
        assertEquals(INCONCLUSIVE, FIRST.repeatWith(new RepeatEvidence(RUN_B, C, D, INCONCLUSIVE)));
    }

    @Test void disjointHistoriesPreserveAgreement() {
        assertEquals(EXPECTED_BEHAVIOR, FIRST.repeatWith(new RepeatEvidence(RUN_B, C, D, EXPECTED_BEHAVIOR)));
    }

    @Test void absentPriorsDoNotOverlap() {
        var first = new RepeatEvidence(RUN_A, A, null, EXPECTED_BEHAVIOR);
        assertEquals(EXPECTED_BEHAVIOR, first.repeatWith(new RepeatEvidence(RUN_B, C, null, EXPECTED_BEHAVIOR)));
    }
}
