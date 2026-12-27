package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;

public final class Actions {
    static Entity target;
    static long targetTime;
    private static int wait;

    static void totem(MinecraftClient mc) {
        if (wait > 0) { wait--; return; }
        var p = mc.player;
        if (!Config.on("AutoTotem") || mc.currentScreen != null || p.isSpectator()
                || p.currentScreenHandler != p.playerScreenHandler || p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        for (int i = 0; i < 36; i++)
            if (p.getInventory().getMainStacks().get(i).isOf(Items.TOTEM_OF_UNDYING)) {
                mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, i < 9 ? i + 36 : i, 40, SlotActionType.SWAP, p);
                wait = 4;
                return;
            }
    }

    static void pearl(MinecraftClient mc) {
        var p = mc.player;
        if (!Config.on("AutoPearl") || mc.currentScreen != null) return;
        var inv = p.getInventory();
        for (int i = 0; i < 9; i++)
            if (inv.getMainStacks().get(i).isOf(Items.ENDER_PEARL)) {
                int old = inv.getSelectedSlot();
                inv.setSelectedSlot(i);
                mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
                inv.setSelectedSlot(old);
                return;
            }
    }
}
