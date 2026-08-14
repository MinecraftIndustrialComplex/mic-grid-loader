package com.minecraftindustrialcomplex.mic_grid_loader;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;

public class GridLoaderPartialModels {
    public static final PartialModel CORE_ACTIVE = block("electric_chunk_loader/core_active");

    public static final PartialModel CORE_INACTIVE = block("electric_chunk_loader/core_inactive");

    public static final PartialModel CORE_ATTACHED_ACTIVE = block("electric_chunk_loader/core_attached_active");

    public static final PartialModel CORE_ATTACHED_INACTIVE = block("electric_chunk_loader/core_attached_inactive");

    private static PartialModel block(String path) {
        return PartialModel.of(MicGridLoader.asResource("block/" + path));
    }

    public static void register() {
    }
}
