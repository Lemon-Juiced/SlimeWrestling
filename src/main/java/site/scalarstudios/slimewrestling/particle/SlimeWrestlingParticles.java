package site.scalarstudios.slimewrestling.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.slimewrestling.SlimeWrestling;

public class SlimeWrestlingParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, SlimeWrestling.MODID);

    // The splat a Wrestling Slime leaves when it lands, tinted by the slime's color
    public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> SLIME = PARTICLES.register("slime", () -> new ParticleType<ColorParticleOption>(false) {
        @Override
        public MapCodec<ColorParticleOption> codec() {
            return ColorParticleOption.codec(this);
        }

        @Override
        public StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
            return ColorParticleOption.streamCodec(this);
        }
    });

    public static void register(IEventBus eventBus) {
        PARTICLES.register(eventBus);
    }
}
