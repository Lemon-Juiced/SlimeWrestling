package site.scalarstudios.slimewrestling.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * A Jelly fed to a deployed slime (Right Click it) to make it breed with another slime of its color that's also been
 * fed one
 */
public class LoveJellyItem extends Item {
    public LoveJellyItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.slimewrestling.love_jelly").withStyle(ChatFormatting.LIGHT_PURPLE));
        builder.accept(Component.translatable("tooltip.slimewrestling.love_jelly.baby").withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("tooltip.slimewrestling.jelly.use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
