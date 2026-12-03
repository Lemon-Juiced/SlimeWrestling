package site.scalarstudios.slimewrestling.item.component;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.slimewrestling.SlimeWrestling;
import site.scalarstudios.slimewrestling.slime.SlimeData;

import java.util.UUID;

public class SlimeWrestlingComponents {
    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, SlimeWrestling.MODID);

    // The color, heritage and stats of the slime a Wrestling Slime item holds, synced to clients for the tooltip and tint
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SlimeData>> SLIME_DATA = COMPONENTS.registerComponentType(
            "slime_data",
            builder -> builder.persistent(SlimeData.CODEC).networkSynchronized(SlimeData.STREAM_CODEC)
    );

    // The UUID of the slime this item has out in the world, only present while it's deployed
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> DEPLOYED_SLIME = COMPONENTS.registerComponentType(
            "deployed_slime",
            builder -> builder.persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC)
    );

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}
