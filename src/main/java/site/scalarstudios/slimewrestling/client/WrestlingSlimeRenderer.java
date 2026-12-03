package site.scalarstudios.slimewrestling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.entity.AbstractCubeMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.resources.Identifier;
import site.scalarstudios.slimewrestling.slime.SlimeColors;
import site.scalarstudios.slimewrestling.SlimeWrestling;
import site.scalarstudios.slimewrestling.entity.WrestlingSlime;

/**
 * Draws a Wrestling Slime with the vanilla slime model and a grayscale texture, tinted by its dye color using
 * the softer slime palette in SlimeColors. Both the inner body and the outer jelly are tinted. Racing Slimes also
 * wear goggles and a saddle, see RacingGearLayer.
 */
public class WrestlingSlimeRenderer extends AbstractCubeMobRenderer<WrestlingSlime, WrestlingSlimeRenderState, SlimeModel> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(SlimeWrestling.MODID, "textures/entity/slime/wrestling_slime.png");

    public WrestlingSlimeRenderer(EntityRendererProvider.Context context) {
        super(context, new SlimeModel(context.bakeLayer(ModelLayers.SLIME)));
        this.addLayer(new WrestlingSlimeOuterLayer(this, context.getModelSet()));
        this.addLayer(new RacingGearLayer(this, context.getModelSet()));
    }

    @Override
    public void extractRenderState(WrestlingSlime entity, WrestlingSlimeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.color = SlimeColors.get(entity.getColor());
        state.racing = entity.isRacing();
    }

    @Override
    protected int getModelTint(WrestlingSlimeRenderState state) {
        return state.color;
    }

    // The vanilla cube mob shadow ignores scale, so grow and shrink it with the Size stat too
    @Override
    protected float getShadowRadius(SlimeRenderState state) {
        return super.getShadowRadius(state) * state.scale;
    }

    @Override
    protected void scale(WrestlingSlimeRenderState state, PoseStack poseStack) {
        this.downscaleSlightly(poseStack);
        super.scale(state, poseStack);
    }

    @Override
    public Identifier getTextureLocation(WrestlingSlimeRenderState state) {
        return TEXTURE;
    }

    @Override
    public WrestlingSlimeRenderState createRenderState() {
        return new WrestlingSlimeRenderState();
    }
}
