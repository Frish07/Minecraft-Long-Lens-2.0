package io.github.frish07.longlegs.world;

/** Pure encounter rules, shared by the director and persistence code. */
public final class EncounterRules {
    public static final long DAY_TICKS = 24000L;
    private EncounterRules() { }

    public static boolean mayAppear(long worldTime) {
        return worldTime >= DAY_TICKS;
    }

    public static long nextAttempt(long now, int minSeconds, int maxSeconds, double random) {
        int span = Math.max(0, maxSeconds - minSeconds);
        return now + 20L * (minSeconds + (long) Math.floor(Math.min(0.999999, Math.max(0, random)) * (span + 1)));
    }

    public static long restoreDeadline(long savedDeadline, long now, long maxDelay) {
        // Handles old saves or a reset game clock without a permanent encounter lockout.
        return Math.max(now, Math.min(savedDeadline, now + maxDelay));
    }
}
