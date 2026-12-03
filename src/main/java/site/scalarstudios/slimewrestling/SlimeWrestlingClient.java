package site.scalarstudios.slimewrestling;

import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import site.scalarstudios.slimewrestling.client.IsRacingProperty;
import site.scalarstudios.slimewrestling.client.RacingGearLayer;
import site.scalarstudios.slimewrestling.client.SlimeColorTint;
import site.scalarstudios.slimewrestling.client.SlimeLensOverlay;
import site.scalarstudios.slimewrestling.client.SlimeParticleProvider;
import site.scalarstudios.slimewrestling.client.WrestlingSlimeRenderer;
import site.scalarstudios.slimewrestling.entity.SlimeWrestlingEntities;
import site.scalarstudios.slimewrestling.particle.SlimeWrestlingParticles;

@Mod(value = SlimeWrestling.MODID, dist = Dist.CLIENT)

@EventBusSubscriber(modid = SlimeWrestling.MODID, value = Dist.CLIENT)
public class SlimeWrestlingClient {
    public SlimeWrestlingClient(ModContainer container) {}

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {}

    /**
     * Registers the Wrestling Slime's renderer
     *
     * @param event the event to register entity renderers with
     */
    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(SlimeWrestlingEntities.WRESTLING_SLIME.get(), WrestlingSlimeRenderer::new);
    }

    /**
     * Adds the Slime Lens readout beside the crosshair
     *
     * @param event the event to register HUD layers with
     */
    @SubscribeEvent
    static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, Identifier.fromNamespaceAndPath(SlimeWrestling.MODID, "slime_lens"), new SlimeLensOverlay());
    }

    /**
     * Registers the model for the goggles and saddle a Racing Slime wears
     *
     * @param event the event to register model layers with
     */
    @SubscribeEvent
    static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(RacingGearLayer.LAYER, RacingGearLayer::createLayer);
    }

    /**
     * Registers the Wrestling Slime's landing splat, which uses the grayscale sprite in particles/slime.json
     *
     * @param event the event to register particle providers with
     */
    @SubscribeEvent
    static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(SlimeWrestlingParticles.SLIME.get(), SlimeParticleProvider::new);
    }

    /**
     * Registers the item model property that adds goggles to a Racing Slime's item
     *
     * @param event the event to register conditional item model properties with
     */
    @SubscribeEvent
    static void registerConditionalItemModelProperties(RegisterConditionalItemModelPropertyEvent event) {
        event.register(Identifier.fromNamespaceAndPath(SlimeWrestling.MODID, "racing"), IsRacingProperty.MAP_CODEC);
    }

    /**
     * Registers the tint that colors the Wrestling Slime item by its slime's dye color
     *
     * @param event the event to register item tint sources with
     */
    @SubscribeEvent
    static void registerItemTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Identifier.fromNamespaceAndPath(SlimeWrestling.MODID, "slime_color"), SlimeColorTint.MAP_CODEC);
    }
}
