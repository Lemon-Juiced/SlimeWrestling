package site.scalarstudios.slimewrestling.slime;

import com.mojang.serialization.Codec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/**
 * The line a slime comes from, chosen when it's created and never changed. Heritage doesn't affect stats, it only
 * gives a slime a trait of its own.
 */
public enum Heritage implements StringRepresentable {
    // Slowly regenerates once it's been out of combat for a while
    SLIME("slime"),
    // Immune to fire and lava
    MAGMA_CUBE("magma_cube"),
    // Bursts like a firework when defeated
    SULFUR_CUBE("sulfur_cube");

    public static final Codec<Heritage> CODEC = StringRepresentable.fromEnum(Heritage::values);
    public static final StreamCodec<FriendlyByteBuf, Heritage> STREAM_CODEC = NeoForgeStreamCodecs.enumCodec(Heritage.class);

    private final String name;

    Heritage(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    /**
     * Gets the translated name of this heritage
     *
     * @return the heritage's display name
     */
    public MutableComponent getDisplayName() {
        return Component.translatable("heritage.slimewrestling." + this.name);
    }

    /**
     * Gets a heritage by its position in the enum, falling back to Slime for anything unknown
     *
     * @param id the heritage's ordinal
     * @return the heritage
     */
    public static Heritage byId(int id) {
        Heritage[] values = values();
        return id >= 0 && id < values.length ? values[id] : SLIME;
    }
}
