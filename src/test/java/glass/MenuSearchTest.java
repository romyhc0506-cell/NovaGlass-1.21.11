package glass;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

final class MenuSearchTest {
    private static final String[][] TABS = {{"FPS", "Ping"}, {"SkyBirds", "FPS", null}, null};
    private static final Map<String, String[]> NAMES = Map.of(
            "FPS", new String[]{"ФПС", "FPS"},
            "Ping", new String[]{"Пинг", "Latency"},
            "SkyBirds", new String[]{"Птицы в небе", "Sky Birds"});

    @Test void emptyQueryReturnsActiveTabAndClampsInvalidTab() {
        assertArrayEquals(new String[]{"SkyBirds", "FPS", null}, MenuSearch.find("", TABS, NAMES, 1));
        assertArrayEquals(new String[]{"FPS", "Ping"}, MenuSearch.find(null, TABS, NAMES, -4));
        assertArrayEquals(new String[0], MenuSearch.find("", new String[0][], NAMES, 0));
    }

    @Test void searchMatchesLocalizedAndIdentifierNamesIgnoringCase() {
        assertArrayEquals(new String[]{"FPS"}, MenuSearch.find("фПс", TABS, NAMES, 0));
        assertArrayEquals(new String[]{"SkyBirds"}, MenuSearch.find("SKY", TABS, NAMES, 0));
    }

    @Test void searchSkipsNullEntriesAndDeduplicatesAcrossTabs() {
        assertArrayEquals(new String[]{"FPS"}, MenuSearch.find("fps", TABS, NAMES, 0));
    }

    @Test void searchFallsBackToIdentifiersWhenLabelsAreMissing() {
        assertArrayEquals(new String[]{"UnknownFeature"}, MenuSearch.find("unknown", new String[][]{{"UnknownFeature"}}, Map.of(), 0));
    }

    @Test void invalidInputsReturnEmptyResultsInsteadOfThrowing() {
        assertArrayEquals(new String[0], MenuSearch.find("fps", TABS, null, 0));
        assertArrayEquals(new String[0], MenuSearch.find("fps", null, NAMES, 0));
    }
}
