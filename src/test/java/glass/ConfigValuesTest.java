package glass;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class ConfigValuesTest {
    @Test void clampsIntegers() {
        assertEquals(0, ConfigValues.clamp(-5, 0, 100));
        assertEquals(100, ConfigValues.clamp(150, 0, 100));
        assertEquals(42, ConfigValues.clamp(42, 0, 100));
    }
    @Test void rejectsInvertedRanges() {
        assertThrows(IllegalArgumentException.class, () -> ConfigValues.clamp(1, 10, 0));
    }
    @Test void parsesIntegersWithFallbacks() {
        assertEquals(21, ConfigValues.parseInt(" 21 ", 0));
        assertEquals(7, ConfigValues.parseInt("broken", 7));
        assertEquals(7, ConfigValues.parseInt(null, 7));
    }
    @Test void boundsOnlyFiniteFloatValues() {
        assertEquals(0.5f, ConfigValues.parseBoundedFloat("0.1", 1f, 0.5f, 2f), 0.0001f);
        assertEquals(2f, ConfigValues.parseBoundedFloat("9.0", 1f, 0.5f, 2f), 0.0001f);
        assertEquals(1f, ConfigValues.parseBoundedFloat("NaN", 1f, 0.5f, 2f), 0.0001f);
        assertEquals(1f, ConfigValues.parseBoundedFloat("Infinity", 1f, 0.5f, 2f), 0.0001f);
        assertEquals(1f, ConfigValues.parseBoundedFloat("bad", 1f, 0.5f, 2f), 0.0001f);
    }
    @Test void normalizesHexAndFallsBackOnInvalidInput() {
        assertEquals("A0B1C2", ConfigValues.sanitizeHex("a0b1c2", "FFFFFF"));
        assertEquals("FFFFFF", ConfigValues.sanitizeHex("#ffffff", "FFFFFF"));
        assertEquals("FFFFFF", ConfigValues.sanitizeHex(null, "FFFFFF"));
    }
}
