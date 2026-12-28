package glass;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class MenuCatalogTest {
    @Test
    void catalogHasOneFeatureListPerMenuTab() {
        assertEquals(10, MenuCatalog.TABS.length);
        assertEquals(MenuCatalog.TABS.length, MenuCatalog.TAB_NAMES[0].length);
    }

    @Test
    void everyFeatureIdentifierIsNonBlankAndUniqueAcrossTabs() {
        Set<String> seen = new HashSet<>();
        for (String[] tab : MenuCatalog.TABS) {
            for (String feature : tab) {
                assertNotNull(feature);
                assertFalse(feature.isBlank());
                assertTrue(seen.add(feature), "Duplicate feature identifier: " + feature);
            }
        }
        assertTrue(seen.size() > 100, "Catalog unexpectedly lost a large portion of its features");
    }

    @Test
    void tabNamesProvideAllSupportedLanguageColumns() {
        assertEquals(3, MenuCatalog.TAB_NAMES.length);
        for (String[] language : MenuCatalog.TAB_NAMES) {
            assertEquals(MenuCatalog.TABS.length, language.length);
            for (String label : language) {
                assertNotNull(label);
                assertFalse(label.isBlank());
            }
        }
    }

    @Test
    void localizedFeatureLabelsHaveThreeNonBlankFallbacks() {
        MenuCatalog.NAMES.forEach((id, labels) -> {
            assertNotNull(id);
            assertFalse(id.isBlank());
            assertNotNull(labels);
            assertEquals(3, labels.length, "Unexpected label tuple for " + id);
            for (String label : labels) {
                assertNotNull(label);
                assertFalse(label.isBlank());
            }
        });
    }

    @Test
    void catalogFeatureListsAreSafeForSearchIteration() {
        for (String[] tab : MenuCatalog.TABS) {
            assertNotNull(tab);
            for (String feature : tab) {
                assertNotNull(MenuCatalog.NAMES.getOrDefault(feature, new String[]{feature, feature, feature}));
            }
        }
    }
}
