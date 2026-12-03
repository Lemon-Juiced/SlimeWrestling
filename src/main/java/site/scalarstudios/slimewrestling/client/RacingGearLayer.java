package site.scalarstudios.slimewrestling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.monster.slime.SlimeModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import site.scalarstudios.slimewrestling.SlimeWrestling;

/**
 * The goggles and saddle a Racing Slime wears. It's a cube just outside the slime's outer jelly with its own texture,
 * and it isn't tinted, so the gear keeps its colors whatever color the slime is.
 */
public class RacingGearLayer extends RenderLayer<WrestlingSlimeRenderState, SlimeModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(SlimeWrestling.MODID, "wrestling_slime"), "racing_gear");
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(SlimeWrestling.MODID, "textures/entity/slime/racing_slime_gear.png");

    private final SlimeModel model;

    public RacingGearLayer(RenderLayerParent<WrestlingSlimeRenderState, SlimeModel> renderer, EntityModelSet modelSet) {
        super(renderer);
        this.model = new SlimeModel(modelSet.bakeLayer(LAYER));
    }

    /**
     * Makes the gear's cube: the same as the slime's outer cube (and laid out the same on the texture), grown slightly so
     * it sits on the surface
     *
     * @return the layer definition
     */
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("cube", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 16.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.05F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, WrestlingSlimeRenderState state, float yRot, float xRot) {
        if (!state.racing || state.isInvisible) {
            return;
        }
        int overlayCoords = LivingEntityRenderer.getOverlayCoords(state, 0.0F);
        submitNodeCollector.order(2).submitModel(this.model, state, poseStack, RenderTypes.entityTranslucent(TEXTURE), lightCoords, overlayCoords, state.outlineColor);
    }
}
