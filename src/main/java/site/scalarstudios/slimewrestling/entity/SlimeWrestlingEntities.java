package site.scalarstudios.slimewrestling.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.slimewrestling.SlimeWrestling;

public class SlimeWrestlingEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(SlimeWrestling.MODID);

    // Same base size as a vanilla slime, scaled up by its size like any cube mob
    public static final DeferredHolder<EntityType<?>, EntityType<WrestlingSlime>> WRESTLING_SLIME = ENTITIES.registerEntityType(
            "wrestling_slime",
            WrestlingSlime::new,
            MobCategory.CREATURE,
            builder -> builder.sized(0.52F, 0.52F).eyeHeight(0.325F).clientTrackingRange(10)
    );

    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(WRESTLING_SLIME.get(), WrestlingSlime.createAttributes().build());
    }

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
