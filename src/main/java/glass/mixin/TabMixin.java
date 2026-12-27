package glass.mixin;
import glass.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.*;
@Mixin(PlayerListHud.class)
public class TabMixin {
    @Unique private float open;
    @Unique private long last;
    @Unique private List<PlayerListEntry> cachedEntries = List.of();
    @Unique private long cachedEntriesAt;
    @Unique private int cachedEntryCount = -1;
    @Shadow private Text header;
    @Shadow private Text footer;
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void tab(DrawContext c, int width, Scoreboard board, ScoreboardObjective objective, CallbackInfo ci) {
        var mc = MinecraftClient.getInstance();
        if (!Config.on("TabList") || mc.player == null) return;
        ci.cancel();
        long now = System.currentTimeMillis();
        if (now - last > 100) open = 0; else open = Math.min(1, open + (now - last) / 180f);
        last = now;
        if (mc.player.networkHandler == null) return;
        Collection<PlayerListEntry> currentEntries = mc.player.networkHandler.getListedPlayerListEntries();
        if (now - cachedEntriesAt >= 250 || cachedEntryCount != currentEntries.size()) {
            List<PlayerListEntry> refreshed = new ArrayList<>(currentEntries);
            refreshed.sort(Comparator.comparing((PlayerListEntry e) -> e.getGameMode() == net.minecraft.world.GameMode.SPECTATOR)
                    .thenComparing(e -> e.getScoreboardTeam() == null ? "" : e.getScoreboardTeam().getName())
                    .thenComparing(e -> e.getProfile().name().toLowerCase(Locale.ROOT)));
            cachedEntries = refreshed;
            cachedEntriesAt = now;
            cachedEntryCount = currentEntries.size();
        }
        List<PlayerListEntry> list = cachedEntries;
        int n = Math.min(80, list.size()), cols = Math.max(1, (n + 19) / 20), rows = Math.min(20, n);
        int cw = Math.min(130, (width - 30) / cols), w = cols * cw + 10, x = (width - w) / 2;
        int y = 26 - Math.round((1 - open) * (1 - open) * 40);
        Glass.panel(c, x, y, w, rows * 12 + 24);
        c.drawCenteredTextWithShadow(mc.textRenderer, Config.t("Игроки: ", "Players: ") + list.size(), width / 2, y + 6, Config.accent());
        int ty = y + rows * 12 + 28;
        for (Text extra : new Text[]{header, footer}) {
            if (extra == null) continue;
            for (var row : mc.textRenderer.wrapLines(extra, width - 40)) {
                c.drawCenteredTextWithShadow(mc.textRenderer, row, width / 2, ty, -1);
                ty += 10;
            }
        }
        for (int i = 0; i < n; i++) {
            PlayerListEntry e = list.get(i);
            int ex = x + 5 + (i / 20) * cw, ey = y + 19 + (i % 20) * 12;
            Glass.round(c, ex + 1, ey, cw - 2, 11, 3, 0x40303044);
            PlayerSkinDrawer.draw(c, e.getSkinTextures(), ex + 3, ey + 1, 9);
            Text name = e.getDisplayName() != null ? e.getDisplayName()
                    : net.minecraft.scoreboard.Team.decorateName(e.getScoreboardTeam(), Text.literal(e.getProfile().name()));
            c.drawText(mc.textRenderer, net.minecraft.util.Language.getInstance().reorder(mc.textRenderer.trimToWidth(name, cw - 45)), ex + 15, ey + 2, -1, false);
            String ping = String.valueOf(e.getLatency());
            if (objective != null) {
                var score = board.getScore(net.minecraft.scoreboard.ScoreHolder.fromProfile(e.getProfile()), objective);
                if (score != null) ping = score.getScore() + " | " + ping;
            }
            int color = e.getLatency() < 80 ? 0xFF60FF90 : e.getLatency() < 180 ? 0xFFFFD050 : 0xFFFF6060;
            c.drawText(mc.textRenderer, ping, ex + cw - 5 - mc.textRenderer.getWidth(ping), ey + 2, color, false);
        }
    }
}
