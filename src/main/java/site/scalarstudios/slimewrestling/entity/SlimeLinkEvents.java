package site.scalarstudios.slimewrestling.entity;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import site.scalarstudios.slimewrestling.item.WrestlingSlimeItem;
import site.scalarstudios.slimewrestling.item.component.SlimeWrestlingComponents;

/**
 * Keeps deployed slimes tied to their items. A slime can only be out while its owner is online and its item is in their
 * inventory, so whenever that stops being true the slime is recalled into its item first:
 * - The owner logs out or dies
 * - The item is dropped
 * - The item is put into a container (chest, shulker box, another player's inventory...)
 * That way a deployed slime is never lost or out twice, and slimes that aren't deployed can be stored and traded freely.
 */
public class SlimeLinkEvents {
    public static void register() {
        // Logging out (this also runs for every player when the server shuts down) or dying recalls everything
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> WrestlingSlimeItem.recallAll(event.getEntity()));
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent event) -> {
            if (event.getEntity() instanceof Player player && !player.level().isClientSide()) {
                WrestlingSlimeItem.recallAll(player);
            }
        });

        // A player's slimes are all recalled when they leave, so any item still marked as deployed when they join is stale
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            Player player = event.getEntity();
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                player.getInventory().getItem(i).remove(SlimeWrestlingComponents.DEPLOYED_SLIME.get());
            }
        });

        // Dropping the item recalls its slime into the dropped item
        NeoForge.EVENT_BUS.addListener((ItemTossEvent event) -> {
            MinecraftServer server = event.getEntity().level().getServer();
            if (server != null) {
                WrestlingSlimeItem.recallInto(server, event.getEntity().getItem());
            }
        });

        // Moving the item into a container recalls its slime into it. Only the open container's own slots are checked,
        // not the player's inventory, and only while something other than the inventory is open
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post event) -> {
            Player player = event.getEntity();
            MinecraftServer server = player.level().getServer();
            if (server == null || player.containerMenu == player.inventoryMenu) {
                return;
            }
            for (Slot slot : player.containerMenu.slots) {
                if (slot.container != player.getInventory()) {
                    ItemStack stack = slot.getItem();
                    if (stack.getItem() instanceof WrestlingSlimeItem && WrestlingSlimeItem.isDeployed(stack)) {
                        WrestlingSlimeItem.recallInto(server, stack);
                        slot.setChanged();
                    }
                }
            }
        });
    }
}
