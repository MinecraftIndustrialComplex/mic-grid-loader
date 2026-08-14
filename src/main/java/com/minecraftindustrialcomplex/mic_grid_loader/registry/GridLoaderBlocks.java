package com.minecraftindustrialcomplex.mic_grid_loader.registry;

import com.minecraftindustrialcomplex.mic_grid_loader.MicGridLoader;
import com.minecraftindustrialcomplex.mic_grid_loader.content.ElectricChunkLoaderBlock;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.MapColor;

public class GridLoaderBlocks {
    private static final CreateRegistrate REGISTRATE = MicGridLoader.getRegistrate();

    public static final BlockEntry<ElectricChunkLoaderBlock> ELECTRIC_CHUNK_LOADER = REGISTRATE
            .block("electric_chunk_loader", ElectricChunkLoaderBlock::new)
            .initialProperties(() -> Blocks.BEACON)
            .properties(p -> p
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
                    .isRedstoneConductor((state, getter, pos) -> false)
                    .noOcclusion()
                    .lightLevel((state) -> 6)
            )
            .item()
            .build()
            .register();

    public static void register() {
    }
}
