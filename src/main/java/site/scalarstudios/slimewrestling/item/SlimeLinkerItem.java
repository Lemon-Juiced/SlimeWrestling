package site.scalarstudios.slimewrestling.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Used on a bred slime (Right Click it) to turn it into a Wrestling Slime item, so it can be deployed and recalled like
 * any other
 */
public class SlimeLinkerItem extends Item {
    public SlimeLinkerItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.slimewrestling.slime_linker").withStyle(ChatFormatting.AQUA));
        builder.accept(Component.translatable("tooltip.slimewrestling.slime_linker.use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
