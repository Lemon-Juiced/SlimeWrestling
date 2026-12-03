package site.scalarstudios.slimewrestling;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(SlimeWrestling.MODID)
public class SlimeWrestling {
    public static final String MODID = "slimewrestling";

    public SlimeWrestling(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {}
}
