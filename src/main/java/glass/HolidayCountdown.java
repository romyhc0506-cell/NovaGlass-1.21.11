package glass;

import java.time.Duration;
import java.time.LocalDateTime;

final class HolidayCountdown {
    private HolidayCountdown() { }

    static String format(LocalDateTime now) {
        LocalDateTime nextYear = LocalDateTime.of(now.getYear() + 1, 1, 1, 0, 0);
        Duration remaining = Duration.between(now, nextYear);
        long seconds = Math.max(0, remaining.getSeconds());
        long days = seconds / 86_400;
        long hours = (seconds % 86_400) / 3_600;
        long minutes = (seconds % 3_600) / 60;
        long secs = seconds % 60;
        return String.format(java.util.Locale.ROOT, "%dд %02dч %02dм %02dс", days, hours, minutes, secs);
    }
}
