package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.world.ClientWorld;

import java.util.ArrayDeque;
import java.util.Iterator;

/**
 * Small bounded event feed. Events are recorded only when the feature is on;
 * rendering reads a fixed-size queue and performs no world/entity scans.
 */
public final class CombatFeed {
    private static final int CAPACITY = 7;
    private static final long LIFETIME_MS = 12_000L;
    private static final ArrayDeque<Entry> EVENTS = new ArrayDeque<>(CAPACITY);

    private static ClientWorld trackedWorld;
    private static net.minecraft.entity.player.PlayerEntity trackedPlayer;
    private static float previousHealth = -1;
    private static boolean wasDead;

    private record Entry(String kind, String detail, long createdAt, int color) { }

    private CombatFeed() { }

    static void reset() {
        EVENTS.clear();
        trackedWorld = null;
        trackedPlayer = null;
        previousHealth = -1;
        wasDead = false;
    }

    static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            reset();
            return;
        }

        var player = client.player;
        float health = player.getHealth();
        if (trackedWorld != client.world) {
            trackedWorld = client.world;
            EVENTS.clear();
        }
        if (trackedPlayer != player) {
            trackedPlayer = player;
            previousHealth = health;
            wasDead = health <= 0;
            return;
        }

        if (Config.on("CombatFeed")) {
            if (previousHealth >= 0 && health < previousHealth - 0.05f) {
                float loss = previousHealth - health;
                add("DMG", "Получен урон  -" + String.format(java.util.Locale.ROOT, "%.1f", loss) + " HP", 0xFFFF7777);
            }
            if (health <= 0 && !wasDead) add("DOWN", "Ты погиб", 0xFFFF7777);
        }

        previousHealth = health;
        wasDead = health <= 0;

        long cutoff = System.currentTimeMillis() - LIFETIME_MS;
        while (!EVENTS.isEmpty() && EVENTS.peekFirst().createdAt() < cutoff) EVENTS.removeFirst();
    }

    static void recordHit(String target, float damage, boolean killed) {
        if (!Config.on("CombatFeed") || damage <= 0.01f) return;
        String amount = String.format(java.util.Locale.ROOT, "%.1f", damage);
        add("HIT", target + "  -" + amount + " HP", 0xFF82D9FF);
        if (killed) add("KILL", target + " — устранён", 0xFFFFC86B);
    }

    private static void add(String kind, String detail, int color) {
        if (!Config.on("CombatFeed")) return;
        while (EVENTS.size() >= CAPACITY) EVENTS.removeFirst();
        EVENTS.addLast(new Entry(kind, detail, System.currentTimeMillis(), color));
    }

    static void draw(DrawContext context, MinecraftClient client, int screenWidth, int screenHeight) {
        if (!Config.on("CombatFeed") || EVENTS.isEmpty()) return;

        int rows = Math.max(1, Math.min(7, Plus.num("CombatFeed", "rows")));
        int shown = Math.min(rows, EVENTS.size());
        int width = 158;
        int height = 22 + shown * 15;
        int[] saved = Config.POS.getOrDefault("CombatFeed", new int[]{screenWidth - width - 8, 30});
        int x = Config.clampX(saved[0], width, screenWidth);
        int y = Config.clampX(saved[1], height, screenHeight);
        Hud.SIZE.put("CombatFeed", new int[]{x, y, width, height});

        Glass.panel(context, x, y, width, height, 220);
        Glass.round(context, x + 1, y + 1, width - 2, 18, 5, 0xD9141721);
        context.fill(x + 7, y + 6, x + 9, y + 14, Config.accent());
        context.drawText(client.textRenderer, "COMBAT FEED", x + 14, y + 6, Config.accent(), true);

        long now = System.currentTimeMillis();
        Iterator<Entry> iterator = EVENTS.descendingIterator();
        int index = 0;
        while (iterator.hasNext() && index < shown) {
            Entry event = iterator.next();
            long age = Math.max(0, now - event.createdAt());
            int rowY = y + 23 + index * 15;
            String detail = client.textRenderer.trimToWidth(event.detail(), 103);
            String ageText = Math.min(99, age / 1000) + "s";
            context.fill(x + 7, rowY + 2, x + 9, rowY + 10, event.color());
            context.drawText(client.textRenderer, event.kind(), x + 13, rowY + 2, event.color(), true);
            context.drawText(client.textRenderer, detail, x + 43, rowY + 2, 0xFFE7E9F0, false);
            int ageWidth = client.textRenderer.getWidth(ageText);
            context.drawText(client.textRenderer, ageText, x + width - ageWidth - 7, rowY + 2, 0xFF858A9A, false);
            index++;
        }
    }
}
