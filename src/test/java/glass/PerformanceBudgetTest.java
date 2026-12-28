package glass;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PerformanceBudgetTest {
    @Test void performanceModeReducesParticlesAsFrameTimeRises() {
        assertEquals(32, PerformanceBudget.particleLimit(90, 12f, true));
        assertEquals(22, PerformanceBudget.particleLimit(90, 22f, true));
        assertEquals(16, PerformanceBudget.particleLimit(90, 27f, true));
        assertEquals(10, PerformanceBudget.particleLimit(90, 36f, true));
        assertEquals(6, PerformanceBudget.particleLimit(90, 55f, true));
    }

    @Test void normalModeKeepsHigherCeilingButStillRespondsToStutters() {
        assertEquals(64, PerformanceBudget.particleLimit(120, 10f, false));
        assertEquals(40, PerformanceBudget.particleLimit(120, 22f, false));
        assertEquals(10, PerformanceBudget.particleLimit(120, 55f, false));
    }

    @Test void invalidMeasurementsUseSafeFpsFallback() {
        assertEquals(32, PerformanceBudget.particleLimit(0, Float.NaN, true));
        assertEquals(16, PerformanceBudget.particleLimit(0, 27f, true));
    }
}
