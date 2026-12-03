package site.scalarstudios.slimewrestling.slime;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The five stats that decide how a slime fights. These are raw point values for now; what each point is worth (and
 * how many points a slime gets in total) hasn't been decided yet.
 *
 * @param size     physical size, collision box and mass
 * @param bounce   jumping power and how often it jumps
 * @param attack   damage dealt on impact, and knockback
 * @param vitality maximum health and natural durability
 * @param speed    horizontal movement speed
 */
public record SlimeStats(int size, int bounce, int attack, int vitality, int speed) {
    // Placeholder spread until the point system is worked out
    public static final SlimeStats DEFAULT = new SlimeStats(5, 5, 5, 5, 5);

    public static final Codec<SlimeStats> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.optionalFieldOf("size", DEFAULT.size).forGetter(SlimeStats::size),
            Codec.INT.optionalFieldOf("bounce", DEFAULT.bounce).forGetter(SlimeStats::bounce),
            Codec.INT.optionalFieldOf("attack", DEFAULT.attack).forGetter(SlimeStats::attack),
            Codec.INT.optionalFieldOf("vitality", DEFAULT.vitality).forGetter(SlimeStats::vitality),
            Codec.INT.optionalFieldOf("speed", DEFAULT.speed).forGetter(SlimeStats::speed)
    ).apply(instance, SlimeStats::new));

    public static final StreamCodec<ByteBuf, SlimeStats> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SlimeStats::size,
            ByteBufCodecs.VAR_INT, SlimeStats::bounce,
            ByteBufCodecs.VAR_INT, SlimeStats::attack,
            ByteBufCodecs.VAR_INT, SlimeStats::vitality,
            ByteBufCodecs.VAR_INT, SlimeStats::speed,
            SlimeStats::new
    );
}
