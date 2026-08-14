package com.minecraftindustrialcomplex.mic_grid_loader.ponder;

import com.minecraftindustrialcomplex.mic_grid_loader.MicGridLoader;
import com.minecraftindustrialcomplex.mic_grid_loader.registry.GridLoaderBlocks;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import org.patryk3211.powergrid.electricity.base.ElectricBehaviour;

public class GridLoaderPonders implements PonderPlugin {

    private static final ResourceLocation ELECTRIC_DEVICES =
            ResourceLocation.fromNamespaceAndPath("powergrid", "electric_devices");

    @Override
    public String getModId() {
        return MicGridLoader.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        PonderSceneRegistrationHelper<ItemProviderEntry<?, ?>> HELPER = helper.withKeyFunction(RegistryEntry::getId);

        HELPER.forComponents(GridLoaderBlocks.ELECTRIC_CHUNK_LOADER)
                .addStoryBoard("electric_chunk_loader", ElectricChunkLoaderScenes::basicUsage, ELECTRIC_DEVICES);
    }

    @Override
    public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
        PonderTagRegistrationHelper<RegistryEntry<?, ?>> HELPER = helper.withKeyFunction(RegistryEntry::getId);

        HELPER.addToTag(ELECTRIC_DEVICES)
                .add(GridLoaderBlocks.ELECTRIC_CHUNK_LOADER);
    }

    @Override
    public void onPonderLevelRestore(PonderLevel ponderLevel) {
        for (var be : ponderLevel.getBlockEntities()) {
            var electric = BlockEntityBehaviour.get(be, ElectricBehaviour.TYPE);
            if (electric != null)
                electric.unpause();
        }
    }
}
