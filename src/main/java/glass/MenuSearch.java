package glass;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;

/** Search policy for menu features, independent of screen rendering and input events. */
final class MenuSearch {
    private MenuSearch() { }

    static String[] find(String query, String[][] tabs, Map<String, String[]> names, int activeTab) {
        if (tabs == null || tabs.length == 0) return new String[0];
        if (query == null || query.isEmpty()) {
            int safeTab = Math.max(0, Math.min(activeTab, tabs.length - 1));
            String[] active = tabs[safeTab];
            return active == null ? new String[0] : active;
        }
        if (names == null) return new String[0];
        String needle = query.toLowerCase(Locale.ROOT);
        return Arrays.stream(tabs)
                .filter(java.util.Objects::nonNull)
                .flatMap(Arrays::stream)
                .filter(java.util.Objects::nonNull)
                .filter(id -> {
                    String[] labels = names.get(id);
                    if (labels == null) return id.toLowerCase(Locale.ROOT).contains(needle);
                    return Arrays.stream(labels).filter(java.util.Objects::nonNull)
                            .anyMatch(label -> label.toLowerCase(Locale.ROOT).contains(needle))
                            || id.toLowerCase(Locale.ROOT).contains(needle);
                })
                .distinct()
                .limit(16)
                .toArray(String[]::new);
    }
}
