package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;

/**
 * A tiny client-side companion that reuses the local player's live skin texture.
 * It is purely cosmetic and is never added to the world as an entity.
 */
public final class MiniPetFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public MiniPetFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Config.on("MiniPet") || mc.player == null || state.id != mc.player.getId()
                || state.spectator || mc.options.getPerspective().isFirstPerson()
                || state.skinTextures == null || state.skinTextures.body() == null) return;

        PlayerEntityModel model = getContextModel();
        matrices.push();
        try {
            float bob = (float) Math.sin((mc.player.age + mc.getRenderTickCounter().getTickProgress(false)) * 0.12f) * 0.055f;
            // Keep the companion beside the player and slightly above the ground.
            matrices.translate(0.78, 0.72 + bob, 0.18);
            matrices.scale(0.32f, 0.32f, 0.32f);
            model.setAngles(state);
            renderModel(model, state.skinTextures.body().texturePath(), matrices, queue,
                    light, state, 0xFFD8EEFF, 0);
        } finally {
            matrices.pop();
        }
    }
}
