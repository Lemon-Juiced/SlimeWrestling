package site.scalarstudios.slimewrestling.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.BreakingItemParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.RandomSource;

/**
 * Makes the landing splat for Wrestling Slimes. It behaves like the vanilla slime splat (small falling bits of a
 * slime ball), but uses a grayscale sprite tinted by the color in the particle's options.
 */
public class SlimeParticleProvider implements ParticleProvider<ColorParticleOption> {
    private final SpriteSet sprites;

    public SlimeParticleProvider(SpriteSet sprites) {
        this.sprites = sprites;
    }

    @Override
    public Particle createParticle(ColorParticleOption options, ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, RandomSource random) {
        BreakingItemParticle particle = new BreakingItemParticle(level, x, y, z, this.sprites.get(random));
        particle.setColor(options.getRed(), options.getGreen(), options.getBlue());
        return particle;
    }
}
