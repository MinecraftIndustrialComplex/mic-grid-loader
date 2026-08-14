package com.minecraftindustrialcomplex.mic_grid_loader;

import com.minecraftindustrialcomplex.mic_grid_loader.ponder.GridLoaderPonders;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@Mod(value = MicGridLoader.MODID, dist = Dist.CLIENT)
public class MicGridLoaderClient {
    public MicGridLoaderClient(IEventBus modBus) {
        GridLoaderPartialModels.register();
        modBus.addListener(MicGridLoaderClient::init);
    }

    public static void init(final FMLClientSetupEvent event) {
        PonderIndex.addPlugin(new GridLoaderPonders());
    }
}
