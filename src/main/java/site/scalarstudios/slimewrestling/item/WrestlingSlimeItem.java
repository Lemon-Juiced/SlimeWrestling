package site.scalarstudios.slimewrestling.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;
import site.scalarstudios.slimewrestling.entity.SlimeWrestlingEntities;
import site.scalarstudios.slimewrestling.entity.WrestlingSlime;
import site.scalarstudios.slimewrestling.item.component.SlimeWrestlingComponents;
import site.scalarstudios.slimewrestling.slime.SlimeData;
import site.scalarstudios.slimewrestling.slime.SlimeStat;
import site.scalarstudios.slimewrestling.slime.SlimeStats;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * A slime kept in the inventory. Right Click a block to deploy its slime, and Shift + Right Click to recall it. The item
 * is never used up: while the slime is out the item remembers it, so it can only be deployed once at a time, and when
 * the slime is defeated it goes back into this item.
 *
 * A slime is only out while its item stays with its owner. If the item leaves their inventory (dropped, put in a
 * container) or the owner logs out or dies, the slime is recalled into it first. See SlimeLinkEvents.
 */
public class WrestlingSlimeItem extends Item {
    // Short delay after deploying or recalling, so slimes can't be spammed in and out
    public static final int COOLDOWN_TICKS = 20;

    public WrestlingSlimeItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * Gets the slime data stored on a Wrestling Slime, or the defaults if it has none
     *
     * @param stack the Wrestling Slime
     * @return the slime's data
     */
    public static SlimeData getSlimeData(ItemStack stack) {
        return stack.getOrDefault(SlimeWrestlingComponents.SLIME_DATA.get(), SlimeData.DEFAULT);
    }

    /**
     * Checks if a Wrestling Slime has its slime out in the world
     *
     * @param stack the Wrestling Slime
     * @return true if it's deployed
     */
    public static boolean isDeployed(ItemStack stack) {
        return stack.has(SlimeWrestlingComponents.DEPLOYED_SLIME.get());
    }

    /**
     * Finds the Wrestling Slime item a player holds for a deployed slime, anywhere in their inventory or on their cursor
     *
     * @param player the slime's owner
     * @param slime  the UUID of the deployed slime
     * @return the item, or null if the player doesn't have it
     */
    public static @Nullable ItemStack findLinkedStack(Player player, UUID slime) {
        ItemStack carried = player.containerMenu.getCarried();
        if (isLinkedTo(carried, slime)) {
            return carried;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (isLinkedTo(stack, slime)) {
                return stack;
            }
        }
        return null;
    }

    private static boolean isLinkedTo(ItemStack stack, UUID slime) {
        return stack.getItem() instanceof WrestlingSlimeItem && slime.equals(stack.get(SlimeWrestlingComponents.DEPLOYED_SLIME.get()));
    }

    /**
     * Puts a slime back into its item, keeping any changes made while it was out (like its color)
     *
     * @param stack the Wrestling Slime the slime belongs to
     * @param slime the slime coming back
     */
    public static void storeSlime(ItemStack stack, WrestlingSlime slime) {
        stack.set(SlimeWrestlingComponents.SLIME_DATA.get(), slime.getSlimeData());
        stack.remove(SlimeWrestlingComponents.DEPLOYED_SLIME.get());
    }

    /**
     * Pulls a deployed slime back into its item, from wherever it is. If the slime can't be found (it's in an unloaded
     * chunk) the item is still freed, and the slime removes itself when it's next loaded.
     *
     * @param server the server, to search every dimension
     * @param stack  the Wrestling Slime
     * @return the slime that was recalled, or null if it couldn't be found (or the item wasn't deployed)
     */
    public static @Nullable WrestlingSlime recallInto(MinecraftServer server, ItemStack stack) {
        if (!isDeployed(stack)) {
            return null;
        }
        WrestlingSlime slime = findDeployedSlime(server, stack);
        if (slime != null) {
            slime.level().playSound(null, slime, SoundEvents.SLIME_SQUISH, SoundSource.NEUTRAL, 1.0F, 1.2F);
            storeSlime(stack, slime);
            slime.discard();
        } else {
            stack.remove(SlimeWrestlingComponents.DEPLOYED_SLIME.get());
        }
        return slime;
    }

