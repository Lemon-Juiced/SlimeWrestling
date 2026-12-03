package site.scalarstudios.slimewrestling.slime;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

/**
 * The five stats that decide how a slime fights, each from 0 to 10. Every slime starts at 5 in everything, and feeding
 * it Jellies moves a point from one stat to another, so the total always stays the same.
 *
 * @param size     physical size, collision box and mass
 * @param bounce   jumping power and how often it jumps
 * @param attack   damage dealt on impact, and knockback
 * @param vitality maximum health and natural durability
 * @param speed    horizontal movement speed
 */
public record SlimeStats(int size, int bounce, int attack, int vitality, int speed) {
    public static final int MIN = 0;
    public static final int MAX = 10;
    public static final int STARTING = 5;

    public static final SlimeStats DEFAULT = new SlimeStats(STARTING, STARTING, STARTING, STARTING, STARTING);

    private static final Codec<Integer> STAT_CODEC = Codec.intRange(MIN, MAX);

    public static final Codec<SlimeStats> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            STAT_CODEC.optionalFieldOf("size", STARTING).forGetter(SlimeStats::size),
            STAT_CODEC.optionalFieldOf("bounce", STARTING).forGetter(SlimeStats::bounce),
            STAT_CODEC.optionalFieldOf("attack", STARTING).forGetter(SlimeStats::attack),
            STAT_CODEC.optionalFieldOf("vitality", STARTING).forGetter(SlimeStats::vitality),
            STAT_CODEC.optionalFieldOf("speed", STARTING).forGetter(SlimeStats::speed)
    ).apply(instance, SlimeStats::new));

    public static final StreamCodec<ByteBuf, SlimeStats> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SlimeStats::size,
            ByteBufCodecs.VAR_INT, SlimeStats::bounce,
            ByteBufCodecs.VAR_INT, SlimeStats::attack,
            ByteBufCodecs.VAR_INT, SlimeStats::vitality,
            ByteBufCodecs.VAR_INT, SlimeStats::speed,
            SlimeStats::new
    );

    public SlimeStats {
        size = Mth.clamp(size, MIN, MAX);
        bounce = Mth.clamp(bounce, MIN, MAX);
        attack = Mth.clamp(attack, MIN, MAX);
        vitality = Mth.clamp(vitality, MIN, MAX);
        speed = Mth.clamp(speed, MIN, MAX);
    }

    /**
     * Gets the stats of a bred slime: the average of its parents', rounded down. Rounding down can lose a point wherever
     * the parents' stats average out to a half, so those points go back to random stats that were rounded down. That way
     * a bred slime has the same total as its parents (25) and never goes over it.
     *
     * @param first  one parent's stats
     * @param second the other parent's stats
     * @param random the random source, for handing out the rounded off points
     * @return the bred slime's stats
     */
    public static SlimeStats breed(SlimeStats first, SlimeStats second, RandomSource random) {
        SlimeStats child = DEFAULT;
        List<SlimeStat> roundedDown = new ArrayList<>();
        int total = 0;
        for (SlimeStat stat : SlimeStat.values()) {
            int sum = first.get(stat) + second.get(stat);
            child = child.with(stat, sum / 2);
            total += sum / 2;
            if (sum % 2 != 0) {
                roundedDown.add(stat);
            }
        }
        int parentTotal = Math.min(first.total(), second.total());
        while (total < parentTotal && !roundedDown.isEmpty()) {
            SlimeStat stat = roundedDown.remove(random.nextInt(roundedDown.size()));
            child = child.with(stat, child.get(stat) + 1);
            total++;
        }
        return child;
    }

    /**
     * Gets all five stats added together, 25 for every slime since Jellies only move points around
     *
     * @return the total
     */
    public int total() {
        return this.size + this.bounce + this.attack + this.vitality + this.speed;
    }

    /**
     * Gets the value of one stat
     *
     * @param stat the stat
     * @return its value, from 0 to 10
     */
    public int get(SlimeStat stat) {
        return switch (stat) {
            case SIZE -> this.size;
            case BOUNCE -> this.bounce;
            case ATTACK -> this.attack;
            case VITALITY -> this.vitality;
            case SPEED -> this.speed;
        };
    }

    /**
     * Makes a copy of these stats with one stat changed
     *
     * @param stat  the stat to change
     * @param value its new value, clamped from 0 to 10
     * @return the copy
     */
    public SlimeStats with(SlimeStat stat, int value) {
        return switch (stat) {
            case SIZE -> new SlimeStats(value, this.bounce, this.attack, this.vitality, this.speed);
            case BOUNCE -> new SlimeStats(this.size, value, this.attack, this.vitality, this.speed);
            case ATTACK -> new SlimeStats(this.size, this.bounce, value, this.vitality, this.speed);
            case VITALITY -> new SlimeStats(this.size, this.bounce, this.attack, value, this.speed);
            case SPEED -> new SlimeStats(this.size, this.bounce, this.attack, this.vitality, value);
        };
    }

    /**
     * Checks if a point can be moved from one stat to another without going past 10 or below 0
     *
     * @param up   the stat that goes up
     * @param down the stat that goes down
     * @return true if both stats have room
     */
    public boolean canShift(SlimeStat up, SlimeStat down) {
        return this.get(up) < MAX && this.get(down) > MIN;
    }

    /**
     * Moves a point from one stat to another
     *
     * @param up   the stat that goes up by 1
     * @param down the stat that goes down by 1
     * @return the new stats
     */
    public SlimeStats shift(SlimeStat up, SlimeStat down) {
        return this.with(up, this.get(up) + 1).with(down, this.get(down) - 1);
    }
}
