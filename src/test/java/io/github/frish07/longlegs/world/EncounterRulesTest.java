package io.github.frish07.longlegs.world;

import org.junit.Test;
import static org.junit.Assert.*;

public class EncounterRulesTest {
    @Test public void noAutomaticEncounterBeforeSecondDay() {
        assertFalse(EncounterRules.mayAppear(0));
        assertFalse(EncounterRules.mayAppear(23999));
        assertTrue(EncounterRules.mayAppear(24000));
        assertTrue(EncounterRules.mayAppear(48000));
    }

    @Test public void deadlinesStayInsideConfiguredRange() {
        long now = 123456L;
        assertEquals(now + 6000, EncounterRules.nextAttempt(now, 300, 540, 0));
        assertEquals(now + 10800, EncounterRules.nextAttempt(now, 300, 540, 0.99999));
        for (int i = 0; i <= 1000; i++) {
            long due = EncounterRules.nextAttempt(now, 300, 540, i / 1000.0);
            assertTrue(due >= now + 6000);
            assertTrue(due <= now + 10800);
        }
    }

    @Test public void fixedIntervalAndLongRunningWorldsRemainValid() {
        long now = (long) Integer.MAX_VALUE + 24000;
        assertEquals(now + 6000, EncounterRules.nextAttempt(now, 300, 300, 0.5));
    }

    @Test public void resetClockCannotLockOutFutureEncounters() {
        assertEquals(11000, EncounterRules.restoreDeadline(9999999, 1000, 10000));
        assertEquals(1000, EncounterRules.restoreDeadline(500, 1000, 10000));
        assertEquals(6000, EncounterRules.restoreDeadline(6000, 1000, 10000));
    }
}
