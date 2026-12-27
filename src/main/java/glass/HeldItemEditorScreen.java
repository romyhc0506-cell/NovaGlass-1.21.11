package glass;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;

/**
 * Drag-based visual editor for ordinary held items.
 * Combat items keep their existing vanilla / NovaGlass presentation.
 */
public final class HeldItemEditorScreen extends Screen {
    private final Screen parent;
    private int hand;
    private boolean dragging;
    private double dragOffsetX, dragOffsetY;

    HeldItemEditorScreen(Screen parent) {
        super(Text.literal("NovaGlass — положение предмета"));
        this.parent = parent;
    }

    public static boolean isEditable(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.contains(DataComponentTypes.FOOD)
                || stack.getItem() instanceof BlockItem
                || stack.isOf(Items.MAP)
                || stack.isOf(Items.FILLED_MAP)
                || stack.isOf(Items.BOOK)
                || stack.isOf(Items.WRITTEN_BOOK)
                || stack.isOf(Items.PAPER)
                || stack.isOf(Items.TORCH)
                || stack.isOf(Items.SOUL_TORCH)
                || stack.isOf(Items.LANTERN)
                || stack.isOf(Items.COMPASS)
                || stack.isOf(Items.RECOVERY_COMPASS)
                || stack.isOf(Items.CLOCK);
    }

    private float[] pose() {
        return Config.HELD_ITEM_POS[Math.max(0, Math.min(1, hand))];
    }

    private ItemStack previewStack() {
        if (client != null && client.player != null) {
            ItemStack held = hand == 0 ? client.player.getMainHandStack() : client.player.getOffHandStack();
            if (isEditable(held)) return held.copy();
        }
        return new ItemStack(hand == 0 ? Items.BREAD : Items.TORCH);
    }

    private int panelX() { return width / 2 - 160; }
    private int panelY() { return height / 2 - 112; }

    private int baseX() { return panelX() + (hand == 0 ? 244 : 76); }
    private int baseY() { return panelY() + 132; }
    private int itemX() { return baseX() + Math.round(pose()[0] * 80); }
    private int itemY() { return baseY() - Math.round(pose()[1] * 80); }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xB8000000);
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int x = panelX(), y = panelY();
        Glass.round(context, x, y, 320, 224, 12, 0xF2000000 | Config.bg());
        context.drawCenteredTextWithShadow(textRenderer, "Положение предметов", width / 2, y + 10, Config.accent());
        context.drawCenteredTextWithShadow(textRenderer, "Перетаскивай предмет мышью — положение сразу меняется в игре",
                width / 2, y + 24, 0xFFAAAAAA);

        drawTab(context, x + 12, y + 42, 144, "Правая рука", hand == 0);
        drawTab(context, x + 164, y + 42, 144, "Левая рука", hand == 1);

        int cx = x + 12, cy = y + 68;
        context.fill(cx, cy, cx + 296, cy + 112, 0xB50C1019);
        context.fill(cx + 148, cy + 5, cx + 149, cy + 107, 0x405E6680);
        context.fill(cx + 5, cy + 56, cx + 291, cy + 57, 0x405E6680);
        context.fill(cx + 12, cy + 10, cx + 284, cy + 11, 0x203D465C);
        context.fill(cx + 12, cy + 101, cx + 284, cy + 102, 0x203D465C);

        int bx = baseX(), by = baseY();
        int armX = hand == 0 ? bx - 7 : bx - 15;
        Glass.round(context, armX, by + 10, 22, 38, 5, 0xFF9B765E);
        Glass.round(context, armX + 3, by + 13, 16, 31, 4, 0xFFB88C70);

        int ix = itemX(), iy = itemY();
        float depthPreviewScale = Math.max(0.8f, Math.min(1.2f, 1.0f + pose()[2] * 0.5f));
        int previewSize = Math.round(16 * depthPreviewScale);
        int frameSize = Math.round(26 * depthPreviewScale);
        Glass.round(context, ix - frameSize / 2, iy - frameSize / 2, frameSize, frameSize, 6, 0xAA202A3A);
        context.drawItem(previewStack(), ix - previewSize / 2, iy - previewSize / 2);
        context.drawStrokedRectangle(ix - frameSize / 2, iy - frameSize / 2,
                frameSize, frameSize, Config.accent());

        float[] p = pose();
        String values = String.format(java.util.Locale.ROOT,
                "X %+.2f    Y %+.2f    Z %+.2f", p[0], p[1], p[2]);
        context.drawCenteredTextWithShadow(textRenderer, values, width / 2, y + 186, -1);

        drawTab(context, x + 12, y + 202, 92, "Сброс", false);
        drawTab(context, x + 216, y + 202, 92, "Назад", false);
        context.drawCenteredTextWithShadow(textRenderer, "Колесо мыши — глубина предмета",
                width / 2, y + 172, 0xFF9299AA);
    }

    private void drawTab(DrawContext context, int x, int y, int w, String label, boolean selected) {
        Glass.round(context, x, y, w, 18, 5, selected ? 0xFF353348 : 0xFF20202B);
        context.drawCenteredTextWithShadow(textRenderer, label, x + w / 2, y + 5,
                selected ? Config.accent() : 0xFFE0E0EA);
    }

    private boolean insidePreview(double mouseX, double mouseY) {
        return mouseX >= panelX() + 12 && mouseX <= panelX() + 308
                && mouseY >= panelY() + 68 && mouseY <= panelY() + 180;
    }

    private void resetPose() {
        float[] p = pose();
        p[0] = p[1] = p[2] = 0.0f;
        Config.save();
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int x = panelX(), y = panelY();

        if (click.button() == 0 && my >= y + 42 && my <= y + 60) {
            if (mx >= x + 12 && mx <= x + 156) { hand = 0; dragging = false; return true; }
            if (mx >= x + 164 && mx <= x + 308) { hand = 1; dragging = false; return true; }
        }
        if (click.button() == 0 && my >= y + 202 && my <= y + 220) {
            if (mx >= x + 12 && mx <= x + 104) { resetPose(); return true; }
            if (mx >= x + 216 && mx <= x + 308) { close(); return true; }
        }
        if (insidePreview(mx, my)) {
            if (click.button() == 1) {
                resetPose();
                return true;
            }
            if (click.button() == 0) {
                dragging = true;
                dragOffsetX = mx - itemX();
                dragOffsetY = my - itemY();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (!dragging || click.button() != 0) return super.mouseDragged(click, deltaX, deltaY);
        float[] p = pose();
        float screenX = (float) (click.x() - dragOffsetX);
        float screenY = (float) (click.y() - dragOffsetY);
        p[0] = clamp((screenX - baseX()) / 80.0f, -1.0f, 1.0f);
        p[1] = clamp((baseY() - screenY) / 80.0f, -1.0f, 1.0f);
        return true;
    }

    @Override public boolean mouseReleased(Click click) {
        if (dragging) {
            dragging = false;
            Config.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (insidePreview(mouseX, mouseY) && verticalAmount != 0) {
            float[] p = pose();
            p[2] = clamp(p[2] - Math.signum((float) verticalAmount) * 0.05f, -0.6f, 0.6f);
            Config.save();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override public void close() {
        Config.save();
        client.setScreen(parent);
    }

    @Override public void removed() {
        Config.save();
        dragging = false;
    }

    @Override public boolean shouldPause() { return false; }
}
