package glass;

/** Pure scheduling rules for client-side sky effects. No time-of-day gate is applied. */
public final class SkyEffectRules {
    private SkyEffectRules() { }

    public static boolean shouldEmit(boolean openSky, boolean enabled, int tick, int period, int phase) {
        if (!openSky || !enabled || period <= 0) return false;
        return Math.floorMod((long) tick + phase, (long) period) == 0;
    }
}
