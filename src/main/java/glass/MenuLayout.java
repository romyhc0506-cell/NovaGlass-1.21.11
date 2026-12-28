package glass;

/**
 * Pure geometry and scrolling rules for the main menu.
 *
 * Keeping these calculations outside the Screen makes layout behavior
 * deterministic and unit-testable without starting the Minecraft renderer.
 */
final class MenuLayout {
    static final int GRID_TOP = 14;
    static final int GRID_BOTTOM = 246;
    static final int GRID_STEP = 27;
    static final int GRID_HEIGHT = GRID_BOTTOM - GRID_TOP;
    static final int PANEL_HEIGHT = 300;
    static final int ITEM_WIDTH = 132;
    static final int ITEM_HEIGHT = 23;

    private MenuLayout() {}

    static int left(int screenWidth) {
        return screenWidth >= 500 ? screenWidth / 2 - 248 : screenWidth / 2 - 190;
    }

    static int top(int screenHeight) {
        return screenHeight / 2 - PANEL_HEIGHT / 2;
    }

    static int itemX(int index) {
        return 100 + Math.floorMod(index, 2) * ITEM_WIDTH;
    }

    static int itemY(int index, int scroll) {
        return GRID_TOP + Math.floorDiv(index, 2) * GRID_STEP - Math.max(0, scroll);
    }

    static int maxScroll(int itemCount) {
        int rows = (Math.max(0, itemCount) + 1) / 2;
        return Math.max(0, rows * GRID_STEP - GRID_HEIGHT);
    }

    static int clampScroll(int scroll, int maxScroll) {
        return Math.max(0, Math.min(Math.max(0, scroll), Math.max(0, maxScroll)));
    }

    static boolean intersectsViewport(int itemTop) {
        return itemTop + ITEM_HEIGHT >= GRID_TOP && itemTop <= GRID_BOTTOM;
    }

    static boolean containsItem(double mouseX, double mouseY, int itemLeft, int itemTop) {
        return mouseX >= itemLeft && mouseX < itemLeft + ITEM_WIDTH
                && mouseY >= itemTop && mouseY < itemTop + ITEM_HEIGHT;
    }
}
