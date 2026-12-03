package site.scalarstudios.slimewrestling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/**
 * The see-through outer jelly of a Wrestling Slime, like the vanilla slime's outer layer but tinted by its dye color
 */
public class WrestlingSlimeOuterLayer extends RenderLayer<WrestlingSlimeRenderState, SlimeModel> {
    private final SlimeModel model;

    public WrestlingSlimeOuterLayer(RenderLayerParent<WrestlingSlimeRenderState, SlimeModel> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.model = new SlimeModel(modelSet.bakeLayer(ModelLayers.SLIME_OUTER));
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, WrestlingSlimeRenderState state, float yRot, float xRot) {
        boolean appearsGlowingWithInvisibility = state.appearsGlowing() && state.isInvisible;
        if (state.isInvisible && !appearsGlowingWithInvisibility) {
            return;
        }

        int overlayCoords = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        if (appearsGlowingWithInvisibility) {
            submitNodeCollector.order(1).submitModel(this.model, state, poseStack, RenderTypes.outline(WrestlingSlimeRenderer.TEXTURE), lightCoords, overlayCoords, state.outlineColor);
        } else {
            submitNodeCollector.order(1).submitModel(this.model, state, poseStack, RenderTypes.entityTranslucent(WrestlingSlimeRenderer.TEXTURE), lightCoords, overlayCoords, state.color, null, state.outlineColor);
        }
    }
}
