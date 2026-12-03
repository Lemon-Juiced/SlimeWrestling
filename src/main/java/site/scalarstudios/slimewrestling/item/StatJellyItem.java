package site.scalarstudios.slimewrestling.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import site.scalarstudios.slimewrestling.slime.SlimeStat;

import java.util.function.Consumer;

/**
 * A Jelly fed to a deployed Wrestling Slime (Right Click it) to move a point from one stat to another. Every Jelly
 * raises one stat by 1 and lowers another by 1, so a slime can't be great at everything. A Jelly isn't used up if it
 * would push a stat past 10 or below 0.
 */
public class StatJellyItem extends Item {
    private final SlimeStat up;
    private final SlimeStat down;

    public StatJellyItem(SlimeStat up, SlimeStat down, Item.Properties properties) {
        super(properties);
        this.up = up;
        this.down = down;
    }

    public SlimeStat getUp() {
        return this.up;
    }

    public SlimeStat getDown() {
        return this.down;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("tooltip.slimewrestling.jelly.up", this.up.getDisplayName()).withStyle(ChatFormatting.GREEN));
        builder.accept(Component.translatable("tooltip.slimewrestling.jelly.down", this.down.getDisplayName()).withStyle(ChatFormatting.RED));
        builder.accept(Component.translatable("tooltip.slimewrestling.jelly.use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
