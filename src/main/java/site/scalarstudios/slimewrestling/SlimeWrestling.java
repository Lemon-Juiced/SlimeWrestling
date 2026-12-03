package site.scalarstudios.slimewrestling;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.MobSplitEvent;
import site.scalarstudios.slimewrestling.entity.SlimeWrestlingEntities;
import site.scalarstudios.slimewrestling.entity.WrestlingSlime;
import site.scalarstudios.slimewrestling.entity.SlimeLinkEvents;
import site.scalarstudios.slimewrestling.item.SlimeWrestlingCreativeTabs;
import site.scalarstudios.slimewrestling.item.SlimeWrestlingItems;
import site.scalarstudios.slimewrestling.item.component.SlimeWrestlingComponents;
import site.scalarstudios.slimewrestling.particle.SlimeWrestlingParticles;

@Mod(SlimeWrestling.MODID)
public class SlimeWrestling {
    public static final String MODID = "slimewrestling";

    public SlimeWrestling(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        // Register Data Components, Entities, Items and Particles
        SlimeWrestlingComponents.register(modEventBus);
        SlimeWrestlingEntities.register(modEventBus);
        modEventBus.addListener(SlimeWrestlingEntities::registerAttributes);
        SlimeWrestlingItems.register(modEventBus);
        SlimeWrestlingParticles.register(modEventBus);

        // Register Creative Tabs
        SlimeWrestlingCreativeTabs.register(modEventBus);
        modEventBus.addListener(SlimeWrestlingCreativeTabs::registerTabs);

        // Keep deployed slimes tied to their items: recall them when the item or its owner leaves
        SlimeLinkEvents.register();

        // Defeated Wrestling Slimes go back into their item, so they never split like vanilla slimes
        NeoForge.EVENT_BUS.addListener((MobSplitEvent event) -> {
            if (event.getParent() instanceof WrestlingSlime) {
                event.setCanceled(true);
            }
        });
    }

    private void commonSetup(FMLCommonSetupEvent event) {}
}
