package site.scalarstudios.slimewrestling.slime;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;

import java.util.function.Consumer;

/**
 * Everything that makes a slime that slime: its color (team), heritage, stats and whether it's saddled for racing.
 * It's stored on the Wrestling Slime item and copied onto the entity when the slime is placed, so it survives going
 * back and forth between the two.
 *
 * @param color    the slime's dye color, slimes of the same color are allies
 * @param heritage the line the slime comes from
 * @param stats    the slime's stats
 * @param racing   true if a Saddle Jelly has made it a Racing Slime, which is ridden instead of wrestling
 * @param generation how many generations of breeding the slime comes from: crafted slimes are generation 1, and a
 *                   bred slime is one generation after its older parent
 * @param breedingCooldownEnd the game time when the slime can breed again (kept here so recalling and redeploying a
 *                            slime doesn't reset it)
 */
public record SlimeData(DyeColor color, Heritage heritage, SlimeStats stats, boolean racing, int generation, long breedingCooldownEnd) {
    // Lime, like a vanilla slime
    public static final DyeColor DEFAULT_COLOR = DyeColor.LIME;
    public static final SlimeData DEFAULT = new SlimeData(DEFAULT_COLOR, Heritage.SLIME, SlimeStats.DEFAULT, false, 1, 0L);

    public static final Codec<SlimeData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            DyeColor.CODEC.optionalFieldOf("color", DEFAULT_COLOR).forGetter(SlimeData::color),
            Heritage.CODEC.optionalFieldOf("heritage", Heritage.SLIME).forGetter(SlimeData::heritage),
            SlimeStats.CODEC.optionalFieldOf("stats", SlimeStats.DEFAULT).forGetter(SlimeData::stats),
            Codec.BOOL.optionalFieldOf("racing", false).forGetter(SlimeData::racing),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("generation", 1).forGetter(SlimeData::generation),
            Codec.LONG.optionalFieldOf("breeding_cooldown_end", 0L).forGetter(SlimeData::breedingCooldownEnd)
    ).apply(instance, SlimeData::new));

    public static final StreamCodec<FriendlyByteBuf, SlimeData> STREAM_CODEC = StreamCodec.composite(
            DyeColor.STREAM_CODEC, SlimeData::color,
            Heritage.STREAM_CODEC, SlimeData::heritage,
            SlimeStats.STREAM_CODEC, SlimeData::stats,
            ByteBufCodecs.BOOL, SlimeData::racing,
            ByteBufCodecs.VAR_INT, SlimeData::generation,
            ByteBufCodecs.VAR_LONG, SlimeData::breedingCooldownEnd,
            SlimeData::new
    );

    /**
     * Describes the slime: its color, heritage, generation, stats and whether it's a Racing Slime. Used by both the
     * Wrestling Slime item's tooltip and the Slime Lens.
     *
     * @param builder takes each line
     */
    public void describe(Consumer<Component> builder) {
        builder.accept(label("color", Component.translatable("color.minecraft." + this.color.getName()).withColor(this.color.getTextColor())));
        builder.accept(label("heritage", this.heritage.getDisplayName().withStyle(ChatFormatting.WHITE)));
        builder.accept(label("generation", Component.literal(String.valueOf(this.generation)).withStyle(ChatFormatting.WHITE)));
        builder.accept(Component.translatable("tooltip.slimewrestling.stats").withStyle(ChatFormatting.GRAY));
        for (SlimeStat stat : SlimeStat.values()) {
            Component value = Component.translatable("tooltip.slimewrestling.stat_value", this.stats.get(stat), SlimeStats.MAX).withStyle(ChatFormatting.WHITE);
            builder.accept(Component.translatable("tooltip.slimewrestling.stat", stat.getDisplayName(), value).withStyle(ChatFormatting.GRAY));
        }
        if (this.racing) {
            builder.accept(Component.translatable("tooltip.slimewrestling.racing").withStyle(ChatFormatting.GOLD));
        }
    }

    /**
     * Builds a "Name: value" line
     *
     * @param key   the line's key, under tooltip.slimewrestling
     * @param value the value to show after the name
     * @return the line
     */
    private static Component label(String key, Component value) {
        return Component.translatable("tooltip.slimewrestling." + key, value).withStyle(ChatFormatting.GRAY);
    }

    /**
     * Makes a copy of this data with a different heritage
     *
     * @param heritage the new heritage
     * @return the copy
     */
    public SlimeData withHeritage(Heritage heritage) {
        return new SlimeData(this.color, heritage, this.stats, this.racing, this.generation, this.breedingCooldownEnd);
    }
}
