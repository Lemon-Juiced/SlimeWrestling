package site.scalarstudios.slimewrestling.item;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.slimewrestling.SlimeWrestling;

public class SlimeWrestlingItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SlimeWrestling.MODID);

    // Wrestling Slime, a slime kept in the inventory (one per stack, since each holds its own stats)
    public static final DeferredItem<WrestlingSlimeItem> WRESTLING_SLIME = ITEMS.registerItem("wrestling_slime", WrestlingSlimeItem::new, () -> new Item.Properties().stacksTo(1));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
