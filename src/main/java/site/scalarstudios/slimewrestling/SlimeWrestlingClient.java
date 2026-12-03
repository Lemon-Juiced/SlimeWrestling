package site.scalarstudios.slimewrestling;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(value = SlimeWrestling.MODID, dist = Dist.CLIENT)

@EventBusSubscriber(modid = SlimeWrestling.MODID, value = Dist.CLIENT)
public class SlimeWrestlingClient {
    public SlimeWrestlingClient(ModContainer container) {}

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {}
}
