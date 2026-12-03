package site.scalarstudios.slimewrestling.slime;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;

/**
 * Everything that makes a slime that slime: its color (team), heritage and stats. It's stored on the Wrestling Slime
 * item and copied onto the entity when the slime is placed, so it survives going back and forth between the two.
 *
 * @param color    the slime's dye color, slimes of the same color are allies
 * @param heritage the line the slime comes from
 * @param stats    the slime's stats
 */
public record SlimeData(DyeColor color, Heritage heritage, SlimeStats stats) {
    // Lime, like a vanilla slime
    public static final DyeColor DEFAULT_COLOR = DyeColor.LIME;
    public static final SlimeData DEFAULT = new SlimeData(DEFAULT_COLOR, Heritage.SLIME, SlimeStats.DEFAULT);

    public static final Codec<SlimeData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DyeColor.CODEC.optionalFieldOf("color", DEFAULT_COLOR).forGetter(SlimeData::color),
            Heritage.CODEC.optionalFieldOf("heritage", Heritage.SLIME).forGetter(SlimeData::heritage),
            SlimeStats.CODEC.optionalFieldOf("stats", SlimeStats.DEFAULT).forGetter(SlimeData::stats)
    ).apply(instance, SlimeData::new));

    public static final StreamCodec<FriendlyByteBuf, SlimeData> STREAM_CODEC = StreamCodec.composite(
            DyeColor.STREAM_CODEC, SlimeData::color,
            Heritage.STREAM_CODEC, SlimeData::heritage,
            SlimeStats.STREAM_CODEC, SlimeData::stats,
            SlimeData::new
    );

    /**
     * Makes a copy of this data with a different heritage
     *
     * @param heritage the new heritage
     * @return the copy
     */
    public SlimeData withHeritage(Heritage heritage) {
        return new SlimeData(this.color, heritage, this.stats);
    }
}
