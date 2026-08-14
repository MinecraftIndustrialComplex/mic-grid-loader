package com.minecraftindustrialcomplex.mic_grid_loader.registry;

import com.minecraftindustrialcomplex.mic_grid_loader.MicGridLoader;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class GridLoaderCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MicGridLoader.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.mic_grid_loader.main"))
            .withTabsBefore(ResourceLocation.fromNamespaceAndPath("create_power_loader", "main"))
            .icon(() -> new ItemStack(GridLoaderBlocks.ELECTRIC_CHUNK_LOADER.get()))
            .displayItems((params, output) -> {
                output.accept(new ItemStack(GridLoaderBlocks.ELECTRIC_CHUNK_LOADER), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
            })
            .build());

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
