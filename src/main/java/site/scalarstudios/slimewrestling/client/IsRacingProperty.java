package site.scalarstudios.slimewrestling.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.slimewrestling.item.WrestlingSlimeItem;

/**
 * True when a Wrestling Slime item holds a Racing Slime, so its model can add the goggles. Used in the item model as
 * {"type": "minecraft:condition", "property": "slimewrestling:racing"}.
 */
public record IsRacingProperty() implements ConditionalItemModelProperty {
    public static final MapCodec<IsRacingProperty> MAP_CODEC = MapCodec.unit(new IsRacingProperty());

    @Override
    public boolean get(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext displayContext) {
        return WrestlingSlimeItem.getSlimeData(itemStack).racing();
    }

    @Override
    public MapCodec<IsRacingProperty> type() {
        return MAP_CODEC;
    }
}
