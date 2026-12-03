package site.scalarstudios.slimewrestling.item;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.slimewrestling.SlimeWrestling;
import site.scalarstudios.slimewrestling.slime.Heritage;
import site.scalarstudios.slimewrestling.slime.SlimeStat;

public class SlimeWrestlingItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SlimeWrestling.MODID);

    // Wrestling Slime, a slime kept in the inventory (one per stack, since each holds its own stats)
    public static final DeferredItem<WrestlingSlimeItem> WRESTLING_SLIME = ITEMS.registerItem("wrestling_slime", WrestlingSlimeItem::new, () -> new Item.Properties().stacksTo(1));

    // Heritage Souls, dropped by Slimes, Magma Cubes and Sulfur Cubes, each deciding the heritage of a slime made with it
    public static final DeferredItem<HeritageSoulItem> SLIME_SOUL = ITEMS.registerItem("slime_soul", properties -> new HeritageSoulItem(Heritage.SLIME, properties));
    public static final DeferredItem<HeritageSoulItem> MAGMA_SOUL = ITEMS.registerItem("magma_soul", properties -> new HeritageSoulItem(Heritage.MAGMA_CUBE, properties));
    public static final DeferredItem<HeritageSoulItem> SULFUR_SOUL = ITEMS.registerItem("sulfur_soul", properties -> new HeritageSoulItem(Heritage.SULFUR_CUBE, properties));

    // Jellies, fed to a slime to move a point from one stat to another. Each stat is raised by one Jelly and lowered by
    // another, going around in a loop, so any spread of stats can be reached
    public static final DeferredItem<StatJellyItem> HEAVY_JELLY = jelly("heavy_jelly", SlimeStat.SIZE, SlimeStat.SPEED);
    public static final DeferredItem<StatJellyItem> FIZZY_JELLY = jelly("fizzy_jelly", SlimeStat.SPEED, SlimeStat.VITALITY);
    public static final DeferredItem<StatJellyItem> HEARTY_JELLY = jelly("hearty_jelly", SlimeStat.VITALITY, SlimeStat.BOUNCE);
    public static final DeferredItem<StatJellyItem> SPRINGY_JELLY = jelly("springy_jelly", SlimeStat.BOUNCE, SlimeStat.ATTACK);
    public static final DeferredItem<StatJellyItem> SHARP_JELLY = jelly("sharp_jelly", SlimeStat.ATTACK, SlimeStat.SIZE);

    // A second set of Jellies that skips one stat around the same loop, so every stat can be raised two ways and lowered
    // two ways, and no two Jellies trade between the same pair of stats
    public static final DeferredItem<StatJellyItem> PUFFY_JELLY = jelly("puffy_jelly", SlimeStat.SIZE, SlimeStat.VITALITY);
    public static final DeferredItem<StatJellyItem> MELLOW_JELLY = jelly("mellow_jelly", SlimeStat.VITALITY, SlimeStat.ATTACK);
    public static final DeferredItem<StatJellyItem> ROCKY_JELLY = jelly("rocky_jelly", SlimeStat.ATTACK, SlimeStat.SPEED);
    public static final DeferredItem<StatJellyItem> SLICK_JELLY = jelly("slick_jelly", SlimeStat.SPEED, SlimeStat.BOUNCE);
    public static final DeferredItem<StatJellyItem> AIRY_JELLY = jelly("airy_jelly", SlimeStat.BOUNCE, SlimeStat.SIZE);

    // Saddle Jelly, turns a Wrestling Slime into a Racing Slime
    public static final DeferredItem<SaddleJellyItem> SADDLE_JELLY = ITEMS.registerItem("saddle_jelly", SaddleJellyItem::new);

    // Love Jelly, makes two slimes of the same color breed
    public static final DeferredItem<LoveJellyItem> LOVE_JELLY = ITEMS.registerItem("love_jelly", LoveJellyItem::new);

    // Slime Linker, turns a bred slime into a Wrestling Slime item
    public static final DeferredItem<SlimeLinkerItem> SLIME_LINKER = ITEMS.registerItem("slime_linker", SlimeLinkerItem::new);

    // Slime Lens, shows a slime's stats while looking at it
    public static final DeferredItem<SlimeLensItem> SLIME_LENS = ITEMS.registerItem("slime_lens", SlimeLensItem::new, () -> new Item.Properties().stacksTo(1));

    private static DeferredItem<StatJellyItem> jelly(String name, SlimeStat up, SlimeStat down) {
        return ITEMS.registerItem(name, properties -> new StatJellyItem(up, down, properties));
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
