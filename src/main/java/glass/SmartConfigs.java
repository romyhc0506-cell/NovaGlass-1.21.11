package glass;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/**
 * Maps multiplayer server addresses to the three existing local config slots.
 * The map is kept in its own file so saving/loading a normal profile cannot
 * accidentally overwrite the Smart Configs bindings.
 */
public final class SmartConfigs {
    private static final Path FILE = net.fabricmc.loader.api.FabricLoader.getInstance()
            .getConfigDir().resolve("glassvisuals-smart.properties");
    private static final Map<String, Integer> BINDINGS = new LinkedHashMap<>();
    private static boolean enabled = true;
    private static String lastAppliedServer = "";
    private static int lastAppliedSlot;

    private SmartConfigs() { }

    static void init() {
        load();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> apply(client));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            lastAppliedServer = "";
            lastAppliedSlot = 0;
        });
    }

    static boolean enabled() {
        return enabled;
    }

    static String bindingLabel(int slot, MinecraftClient client) {
        String server = serverKey(client);
        Integer current = server == null ? null : BINDINGS.get(server);
        if (current != null && current == slot) return "Этот сервер → слот " + slot + " ✓";
        if (current != null) return "Переназначить сервер: " + current + " → " + slot;
        return "Привязать сервер к слоту " + slot;
    }

    static void toggle() {
        enabled = !enabled;
        save();
        Hud.toast("Smart Configs: " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    static void bindCurrentServer(int slot, MinecraftClient client) {
        if (slot < 1 || slot > 3) return;
        String server = serverKey(client);
        if (server == null) {
            Hud.toast("Smart Configs работает на сетевых серверах");
            return;
        }
        if (!Files.isRegularFile(Config.slot(slot))) {
            Hud.toast("Сначала сохрани конфиг в слот " + slot);
            return;
        }

        BINDINGS.put(server, slot);
        save();
        Hud.toast("Сервер привязан к слоту " + slot + " — применится при следующем входе");
    }

    private static void apply(MinecraftClient client) {
        if (!enabled) return;
        String server = serverKey(client);
        if (server == null) return;

        Integer slot = BINDINGS.get(server);
        if (slot == null || slot < 1 || slot > 3) return;
        if (server.equals(lastAppliedServer) && slot == lastAppliedSlot) return;

        Path profile = Config.slot(slot);
        if (!Files.isRegularFile(profile)) {
            Hud.toast("Smart Configs: слот " + slot + " не найден");
            return;
        }

        Config.load(profile);
        lastAppliedServer = server;
        lastAppliedSlot = slot;
        Hud.toast("Smart Configs: загружен профиль " + slot);
    }

    private static String serverKey(MinecraftClient client) {
        if (client == null || client.getCurrentServerEntry() == null) return null;
        String address = client.getCurrentServerEntry().address;
        if (address == null || address.isBlank()) return null;
        return address.trim().toLowerCase(Locale.ROOT);
    }

    private static void load() {
        BINDINGS.clear();
        Properties properties = new Properties();
        if (!Files.isRegularFile(FILE)) return;
        try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            properties.load(reader);
            enabled = Boolean.parseBoolean(properties.getProperty("enabled", "true"));
            for (String property : properties.stringPropertyNames()) {
                if (!property.startsWith("server.")) continue;
                try {
                    byte[] decoded = Base64.getUrlDecoder().decode(property.substring("server.".length()));
                    String server = new String(decoded, StandardCharsets.UTF_8).trim().toLowerCase(Locale.ROOT);
                    int slot = Integer.parseInt(properties.getProperty(property, "0"));
                    if (!server.isEmpty() && slot >= 1 && slot <= 3) BINDINGS.put(server, slot);
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed entries and continue loading valid bindings.
                }
            }
        } catch (IOException ignored) {
            // Smart Configs is optional; a broken local file must not stop the client.
        }
    }

    private static void save() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        BINDINGS.forEach((server, slot) -> {
            String encoded = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(server.getBytes(StandardCharsets.UTF_8));
            properties.setProperty("server." + encoded, Integer.toString(slot));
        });

        Path temporary = FILE.resolveSibling(FILE.getFileName() + ".tmp");
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                properties.store(writer, "NovaGlass Smart Configs");
            }
            try {
                Files.move(temporary, FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException error) {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException cleanupError) {
                error.addSuppressed(cleanupError);
            }
            Hud.toast("Не удалось сохранить Smart Configs");
        }
    }
}
