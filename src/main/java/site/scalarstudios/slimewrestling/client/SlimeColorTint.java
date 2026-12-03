package site.scalarstudios.slimewrestling.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.slimewrestling.slime.SlimeColors;
import site.scalarstudios.slimewrestling.item.WrestlingSlimeItem;

/**
 * Tints the Wrestling Slime item by the dye color of the slime it holds. Used in the item model as
 * {"type": "slimewrestling:slime_color"}.
 */
public record SlimeColorTint() implements ItemTintSource {
    public static final MapCodec<SlimeColorTint> MAP_CODEC = MapCodec.unit(new SlimeColorTint());

    @Override
    public int calculate(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return SlimeColors.get(WrestlingSlimeItem.getSlimeData(itemStack).color());
    }

    @Override
    public MapCodec<SlimeColorTint> type() {
        return MAP_CODEC;
    }
}
