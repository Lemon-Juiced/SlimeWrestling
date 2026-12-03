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
import site.scalarstudios.slimewrestling.client.SlimeColorTint;
import site.scalarstudios.slimewrestling.client.WrestlingSlimeRenderer;
import site.scalarstudios.slimewrestling.entity.SlimeWrestlingEntities;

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
     * Registers the tint that colors the Wrestling Slime item by its slime's dye color
     *
     * @param event the event to register item tint sources with
     */
    @SubscribeEvent
    static void registerItemTintSources(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Identifier.fromNamespaceAndPath(SlimeWrestling.MODID, "slime_color"), SlimeColorTint.MAP_CODEC);
    }
}
