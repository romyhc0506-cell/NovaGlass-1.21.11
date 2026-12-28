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
    // Keep the selected pearl slot active across normal client ticks so the
    // slot-change packet reaches the server before the use-item packet.
    private static int pearlReturnSlot = -1;
    private static int pearlActiveSlot = -1;
    private static int pearlPhase;
    private static int buffDelay;

    static void queueBuff(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null || mc.player.isSpectator()) return;
        if (mc.player.getMainHandStack().isEmpty()) return;
        buffDelay = 3;
        Hud.toast("Auto Buff: применение через 3 тика");
    }

    static void tickBuff(MinecraftClient mc) {
        if (buffDelay <= 0) return;
        if (mc.player == null || mc.world == null || mc.interactionManager == null || mc.currentScreen != null || Config.off) {
            buffDelay = 0;
            return;
        }
        if (--buffDelay == 0 && !mc.player.getMainHandStack().isEmpty() && !mc.player.isSpectator())
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
    }

    static void totem(MinecraftClient mc) {
        if (wait > 0) { wait--; return; }
        var p = mc.player;
        if (p == null || mc.world == null || mc.interactionManager == null
                || !Config.on("AutoTotem") || mc.currentScreen != null || p.isSpectator()
                || p.currentScreenHandler != p.playerScreenHandler || p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        for (int i = 0; i < 36; i++)
            if (p.getInventory().getMainStacks().get(i).isOf(Items.TOTEM_OF_UNDYING)) {
                mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, i < 9 ? i + 36 : i, 40, SlotActionType.SWAP, p);
                wait = 4;
                return;
            }
    }

    /** Advance the pearl use/restore sequence once per client tick. */
    static void tickPearl(MinecraftClient mc) {
        if (pearlPhase == 0) return;

        var p = mc.player;
        if (p == null) {
            clearPearlPending();
            return;
        }

        var inv = p.getInventory();
        if (mc.world == null || mc.interactionManager == null) {
            if (inv.getSelectedSlot() == pearlActiveSlot) inv.setSelectedSlot(pearlReturnSlot);
            clearPearlPending();
            return;
        }
        // Do not override a manual hotbar change made while the sequence was pending.
        if (inv.getSelectedSlot() != pearlActiveSlot) {
            clearPearlPending();
            return;
        }

        if (pearlPhase == 1) {
            if (Config.off || !Config.on("AutoPearl") || mc.currentScreen != null
                    || p.isSpectator() || mc.interactionManager == null) {
                inv.setSelectedSlot(pearlReturnSlot);
                clearPearlPending();
                return;
            }

            mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
            pearlPhase = 2;
            return;
        }

        inv.setSelectedSlot(pearlReturnSlot);
        clearPearlPending();
    }

    private static void clearPearlPending() {
        pearlReturnSlot = -1;
        pearlActiveSlot = -1;
        pearlPhase = 0;
    }

    static void pearl(MinecraftClient mc) {
        var p = mc.player;
        if (!Config.on("AutoPearl") || mc.currentScreen != null || p == null
                || p.isSpectator() || mc.interactionManager == null || pearlPhase != 0) return;

        var inv = p.getInventory();
        for (int i = 0; i < 9; i++) {
            if (!inv.getMainStacks().get(i).isOf(Items.ENDER_PEARL)) continue;

            int old = inv.getSelectedSlot();
            if (old == i) {
                mc.interactionManager.interactItem(p, Hand.MAIN_HAND);
                return;
            }

            pearlReturnSlot = old;
            pearlActiveSlot = i;
            pearlPhase = 1;
            inv.setSelectedSlot(i);
            return;
        }
    }
}
