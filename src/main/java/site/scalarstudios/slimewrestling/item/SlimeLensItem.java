package site.scalarstudios.slimewrestling.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Hold it in either hand and look at a slime to see its color, heritage, generation and stats (see SlimeLensOverlay),
 * handy for checking a bred slime before deciding to keep it
 */
public class SlimeLensItem extends Item {
    public SlimeLensItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.slimewrestling.slime_lens").withStyle(ChatFormatting.AQUA));
    }
}
