package glass;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class MenuAnimationTest {
    @Test
    void approachesTargetWithoutOvershooting() {
        float value = MenuAnimation.approach(0f, 1f, 8f, 1f / 60f);
        assertTrue(value > 0f && value < 1f);
        assertTrue(MenuAnimation.approach(value, 1f, 8f, 1f / 60f) > value);
    }

    @Test
    void isIndependentOfFrameRateForEqualElapsedTime() {
        float at30Fps = 0f;
        float at120Fps = 0f;
        for (int i = 0; i < 30; i++) at30Fps = MenuAnimation.approach(at30Fps, 1f, 8f, 1f / 30f);
        for (int i = 0; i < 120; i++) at120Fps = MenuAnimation.approach(at120Fps, 1f, 8f, 1f / 120f);
        assertEquals(at30Fps, at120Fps, 0.0001f);
    }

    @Test
    void clampsLargeAndSmallFrameDeltas() {
        assertEquals(MenuAnimation.approach(0f, 1f, 8f, 0.05f),
                MenuAnimation.approach(0f, 1f, 8f, 1f), 0.000001f);
        assertEquals(MenuAnimation.approach(0f, 1f, 8f, 0.001f),
                MenuAnimation.approach(0f, 1f, 8f, 0f), 0.000001f);
    }

    @Test
    void invalidSpeedLeavesCurrentValueUnchanged() {
        assertEquals(0.25f, MenuAnimation.approach(0.25f, 1f, Float.NaN, 1f / 60f));
        assertEquals(0.25f, MenuAnimation.approach(0.25f, 1f, 0f, 1f / 60f));
    }

    @Test
    void invalidCurrentOrTargetKeepsTheFiniteValue() {
        assertEquals(1f, MenuAnimation.approach(Float.NaN, 1f, 8f, 1f / 60f));
        assertEquals(0.25f, MenuAnimation.approach(0.25f, Float.NaN, 8f, 1f / 60f));
    }
}
