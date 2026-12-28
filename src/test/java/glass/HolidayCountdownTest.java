package glass;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;

class HolidayCountdownTest {
    @Test void countsDownAcrossTheLastDayOfTheYear() {
        assertEquals("0д 00ч 00м 01с",
                HolidayCountdown.format(LocalDateTime.of(2026, 12, 31, 23, 59, 59)));
    }

    @Test void countsDownToTheNextJanuaryFirst() {
        assertEquals("364д 23ч 00м 00с",
                HolidayCountdown.format(LocalDateTime.of(2027, 1, 1, 1, 0)));
    }
}
