package com.minecraftindustrialcomplex.mic_grid_loader;

import com.minecraftindustrialcomplex.mic_grid_loader.config.GridLoaderConfigs;
import com.minecraftindustrialcomplex.mic_grid_loader.registry.GridLoaderBlockEntities;
import com.minecraftindustrialcomplex.mic_grid_loader.registry.GridLoaderBlocks;
import com.minecraftindustrialcomplex.mic_grid_loader.registry.GridLoaderCreativeTabs;
import com.simibubi.create.foundation.data.CreateRegistrate;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(MicGridLoader.MODID)
public class MicGridLoader {
    public static final String MODID = "mic_grid_loader";

    private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID);

    public MicGridLoader(IEventBus modBus, ModContainer container) {
        REGISTRATE.registerEventListeners(modBus);
        REGISTRATE.setCreativeTab(GridLoaderCreativeTabs.MAIN);

        GridLoaderBlocks.register();
        GridLoaderBlockEntities.register();
        GridLoaderCreativeTabs.register(modBus);

        GridLoaderConfigs.register(container);
    }

    public static CreateRegistrate getRegistrate() {
        return REGISTRATE;
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
