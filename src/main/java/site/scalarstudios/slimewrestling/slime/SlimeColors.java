package site.scalarstudios.slimewrestling.slime;

import net.minecraft.world.item.DyeColor;

import java.util.EnumMap;
import java.util.Map;

/**
 * The colors slimes are tinted with for each dye. Raw dye colors are too dark and saturated on a slime, so these are
 * softer versions of them, with Lime matching the vanilla slime. The slime textures are grayscale and get multiplied
 * by these colors.
 */
public final class SlimeColors {
    private static final Map<DyeColor, Integer> COLORS = new EnumMap<>(DyeColor.class);

    static {
        COLORS.put(DyeColor.WHITE, 0xEFF2F2);
        COLORS.put(DyeColor.ORANGE, 0xEFA76C);
        COLORS.put(DyeColor.MAGENTA, 0xD182CA);
        COLORS.put(DyeColor.LIGHT_BLUE, 0x78C4DC);
        COLORS.put(DyeColor.YELLOW, 0xF2DB80);
        COLORS.put(DyeColor.LIME, 0x7EC96E);
        COLORS.put(DyeColor.PINK, 0xEBADBF);
        COLORS.put(DyeColor.GRAY, 0x7F878A);
        COLORS.put(DyeColor.LIGHT_GRAY, 0xB7B7B3);
        COLORS.put(DyeColor.CYAN, 0x55B7B7);
        COLORS.put(DyeColor.PURPLE, 0xA86EC8);
        COLORS.put(DyeColor.BLUE, 0x7378BF);
        COLORS.put(DyeColor.BROWN, 0xA88368);
        COLORS.put(DyeColor.GREEN, 0x8BA450);
        COLORS.put(DyeColor.RED, 0xC36A64);
        COLORS.put(DyeColor.BLACK, 0x45454D);
    }

    private SlimeColors() {}

    /**
     * Gets the tint for a slime of a dye color
     *
     * @param color the slime's dye color
     * @return the tint, as an opaque ARGB color
     */
    public static int get(DyeColor color) {
        return 0xFF000000 | COLORS.getOrDefault(color, 0xFFFFFF);
    }
}
