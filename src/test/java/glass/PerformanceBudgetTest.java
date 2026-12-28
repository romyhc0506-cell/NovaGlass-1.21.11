package glass;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

final class PerformanceBudgetTest {
    @Test void normalModeScalesParticleLimitWithFrameRate() {
        assertEquals(10, PerformanceBudget.particleLimit(15, 0, false));
        assertEquals(16, PerformanceBudget.particleLimit(25, 0, false));
        assertEquals(24, PerformanceBudget.particleLimit(35, 0, false));
        assertEquals(40, PerformanceBudget.particleLimit(45, 0, false));
        assertEquals(64, PerformanceBudget.particleLimit(60, 0, false));
    }
    @Test void performanceModeUsesLowerLimits() {
        assertEquals(6, PerformanceBudget.particleLimit(15, 0, true));
        assertEquals(10, PerformanceBudget.particleLimit(25, 0, true));
        assertEquals(16, PerformanceBudget.particleLimit(35, 0, true));
        assertEquals(22, PerformanceBudget.particleLimit(45, 0, true));
        assertEquals(32, PerformanceBudget.particleLimit(60, 0, true));
    }
    @Test void frameTimeCanOverrideMisleadingFps() {
        assertEquals(10, PerformanceBudget.particleLimit(120, 55, false));
        assertEquals(6, PerformanceBudget.particleLimit(120, 55, true));
        assertEquals(40, PerformanceBudget.particleLimit(120, 21, false));
    }
    @Test void invalidMeasurementsUseSafeFallbacks() {
        assertEquals(64, PerformanceBudget.particleLimit(0, Float.NaN, false));
        assertEquals(32, PerformanceBudget.particleLimit(-1, Float.POSITIVE_INFINITY, true));
    }
}
