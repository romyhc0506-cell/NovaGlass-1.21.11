package glass;

import com.mojang.serialization.MapCodec;
import glass.mixin.NumericIds;
import glass.mixin.TintIds;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.item.property.numeric.NumericProperty;
import net.minecraft.client.render.item.tint.TintSource;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.HeldItemContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;
import java.util.ArrayList;
import java.util.List;

/** Own-style name tags (only for players you can actually see) and sword tint. */
public final class Tags {
    // Visibility raycasts are refreshed at 10 Hz, not on every rendered frame.
    private static final List<AbstractClientPlayerEntity> VISIBLE_PLAYERS = new ArrayList<>();
    private static ClientWorld visibleWorld;
    private static long nextVisibilityScan;
    private static boolean lastThirdPerson;
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    static void clearCaches() {
        VISIBLE_PLAYERS.clear();
        visibleWorld = null;
        nextVisibilityScan = 0;
    }
    /** Picks the totem / blade skin chosen in the menu (see assets/minecraft/items). */
    private static final class Skin implements NumericProperty {
        static final MapCodec<Skin> CODEC = MapCodec.unit(new Skin());
        @Override public float getValue(ItemStack stack, ClientWorld world, HeldItemContext holder, int seed) {
            return Config.off ? 0 : stack.isOf(Items.TOTEM_OF_UNDYING) ? Config.totem : Config.blade;
        }
        @Override public MapCodec<Skin> getCodec() { return CODEC; }
    }

    private static final class SwordTint implements TintSource {
        static final MapCodec<SwordTint> CODEC = MapCodec.unit(new SwordTint());
        @Override public int getTint(ItemStack stack, ClientWorld world, LivingEntity user) {
            return Config.off ? -1 : Config.pick(Config.swordColor);
        }
        @Override public MapCodec<SwordTint> getCodec() { return CODEC; }
    }

    public static void init() {
        NumericIds.glass$ids().put(Identifier.of("glassvisuals", "skin"), Skin.CODEC);
        TintIds.glass$ids().put(Identifier.of("glassvisuals", "sword"), SwordTint.CODEC);
        WorldRenderEvents.BEFORE_ENTITIES.register(Tags::render);
    }

    private static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.on("NameTags") || mc.player == null || mc.world == null || mc.options.hudHidden) return;
        Camera camera = mc.gameRenderer.getCamera();
        float td = mc.getRenderTickCounter().getTickProgress(false);
        var cam = camera.getCameraPos();
        boolean thirdPerson = camera.isThirdPerson();
        long now = System.currentTimeMillis();
        if (visibleWorld != mc.world || now >= nextVisibilityScan || lastThirdPerson != thirdPerson) {
            VISIBLE_PLAYERS.clear();
            for (AbstractClientPlayerEntity candidate : mc.world.getPlayers()) {
                boolean self = candidate == mc.player;
                if (candidate.isInvisible() || (self && !thirdPerson)) continue;
                if (candidate.getLerpedPos(td).distanceTo(cam) > 48) continue;
                if (!self && mc.world.raycast(new RaycastContext(cam, candidate.getCameraPosVec(td),
                        RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, mc.player))
                        .getType() != HitResult.Type.MISS) continue;
                VISIBLE_PLAYERS.add(candidate);
            }
            visibleWorld = mc.world;
            nextVisibilityScan = now + 100;
            lastThirdPerson = thirdPerson;
        }
        for (AbstractClientPlayerEntity p : VISIBLE_PLAYERS) {
            if (p.isRemoved() || p.isInvisible() || p.getEntityWorld() != mc.world) continue;
            var pos = p.getLerpedPos(td);
            if (pos.distanceTo(cam) > 48) continue;

            MatrixStack m = ctx.matrices();
            m.push();
            try {
                m.translate(pos.x - cam.x, pos.y - cam.y + p.getHeight() + .55, pos.z - cam.z);
                m.multiply(camera.getRotation());

                float hp = p.getHealth() + p.getAbsorptionAmount();
                String name = p.getName().getString() + "  " + Math.round(hp) + " \u2764";
                int bars = Math.max(0, Math.min(20, Math.round(20 * p.getHealth() / p.getMaxHealth())));
                text(ctx, m, name, 0.16f, -1);
                text(ctx, m, "|".repeat(bars), -0.09f, bars > 12 ? 0xFF55FF77 : bars > 6 ? 0xFFFFD040 : 0xFFFF5050);
                ItemStack main = p.getMainHandStack(), off = p.getOffHandStack();
                if (!main.isEmpty()) text(ctx, m, main.getName().getString(), -0.34f - p.getHeight(), Config.accent());
                if (!off.isEmpty()) text(ctx, m, off.getName().getString(), -0.62f - p.getHeight(), 0xFFFFD040);

                int armorIndex = 0;
                for (EquipmentSlot slot : ARMOR_SLOTS) {
                    m.push();
                    try {
                        m.translate((armorIndex++ - 1.5) * .32, .45, 0);
                        m.scale(.3f, .3f, .01f);
                        ItemStack armor = p.getEquippedStack(slot);
                        if (armor.isEmpty()) continue;
                        ItemRenderState state = new ItemRenderState();
                        mc.getItemModelManager().clearAndUpdate(state, armor, ItemDisplayContext.GUI, mc.world, null, 0);
                        state.render(m, ctx.commandQueue(), LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV, 0);
                    } finally {
                        m.pop();
                    }
                }
            } finally {
                m.pop();
            }
        }
    }

    private static void text(WorldRenderContext ctx, MatrixStack m, String s, float y, int color) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        m.push();
        try {
            m.translate(0, y, 0);
            m.scale(.025f, -.025f, .025f);
            ctx.commandQueue().submitText(m, -tr.getWidth(s) / 2f, 0, Text.literal(s).asOrderedText(), false,
                    TextRenderer.TextLayerType.NORMAL, LightmapTextureManager.MAX_LIGHT_COORDINATE, color, 0x70000000, 0);
        } finally {
            m.pop();
        }
    }
}
