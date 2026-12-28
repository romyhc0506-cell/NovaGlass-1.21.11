package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.ElytraEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/** Renders real, non-particle 3D wings on the local player's back. */
public final class NovaWingsFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/entity/elytra.png");
    private final ElytraEntityModel wings;

    public NovaWingsFeatureRenderer(
            FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context,
            EntityRendererFactory.Context factory) {
        super(context);
        this.wings = new ElytraEntityModel(factory.getPart(EntityModelLayers.ELYTRA));
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || state.id != mc.player.getId() || state.spectator
                || mc.options.getPerspective().isFirstPerson()) return;

        boolean standalone = Config.on("Wings");
        boolean walking = More.footstepWingsActive();
        if (!standalone && !walking) return;

        boolean wasGliding = state.isGliding;
        matrices.push();
        try {
            state.isGliding = true;
            wings.setAngles(state);
            state.isGliding = wasGliding;

            float scale = standalone ? Plus.num("Wings", "size") / 100.0f : 1.0f;
            if (!Float.isFinite(scale)) scale = 1.0f;
            scale = Math.max(0.5f, Math.min(1.4f, scale));
            matrices.translate(0.0, 0.0, 0.125);
            matrices.scale(scale, scale, scale);
            renderModel(wings, TEXTURE, matrices, queue, light, state, 0xFFFFFFFF, 0);
        } finally {
            state.isGliding = wasGliding;
            matrices.pop();
        }
    }
}
