package glass;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Broad boundary and regression coverage for the pure helpers used by the
 * configuration, HUD, cosmetic particle and sky-effect systems.
 *
 * These tests intentionally avoid Minecraft runtime classes so they can run
 * quickly and deterministically in the ordinary Gradle test task.
 */
final class ComprehensiveRegressionTest {

    @Test
    void integerClampHandlesFullIntDomainAndExactBoundaries() {
        assertEquals(Integer.MIN_VALUE, ConfigValues.clamp(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE));
        assertEquals(Integer.MAX_VALUE, ConfigValues.clamp(Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MAX_VALUE));
        assertEquals(-10, ConfigValues.clamp(-10, -10, 10));
        assertEquals(10, ConfigValues.clamp(10, -10, 10));
        assertEquals(0, ConfigValues.clamp(0, -10, 10));
        assertEquals(-10, ConfigValues.clamp(Integer.MIN_VALUE, -10, 10));
        assertEquals(10, ConfigValues.clamp(Integer.MAX_VALUE, -10, 10));
    }

    @Test
    void integerClampRejectsEveryInvertedRange() {
        assertThrows(IllegalArgumentException.class, () -> ConfigValues.clamp(0, 1, 0));
        assertThrows(IllegalArgumentException.class, () -> ConfigValues.clamp(0, Integer.MAX_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void integerParsingAcceptsSignsAndWhitespaceButRejectsOverflow() {
        assertEquals(0, ConfigValues.parseInt("0", 9));
        assertEquals(-42, ConfigValues.parseInt(" -42 ", 9));
        assertEquals(42, ConfigValues.parseInt("+42", 9));
        assertEquals(9, ConfigValues.parseInt("", 9));
        assertEquals(9, ConfigValues.parseInt("2147483648", 9));
        assertEquals(9, ConfigValues.parseInt("-2147483649", 9));
        assertEquals(9, ConfigValues.parseInt("12.0", 9));
    }

    @Test
    void boundedFloatParsingCoversBoundsAndMalformedValues() {
        assertEquals(-2f, ConfigValues.parseBoundedFloat("-2", 0f, -2f, 3f), 0f);
        assertEquals(3f, ConfigValues.parseBoundedFloat("3", 0f, -2f, 3f), 0f);
        assertEquals(0.25f, ConfigValues.parseBoundedFloat("0.25", 0f, -2f, 3f), 0f);
        assertEquals(-2f, ConfigValues.parseBoundedFloat("-100", 0f, -2f, 3f), 0f);
        assertEquals(3f, ConfigValues.parseBoundedFloat("100", 0f, -2f, 3f), 0f);
        assertEquals(7f, ConfigValues.parseBoundedFloat(null, 7f, -2f, 3f), 0f);
        assertEquals(7f, ConfigValues.parseBoundedFloat("NaN", 7f, -2f, 3f), 0f);
        assertEquals(7f, ConfigValues.parseBoundedFloat("Infinity", 7f, -2f, 3f), 0f);
        assertEquals(7f, ConfigValues.parseBoundedFloat("-Infinity", 7f, -2f, 3f), 0f);
        assertEquals(7f, ConfigValues.parseBoundedFloat("not-a-number", 7f, -2f, 3f), 0f);
    }

    @Test
    void boundedFloatRejectsInvertedRanges() {
        assertThrows(IllegalArgumentException.class,
                () -> ConfigValues.parseBoundedFloat("1", 0f, 2f, -2f));
    }

    @Test
    void hexSanitizerRequiresExactlySixAsciiHexDigits() {
        assertEquals("ABCDEF", ConfigValues.sanitizeHex("abcdef", "112233"));
        assertEquals("A1B2C3", ConfigValues.sanitizeHex("a1B2c3", "112233"));
        assertEquals("112233", ConfigValues.sanitizeHex("#abcdef", "112233"));
        assertEquals("112233", ConfigValues.sanitizeHex("abcde", "112233"));
        assertEquals("112233", ConfigValues.sanitizeHex("abcdef0", "112233"));
        assertEquals("112233", ConfigValues.sanitizeHex("ab cd1", "112233"));
        assertEquals("112233", ConfigValues.sanitizeHex("１２３４５６", "112233"));
        assertEquals("112233", ConfigValues.sanitizeHex(null, "112233"));
    }

    @Test
    void particleBudgetMatchesEveryPerformanceTierBoundary() {
        assertEquals(6, PerformanceBudget.particleLimit(19, 10f, true));
        assertEquals(10, PerformanceBudget.particleLimit(20, 10f, true));
        assertEquals(10, PerformanceBudget.particleLimit(29, 10f, true));
        assertEquals(16, PerformanceBudget.particleLimit(30, 10f, true));
        assertEquals(16, PerformanceBudget.particleLimit(39, 10f, true));
        assertEquals(22, PerformanceBudget.particleLimit(40, 10f, true));
        assertEquals(22, PerformanceBudget.particleLimit(49, 10f, true));
        assertEquals(32, PerformanceBudget.particleLimit(50, 10f, true));
    }

    @Test
    void normalParticleBudgetMatchesEveryPerformanceTierBoundary() {
        assertEquals(10, PerformanceBudget.particleLimit(19, 10f, false));
        assertEquals(16, PerformanceBudget.particleLimit(20, 10f, false));
        assertEquals(16, PerformanceBudget.particleLimit(29, 10f, false));
        assertEquals(24, PerformanceBudget.particleLimit(30, 10f, false));
        assertEquals(24, PerformanceBudget.particleLimit(39, 10f, false));
        assertEquals(40, PerformanceBudget.particleLimit(40, 10f, false));
        assertEquals(40, PerformanceBudget.particleLimit(49, 10f, false));
        assertEquals(64, PerformanceBudget.particleLimit(50, 10f, false));
    }

    @Test
    void frameTimeThresholdsCanLowerBudgetEvenWhenFpsIsHigh() {
        assertEquals(22, PerformanceBudget.particleLimit(144, 20f, true));
        assertEquals(16, PerformanceBudget.particleLimit(144, 25f, true));
        assertEquals(10, PerformanceBudget.particleLimit(144, 33f, true));
        assertEquals(6, PerformanceBudget.particleLimit(144, 50f, true));
        assertEquals(40, PerformanceBudget.particleLimit(144, 20f, false));
        assertEquals(24, PerformanceBudget.particleLimit(144, 25f, false));
        assertEquals(16, PerformanceBudget.particleLimit(144, 33f, false));
        assertEquals(10, PerformanceBudget.particleLimit(144, 50f, false));
    }

    @Test
    void invalidFrameTimesDoNotCreateUnboundedBudgets() {
        assertEquals(32, PerformanceBudget.particleLimit(0, Float.NaN, true));
        assertEquals(32, PerformanceBudget.particleLimit(0, Float.POSITIVE_INFINITY, true));
        assertEquals(32, PerformanceBudget.particleLimit(0, -1f, true));
        assertEquals(64, PerformanceBudget.particleLimit(0, Float.NaN, false));
    }

    @Test
    void performanceModeNeverExceedsNormalModeForSameMeasurements() {
        for (int fps = -20; fps <= 240; fps++) {
            for (int frame = 0; frame <= 100; frame++) {
                int performance = PerformanceBudget.particleLimit(fps, frame, true);
                int normal = PerformanceBudget.particleLimit(fps, frame, false);
                assertTrue(performance <= normal,
                        "Performance budget must not exceed normal budget at fps=" + fps + ", frame=" + frame);
            }
        }
    }

    @Test
    void particleBudgetIsMonotonicAsFrameTimeGetsWorse() {
        for (boolean performanceMode : new boolean[]{true, false}) {
            int previous = Integer.MAX_VALUE;
            for (int frame = 1; frame <= 100; frame++) {
                int current = PerformanceBudget.particleLimit(120, frame, performanceMode);
                assertTrue(current <= previous,
                        "Budget increased at frame time " + frame + "ms in mode " + performanceMode);
                previous = current;
            }
        }
    }

    @Test
    void skyScheduleHonorsPhaseForPositiveAndNegativeTicks() {
        assertTrue(SkyEffectRules.shouldEmit(true, true, 1, 5, 4));
        assertTrue(SkyEffectRules.shouldEmit(true, true, -1, 5, 1));
        assertFalse(SkyEffectRules.shouldEmit(true, true, -1, 5, 0));
        assertTrue(SkyEffectRules.shouldEmit(true, true, Integer.MAX_VALUE, 7, 6));
    }

    @Test
    void skyScheduleRejectsDisabledOrBlockedConditionsBeforeModulo() {
        for (int tick = -20; tick <= 20; tick++) {
            assertFalse(SkyEffectRules.shouldEmit(false, true, tick, 1, 0));
            assertFalse(SkyEffectRules.shouldEmit(true, false, tick, 1, 0));
            assertFalse(SkyEffectRules.shouldEmit(false, false, tick, 1, 0));
        }
    }

    @Test
    void skyScheduleNeverEmitsForNonPositivePeriods() {
        for (int period = -5; period <= 0; period++) {
            assertFalse(SkyEffectRules.shouldEmit(true, true, 0, period, 0));
            assertFalse(SkyEffectRules.shouldEmit(true, true, Integer.MAX_VALUE, period, 99));
        }
    }

    @Test
    void skyScheduleEmitsExactlyOncePerPeriodAcrossAFullCycle() {
        for (int period = 1; period <= 32; period++) {
            int emissions = 0;
            for (int tick = 0; tick < period * 4; tick++) {
                if (SkyEffectRules.shouldEmit(true, true, tick, period, 0)) emissions++;
            }
            assertEquals(4, emissions, "Unexpected emission count for period " + period);
        }
    }

    @Test
    void offhandLabelHandlesEmptyAndSingleStacks() {
        assertEquals("Offhand: Empty", OffhandLabel.format("Offhand: ", "Empty", "Shield", 0));
        assertEquals("Offhand: Empty", OffhandLabel.format("Offhand: ", "Empty", "Shield", -4));
        assertEquals("Offhand: Shield", OffhandLabel.format("Offhand: ", "Empty", "Shield", 1));
        assertEquals("Offhand: Empty", OffhandLabel.format("Offhand: ", "Empty", "   ", 1));
        assertEquals("Offhand: Empty", OffhandLabel.format("Offhand: ", "Empty", null, 64));
    }

    @Test
    void offhandLabelShowsCountOnlyForMultipleItems() {
        assertEquals("Offhand: Totem ×2", OffhandLabel.format("Offhand: ", "Empty", "Totem", 2));
        assertEquals("Offhand: Arrow ×64", OffhandLabel.format("Offhand: ", "Empty", "Arrow", 64));
    }

    @Test
    void holidayCountdownHandlesNewYearAndLeapYearBoundaries() {
        assertEquals("0д 00ч 00м 00с",
                HolidayCountdown.format(LocalDateTime.of(2026, 12, 31, 23, 59, 59, 999_999_999)));
        assertEquals("365д 00ч 00м 00с",
                HolidayCountdown.format(LocalDateTime.of(2027, 1, 1, 0, 0)));
        assertEquals("366д 00ч 00м 00с",
                HolidayCountdown.format(LocalDateTime.of(2027, 1, 1, 0, 0).minusYears(0)
                        .withMonth(1).withDayOfMonth(1).withYear(2028)));
    }
}
