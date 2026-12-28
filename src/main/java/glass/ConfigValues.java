package glass;

import java.util.Locale;

/** Pure helpers for validating persisted settings before they reach game/UI code. */
public final class ConfigValues {
    private ConfigValues() { }

    public static int clamp(int value, int min, int max) {
        if (min > max) throw new IllegalArgumentException("min must not exceed max");
        return Math.max(min, Math.min(max, value));
    }

    public static int parseInt(String raw, int fallback) {
        if (raw == null) return fallback;
        try { return Integer.parseInt(raw.trim()); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    public static float parseBoundedFloat(String raw, float fallback, float min, float max) {
        if (min > max) throw new IllegalArgumentException("min must not exceed max");
        if (raw == null) return fallback;
        try {
            float value = Float.parseFloat(raw.trim());
            if (!Float.isFinite(value)) return fallback;
            return Math.max(min, Math.min(max, value));
        } catch (NumberFormatException ignored) { return fallback; }
    }

    public static String sanitizeHex(String raw, String fallback) {
        if (raw == null || !raw.matches("[0-9a-fA-F]{6}")) return fallback;
        return raw.toUpperCase(Locale.ROOT);
    }
}