    /**
     * Recalls every slime a player has deployed, from the items in their inventory and on their cursor
     *
     * @param player the player
     */
    public static void recallAll(Player player) {
        MinecraftServer server = player.level().getServer();
        if (server == null) {
            return;
        }
        recallInto(server, player.containerMenu.getCarried());
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            recallInto(server, player.getInventory().getItem(i));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown()) {
            return recall(context.getLevel(), player, context.getItemInHand());
        }
        return deploy(context);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        // Deploying needs a block to place the slime on, but recalling works from anywhere
        if (player.isShiftKeyDown()) {
            return recall(level, player, player.getItemInHand(hand));
        }
        return InteractionResult.PASS;
    }

    /**
     * Places this item's slime on the clicked block, unless it's already out
     *
     * @param context the block the item was used on
     * @return the result of the interaction
     */
    private static InteractionResult deploy(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        // Only one of each slime out at a time. If its slime can't be found any more, the link is stale and it's free to deploy
        if (isDeployed(stack)) {
            if (findDeployedSlime(serverLevel.getServer(), stack) != null) {
                if (player != null) {
                    player.sendOverlayMessage(Component.translatable("item.slimewrestling.wrestling_slime.already_deployed").withStyle(ChatFormatting.RED));
                }
                return InteractionResult.FAIL;
            }
            stack.remove(SlimeWrestlingComponents.DEPLOYED_SLIME.get());
        }

        // Place the slime in the clicked block if it's open, otherwise next to it (like a spawn egg)
        BlockPos clickedPos = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockPos spawnPos = level.getBlockState(clickedPos).getCollisionShape(level, clickedPos).isEmpty() ? clickedPos : clickedPos.relative(face);
        boolean movedUp = !clickedPos.equals(spawnPos) && face == Direction.UP;

        SlimeData data = getSlimeData(stack);
        WrestlingSlime slime = SlimeWrestlingEntities.WRESTLING_SLIME.get().spawn(serverLevel, placed -> {
            placed.setSlimeData(data);
            placed.setOwner(player == null ? null : player.getUUID());
        }, spawnPos, EntitySpawnReason.SPAWN_ITEM_USE, true, movedUp);
        if (slime == null) {
            return InteractionResult.FAIL;
        }

        // Every deploy starts at full health
        slime.setHealth(slime.getMaxHealth());
        stack.set(SlimeWrestlingComponents.DEPLOYED_SLIME.get(), slime.getUUID());
        if (player != null) {
            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
        }
        level.gameEvent(player, GameEvent.ENTITY_PLACE, spawnPos);
        return InteractionResult.SUCCESS;
    }

    /**
     * Pulls this item's slime back in from wherever it is
     *
     * @param level  the level the player is in
     * @param player the player recalling it
     * @param stack  the Wrestling Slime
     * @return the result of the interaction
     */
    private static InteractionResult recall(Level level, Player player, ItemStack stack) {
        if (!isDeployed(stack)) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        recallInto(serverLevel.getServer(), stack);
        level.playSound(null, player, SoundEvents.SLIME_SQUISH_SMALL, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
        return InteractionResult.SUCCESS;
    }

    /**
     * Looks for this item's deployed slime in every loaded dimension
     *
     * @param server the server, to search every dimension
     * @param stack  the Wrestling Slime
     * @return the slime, or null if it isn't loaded or doesn't exist
     */
    private static @Nullable WrestlingSlime findDeployedSlime(MinecraftServer server, ItemStack stack) {
        UUID uuid = stack.get(SlimeWrestlingComponents.DEPLOYED_SLIME.get());
        if (uuid == null) {
            return null;
        }
        for (ServerLevel each : server.getAllLevels()) {
            Entity entity = each.getEntity(uuid);
            if (entity instanceof WrestlingSlime slime && slime.isAlive()) {
                return slime;
            }
        }
        return null;
    }

    // A saddled slime's item is called a Racing Slime
    @Override
    public Component getName(ItemStack stack) {
        return getSlimeData(stack).racing() ? Component.translatable("item.slimewrestling.racing_slime") : super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        SlimeData data = getSlimeData(stack);
        builder.accept(label("color", Component.translatable("color.minecraft." + data.color().getName()).withColor(data.color().getTextColor())));
        builder.accept(label("heritage", data.heritage().getDisplayName().withStyle(ChatFormatting.WHITE)));

        builder.accept(Component.translatable("tooltip.slimewrestling.stats").withStyle(ChatFormatting.GRAY));
        for (SlimeStat stat : SlimeStat.values()) {
            builder.accept(stat(stat, data.stats().get(stat)));
        }

        if (data.racing()) {
            builder.accept(Component.translatable("tooltip.slimewrestling.racing").withStyle(ChatFormatting.GOLD));
        }
        if (isDeployed(stack)) {
            builder.accept(Component.translatable("tooltip.slimewrestling.deployed").withStyle(ChatFormatting.GREEN));
            builder.accept(Component.translatable("tooltip.slimewrestling.recall").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            builder.accept(Component.translatable("tooltip.slimewrestling.deploy").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /**
     * Builds a "Name: value" tooltip line
     *
     * @param key   the line's key, under tooltip.slimewrestling
     * @param value the value to show after the name
     * @return the tooltip line
     */
    private static Component label(String key, Component value) {
        return Component.translatable("tooltip.slimewrestling." + key, value).withStyle(ChatFormatting.GRAY);
    }

    /**
     * Builds an indented tooltip line for one stat, like "Size: 5/10"
     *
     * @param stat  the stat
     * @param value the stat's value
     * @return the tooltip line
     */
    private static Component stat(SlimeStat stat, int value) {
        Component shown = Component.translatable("tooltip.slimewrestling.stat_value", value, SlimeStats.MAX).withStyle(ChatFormatting.WHITE);
        return Component.translatable("tooltip.slimewrestling.stat", stat.getDisplayName(), shown).withStyle(ChatFormatting.GRAY);
    }
}
