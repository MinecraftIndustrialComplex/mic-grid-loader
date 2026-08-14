package com.minecraftindustrialcomplex.mic_grid_loader.config;

import com.minecraftindustrialcomplex.mic_grid_loader.MicGridLoader;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

@EventBusSubscriber(modid = MicGridLoader.MODID)
public class GridLoaderConfigs {

    private static CGridLoader config;

    public static CGridLoader get() {
        return config;
    }

    public static void register(ModContainer container) {
        Pair<CGridLoader, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(builder -> {
            CGridLoader c = new CGridLoader();
            c.registerAll(builder);
            return c;
        });

        config = specPair.getLeft();
        config.specification = specPair.getRight();
        container.registerConfig(ModConfig.Type.COMMON, config.specification, MicGridLoader.MODID + ".toml");
    }

    @SubscribeEvent
    public static void onLoad(ModConfigEvent.Loading event) {
        if (config.specification == event.getConfig().getSpec())
            config.onLoad();
    }

    @SubscribeEvent
    public static void onReload(ModConfigEvent.Reloading event) {
        if (config.specification == event.getConfig().getSpec())
            config.onReload();
    }
}
