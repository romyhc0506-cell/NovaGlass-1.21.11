package glass;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class MenuLayoutTest {
    @Test
    void centersPanelAtBothSupportedWidths() {
        assertEquals(252, MenuLayout.left(1000));
        assertEquals(310, MenuLayout.left(1116));
    }

    @Test
    void usesCompactLayoutBelowBreakpoint() {
        assertEquals(2, MenuLayout.left(500));
        assertEquals(59, MenuLayout.left(499));
        assertEquals(-190, MenuLayout.left(0));
    }

    @Test
    void verticallyCentersFixedHeightPanel() {
        assertEquals(50, MenuLayout.top(400));
        assertEquals(106, MenuLayout.top(512));
        assertEquals(-150, MenuLayout.top(0));
    }

    @Test
    void itemColumnsAlternateAndRowsAdvanceByStep() {
        assertEquals(100, MenuLayout.itemX(0));
        assertEquals(232, MenuLayout.itemX(1));
        assertEquals(100, MenuLayout.itemX(2));
        assertEquals(232, MenuLayout.itemX(3));
        assertEquals(MenuLayout.GRID_TOP, MenuLayout.itemY(0, 0));
        assertEquals(MenuLayout.GRID_TOP, MenuLayout.itemY(1, 0));
        assertEquals(MenuLayout.GRID_TOP + MenuLayout.GRID_STEP, MenuLayout.itemY(2, 0));
        assertEquals(MenuLayout.GRID_TOP + MenuLayout.GRID_STEP * 2, MenuLayout.itemY(4, 0));
    }

    @Test
    void scrollMovesRowsUpWithoutChangingTheirColumn() {
        assertEquals(MenuLayout.GRID_TOP + MenuLayout.GRID_STEP * 2 - 54, MenuLayout.itemY(4, 54));
        assertEquals(100, MenuLayout.itemX(4));
        assertEquals(232, MenuLayout.itemX(5));
    }

    @Test
    void negativeScrollIsTreatedAsZero() {
        assertEquals(MenuLayout.itemY(4, 0), MenuLayout.itemY(4, -10));
    }

    @Test
    void emptyAndSmallTabsDoNotScroll() {
        assertEquals(0, MenuLayout.maxScroll(0));
        assertEquals(0, MenuLayout.maxScroll(1));
        assertEquals(0, MenuLayout.maxScroll(16));
    }

    @Test
    void scrollAppearsOnlyWhenContentExceedsViewport() {
        assertEquals(11, MenuLayout.maxScroll(17));
        assertEquals(11, MenuLayout.maxScroll(18));
        assertEquals(38, MenuLayout.maxScroll(20));
    }

    @Test
    void oddItemCountsReserveTheLastHalfRow() {
        assertEquals(11, MenuLayout.maxScroll(17));
        assertEquals(11, MenuLayout.maxScroll(18));
        assertEquals(38, MenuLayout.maxScroll(19));
    }

    @Test
    void scrollClampHandlesNegativeAndOversizedValues() {
        assertEquals(0, MenuLayout.clampScroll(-5, 100));
        assertEquals(45, MenuLayout.clampScroll(45, 100));
        assertEquals(100, MenuLayout.clampScroll(145, 100));
        assertEquals(0, MenuLayout.clampScroll(10, -1));
    }

    @Test
    void viewportIntersectionIncludesTouchingEdges() {
        assertTrue(MenuLayout.intersectsViewport(MenuLayout.GRID_TOP - MenuLayout.ITEM_HEIGHT));
        assertTrue(MenuLayout.intersectsViewport(MenuLayout.GRID_BOTTOM));
        assertFalse(MenuLayout.intersectsViewport(MenuLayout.GRID_TOP - MenuLayout.ITEM_HEIGHT - 1));
        assertFalse(MenuLayout.intersectsViewport(MenuLayout.GRID_BOTTOM + 1));
    }

    @Test
    void cardHitTestingUsesHalfOpenBounds() {
        assertTrue(MenuLayout.containsItem(100, 14, 100, 14));
        assertTrue(MenuLayout.containsItem(231.99, 36.99, 100, 14));
        assertFalse(MenuLayout.containsItem(232, 14, 100, 14));
        assertFalse(MenuLayout.containsItem(100, 37, 100, 14));
        assertFalse(MenuLayout.containsItem(99.99, 20, 100, 14));
    }

    @Test
    void geometryHelpersHandleIntegerExtremesWithoutOverflow() {
        assertEquals(Integer.MAX_VALUE, MenuLayout.maxScroll(Integer.MAX_VALUE));
        assertTrue(MenuLayout.intersectsViewport(Integer.MAX_VALUE) == false);
        assertTrue(MenuLayout.intersectsViewport(Integer.MIN_VALUE) == false);
        assertFalse(MenuLayout.containsItem(2147483780d, 0, Integer.MAX_VALUE, 0));
        assertEquals(Integer.MAX_VALUE, MenuLayout.itemY(Integer.MAX_VALUE, 0));
    }

    @Test
    void maxScrollNeverNegativeAcrossReasonableItemCounts() {
        for (int count = -10; count <= 500; count++) {
            assertTrue(MenuLayout.maxScroll(count) >= 0);
        }
    }
}
