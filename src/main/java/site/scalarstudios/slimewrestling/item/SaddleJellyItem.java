package site.scalarstudios.slimewrestling.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * A Jelly fed to a deployed Wrestling Slime (Right Click it) to saddle it, turning it into a Racing Slime that's ridden
 * instead of wrestling. Shears take the saddle off again and give the Saddle Jelly back.
 */
public class SaddleJellyItem extends Item {
    public SaddleJellyItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.slimewrestling.saddle_jelly").withStyle(ChatFormatting.GOLD));
        builder.accept(Component.translatable("tooltip.slimewrestling.saddle_jelly.remove").withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.slimewrestling.jelly.use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
