package glass;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class SkyEffectRulesTest {
    @Test void visibleSkyEffectsAreNotRestrictedByTimeOfDay() {
        assertTrue(SkyEffectRules.shouldEmit(true, true, 12, 6, 0));
    }

    @Test void closedSkyAndDisabledFeaturesDoNotEmit() {
        assertFalse(SkyEffectRules.shouldEmit(false, true, 12, 6, 0));
        assertFalse(SkyEffectRules.shouldEmit(true, false, 12, 6, 0));
    }

    @Test void scheduleUsesPeriodAndPhase() {
        assertTrue(SkyEffectRules.shouldEmit(true, true, 13, 6, 5));
        assertFalse(SkyEffectRules.shouldEmit(true, true, 12, 6, 5));
        assertFalse(SkyEffectRules.shouldEmit(true, true, 12, 6, 0));
    }

    @Test void invalidPeriodNeverEmits() {
        assertFalse(SkyEffectRules.shouldEmit(true, true, 12, 0, 0));
        assertFalse(SkyEffectRules.shouldEmit(true, true, 12, -1, 0));
    }
}
