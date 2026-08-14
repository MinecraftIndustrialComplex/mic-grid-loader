package com.minecraftindustrialcomplex.mic_grid_loader.registry;

import com.minecraftindustrialcomplex.mic_grid_loader.MicGridLoader;
import com.minecraftindustrialcomplex.mic_grid_loader.content.ElectricChunkLoaderBlockEntity;
import com.minecraftindustrialcomplex.mic_grid_loader.content.ElectricChunkLoaderRenderer;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

public class GridLoaderBlockEntities {
    private static final CreateRegistrate REGISTRATE = MicGridLoader.getRegistrate();

    public static final BlockEntityEntry<ElectricChunkLoaderBlockEntity> ELECTRIC_CHUNK_LOADER = REGISTRATE
            .blockEntity("electric_chunk_loader", ElectricChunkLoaderBlockEntity::new)
            .validBlocks(GridLoaderBlocks.ELECTRIC_CHUNK_LOADER)
            .renderer(() -> ElectricChunkLoaderRenderer::new)
            .register();

    public static void register() {
    }
}
