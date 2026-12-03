package site.scalarstudios.slimewrestling.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import site.scalarstudios.slimewrestling.slime.Heritage;

import java.util.function.Consumer;

/**
 * A soul dropped by a Slime, Magma Cube or Sulfur Cube. Crafting it with 8 Slimeballs makes a Wrestling Slime of its
 * heritage.
 */
public class HeritageSoulItem extends Item {
    private final Heritage heritage;

    public HeritageSoulItem(Heritage heritage, Item.Properties properties) {
        super(properties);
        this.heritage = heritage;
    }

    public Heritage getHeritage() {
        return this.heritage;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.slimewrestling.soul", this.heritage.getDisplayName()).withStyle(ChatFormatting.GRAY));
    }
}
