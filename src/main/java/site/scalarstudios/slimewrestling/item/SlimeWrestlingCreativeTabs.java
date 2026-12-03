package site.scalarstudios.slimewrestling.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import site.scalarstudios.slimewrestling.SlimeWrestling;
import site.scalarstudios.slimewrestling.item.component.SlimeWrestlingComponents;
import site.scalarstudios.slimewrestling.slime.Heritage;
import site.scalarstudios.slimewrestling.slime.SlimeData;

public class SlimeWrestlingCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SlimeWrestling.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SLIME_WRESTLING_TAB = CREATIVE_MODE_TABS.register("slime_wrestling", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.slimewrestling"))
            .icon(() -> new ItemStack(SlimeWrestlingItems.WRESTLING_SLIME.get()))
            .build());

    public static void registerTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == SLIME_WRESTLING_TAB.get()) {
            // One Wrestling Slime of each heritage, with the default color and stats
            for (Heritage heritage : Heritage.values()) {
                ItemStack stack = new ItemStack(SlimeWrestlingItems.WRESTLING_SLIME.get());
                stack.set(SlimeWrestlingComponents.SLIME_DATA.get(), SlimeData.DEFAULT.withHeritage(heritage));
                event.accept(stack);
            }
            event.accept(SlimeWrestlingItems.SLIME_SOUL.get());
            event.accept(SlimeWrestlingItems.MAGMA_SOUL.get());
            event.accept(SlimeWrestlingItems.SULFUR_SOUL.get());
            event.accept(SlimeWrestlingItems.HEAVY_JELLY.get());
            event.accept(SlimeWrestlingItems.FIZZY_JELLY.get());
            event.accept(SlimeWrestlingItems.HEARTY_JELLY.get());
            event.accept(SlimeWrestlingItems.SPRINGY_JELLY.get());
            event.accept(SlimeWrestlingItems.SHARP_JELLY.get());
            event.accept(SlimeWrestlingItems.PUFFY_JELLY.get());
            event.accept(SlimeWrestlingItems.MELLOW_JELLY.get());
            event.accept(SlimeWrestlingItems.ROCKY_JELLY.get());
            event.accept(SlimeWrestlingItems.SLICK_JELLY.get());
            event.accept(SlimeWrestlingItems.AIRY_JELLY.get());
            event.accept(SlimeWrestlingItems.SADDLE_JELLY.get());
            event.accept(SlimeWrestlingItems.LOVE_JELLY.get());
            event.accept(SlimeWrestlingItems.SLIME_LINKER.get());
            event.accept(SlimeWrestlingItems.SLIME_LENS.get());
        }
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
