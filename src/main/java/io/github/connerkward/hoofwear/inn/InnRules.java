package io.github.connerkward.hoofwear.inn;

/** Pure rules of inn rest (unit-tested). */
public final class InnRules {
    private InnRules() {}

    /** Players that must sleep or rest to skip the night, as vanilla's SleepStatus: max(1, ceil(active * percent / 100)). */
    public static int needed(int activePlayers, int percent) {
        return Math.max(1, (int) Math.ceil(activePlayers * percent / 100.0f));
    }

    /** True when sleepers + resters reach the vanilla threshold (percent > 100 means never, as vanilla). */
    public static boolean nightSkips(int activePlayers, int sleepingOrResting, int percent) {
        if (activePlayers <= 0 || percent > 100) return false;
        return sleepingOrResting >= needed(activePlayers, percent);
    }

    /** First tick of the next morning for a day time (vanilla's wake-up time). */
    public static long nextMorning(long dayTime) {
        long t = dayTime + 24000L;
        return t - t % 24000L;
    }
}
