package glass;

/**
 * Pure adaptive particle-budget policy. It only limits NovaGlass cosmetic emissions;
 * Minecraft and server-owned particles are not modified.
 */
public final class PerformanceBudget {
    private PerformanceBudget() { }

    static int particleLimit(int fps, float frameTimeMs, boolean performanceMode) {
        float frame = Float.isFinite(frameTimeMs) && frameTimeMs > 0 ? frameTimeMs : 0;
        int measuredFps = fps;
        if (measuredFps <= 0 && frame > 0) measuredFps = Math.max(1, Math.round(1000f / frame));
        if (measuredFps <= 0) measuredFps = 60;

        if (performanceMode) {
            if (measuredFps < 20 || frame >= 50f) return 6;
            if (measuredFps < 30 || frame >= 33f) return 10;
            if (measuredFps < 40 || frame >= 25f) return 16;
            if (measuredFps < 50 || frame >= 20f) return 22;
            return 32;
        }

        if (measuredFps < 20 || frame >= 50f) return 10;
        if (measuredFps < 30 || frame >= 33f) return 16;
        if (measuredFps < 40 || frame >= 25f) return 24;
        if (measuredFps < 50 || frame >= 20f) return 40;
        return 64;
    }
}
