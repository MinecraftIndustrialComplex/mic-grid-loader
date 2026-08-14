package com.minecraftindustrialcomplex.mic_grid_loader.config;

import net.createmod.catnip.config.ConfigBase;

public class CGridLoader extends ConfigBase {
    public final CElectricLoader loader = nested(0, CElectricLoader::new, Comments.loader);

    @Override
    public String getName() {
        return "gridloader";
    }

    private static class Comments {
        static String loader = "Configure the Electric Chunk Loader";
    }
}
