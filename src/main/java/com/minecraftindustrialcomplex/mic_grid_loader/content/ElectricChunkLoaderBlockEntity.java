package com.minecraftindustrialcomplex.mic_grid_loader.content;

import com.hlysine.create_power_loader.compat.SableCompat;
import com.hlysine.create_power_loader.content.ChunkLoadManager;
import com.hlysine.create_power_loader.content.ChunkLoader;
import com.hlysine.create_power_loader.content.LoaderMode;
import com.hlysine.create_power_loader.content.LoaderType;
import com.hlysine.create_power_loader.content.trains.CPLGlobalStation;
import com.minecraftindustrialcomplex.mic_grid_loader.config.CElectricLoader;
import com.minecraftindustrialcomplex.mic_grid_loader.config.GridLoaderConfigs;
import com.minecraftindustrialcomplex.mic_grid_loader.util.Lang;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.patryk3211.powergrid.electricity.base.ElectricBlockEntity;
import org.patryk3211.powergrid.electricity.base.ThermalBehaviour;
import org.patryk3211.powergrid.electricity.sim.ElectricWire;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.hlysine.create_power_loader.content.ChunkLoadManager.LoadedChunkPos;
import static com.hlysine.create_power_loader.content.ChunkLoadManager.unforceAllChunks;
import static com.minecraftindustrialcomplex.mic_grid_loader.content.ElectricChunkLoaderBlock.ATTACHED;
import static com.minecraftindustrialcomplex.mic_grid_loader.content.ElectricChunkLoaderBlock.FACING;

public class ElectricChunkLoaderBlockEntity extends ElectricBlockEntity implements ChunkLoader, IHaveGoggleInformation {

    private static final float HYSTERESIS = 0.95f;
    private static final float OVERLOAD_FACTOR = 1.25f;
    private static final float THERMAL_MASS = 5.0f;

    protected BlockPos lastBlockPos;
    protected boolean lastEnabled;
    protected int lastSize;
    protected int chunkUpdateCooldown;
    protected int chunkUnloadCooldown;
    protected Set<LoadedChunkPos> forcedChunks = new HashSet<>();
    @Nullable
    private StationBlockEntity attachedStation = null;
    public boolean isLoaderActive = false;
    private boolean deferredEdgePoint = false;

    private ElectricWire wire;
    protected boolean powerSatisfied = false;
    protected int currentSize = 0;
    protected float syncedPower = 0;
    private boolean stationAttachmentRegistered = false;

    public ElectricChunkLoaderBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    @Override
    public LoaderType getLoaderType() {
        return LoaderType.BRASS;
    }

    protected CElectricLoader config() {
        return GridLoaderConfigs.get().loader;
    }

    @Override
    public @Nullable ThermalBehaviour specifyThermalBehaviour() {
        // May run from the super constructor before configs load (ponder from the title
        // screen).
        float maxLoadPower;
        var configs = GridLoaderConfigs.get();
        if (configs != null && configs.specification.isLoaded()) {
            int maxSize = configs.loader.maxSize.get();
            maxLoadPower = configs.loader.powerPerChunk.getF() * maxSize * maxSize;
        } else {
            maxLoadPower = 100 * 5 * 5;
        }
        var behaviour = ThermalBehaviour.forMaxPower(this, THERMAL_MASS, maxLoadPower * OVERLOAD_FACTOR);
        if (behaviour != null) {
            // Burn out without the default explosion: just break the block.
            behaviour.behaviourFlags(ThermalBehaviour.OVERHEAT_PARTICLES)
                    .overheatCallback(() -> {
                        if (level != null && !level.isClientSide())
                            level.destroyBlock(worldPosition, false);
                    });
        }
        return behaviour;
    }

    @Override
    public void buildCircuit(CircuitBuilder builder) {
        builder.setTerminalCount(2);
        wire = builder.connect(resistance(), builder.terminalNode(0), builder.terminalNode(1));
    }

    @Override
    public float resistance() {
        return config().resistance.getF();
    }

    @Override
    public void electricalTick() {
        applyPower(wire);
    }

    public float sizeThreshold(int size) {
        return config().powerPerChunk.getF() * size * size;
    }

    public float currentPower() {
        return wire == null ? 0 : (float) Math.abs(wire.power());
    }

    protected int computeSize(float power) {
        int maxSize = config().maxSize.get();
        int size = 0;
        for (int i = 1; i <= maxSize; i++) {
            float threshold = sizeThreshold(i);
            if (i <= currentSize)
                threshold *= HYSTERESIS;
            if (power < threshold)
                break;
            size = i;
        }
        return size;
    }

    public int getCurrentSize() {
        return currentSize;
    }

    public int getLoadingSize() {
        return Math.max(1, currentSize);
    }

    @Override
    public @NotNull Set<LoadedChunkPos> getForcedChunks() {
        return forcedChunks;
    }

    @Override
    public LoaderMode getLoaderMode() {
        return LoaderMode.STATIC;
    }

    @Override
    public @Nullable Pair<ResourceLocation, BlockPos> getLocation() {
        return Pair.of(getLevel().dimension().location(), getBlockPos());
    }

    public void updateAttachedStation(StationBlockEntity be) {
        if (attachedStation != null) {
            removeStationAttachment();
        } else {
            removeFromManager();
        }
        attachedStation = be;
        if (attachedStation != null) {
            if (shouldRegisterStationAttachment())
                addStationAttachment();
            else
                removeStationAttachment(); // scrub attachment persisted by the station
        } else {
            if (level != null && !level.isClientSide())
                addToManager();
        }
    }

    private boolean shouldRegisterStationAttachment() {
        return !config().stationRequiresPower.get() || powerSatisfied;
    }

    private void addStationAttachment() {
        if (attachedStation == null)
            return;
        if (attachedStation.getStation() instanceof CPLGlobalStation station) {
            station.getLoader().addAttachment(getLoaderType(), getBlockPos());
            stationAttachmentRegistered = true;
        } else {
            deferredEdgePoint = true;
        }
    }

    private void removeStationAttachment() {
        deferredEdgePoint = false;
        if (attachedStation != null && attachedStation.getStation() instanceof CPLGlobalStation station) {
            station.getLoader().removeAttachment(getBlockPos());
        }
        stationAttachmentRegistered = false;
    }

    public StationBlockEntity getAttachedStation() {
        return attachedStation;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (getLevel() != null && getBlockState().getValue(ATTACHED)) {
            BlockEntity be = getLevel()
                    .getBlockEntity(getBlockPos().relative(getBlockState().getValue(FACING).getOpposite()));
            if (!(be instanceof StationBlockEntity sbe))
                return;
            updateAttachedStation(sbe);
        } else {
            if (!level.isClientSide())
                addToManager();
        }
    }

    public void reclaimChunks(Set<LoadedChunkPos> forcedChunks) {
        this.forcedChunks.addAll(forcedChunks);
    }

    @Override
    public void tick() {
        super.tick();

        boolean server = (!level.isClientSide || isVirtual()) && (level instanceof ServerLevel);

        if (!server) {
            spawnParticles();
        }

        if (server) {
            float power = currentPower();
            int newSize = computeSize(power);
            boolean wasSatisfied = powerSatisfied;
            if (newSize != currentSize) {
                currentSize = newSize;
                syncedPower = power;
                notifyUpdate();
            }
            powerSatisfied = currentSize > 0;
            if (wasSatisfied != powerSatisfied) {
                if (attachedStation != null && config().stationRequiresPower.get()) {
                    if (powerSatisfied && !stationAttachmentRegistered) {
                        addStationAttachment();
                    } else if (!powerSatisfied && stationAttachmentRegistered) {
                        removeStationAttachment();
                    }
                }
            }
        }

        if (server && chunkUpdateCooldown-- <= 0) {
            chunkUpdateCooldown = config().chunkUpdateInterval.get();
            float power = currentPower();
            if (Math.abs(power - syncedPower) > Math.max(1, sizeThreshold(1) * 0.05f)) {
                syncedPower = power;
                notifyUpdate();
            }
            if (needsUpdate()) {
                setChanged();
                updateForcedChunks();
            }
        }

        if (server) {
            if (deferredEdgePoint && attachedStation != null && shouldRegisterStationAttachment()) {
                if (attachedStation.getStation() instanceof CPLGlobalStation station) {
                    station.getLoader().addAttachment(getLoaderType(), getBlockPos());
                    stationAttachmentRegistered = true;
                    deferredEdgePoint = false;
                }
            }
            boolean wasLoaderActive = isLoaderActive;
            isLoaderActive = stationAttachmentRegistered &&
                    attachedStation != null &&
                    attachedStation.getStation() != null &&
                    attachedStation.getStation().getPresentTrain() != null;
            if (wasLoaderActive != isLoaderActive) {
                notifyUpdate();
            }
        }
    }

    private boolean needsUpdate() {
        if (lastBlockPos == null)
            return true;
        return !lastBlockPos.equals(getProjectedBlockPos()) || lastEnabled != canLoadChunks()
                || lastSize != getLoadingSize() || chunkUnloadCooldown > 0;
    }

    private void forceArea(int size) {
        int range;
        List<ChunkLoadManager.DimensionalBlockPos> centers = new ArrayList<>();
        ResourceLocation dimension = getLevel().dimension().location();
        if (size % 2 == 1) {
            range = (size + 1) / 2;
            centers.add(new ChunkLoadManager.DimensionalBlockPos(dimension, getBlockPos()));
        } else {
            range = size / 2;
            for (int dx = 0; dx <= 1; dx++)
                for (int dz = 0; dz <= 1; dz++)
                    centers.add(new ChunkLoadManager.DimensionalBlockPos(dimension,
                            getBlockPos().offset(dx * 16, 0, dz * 16)));
        }
        ChunkLoadManager.updateForcedChunks((ServerLevel) level, centers, getBlockPos(), range, forcedChunks);
    }

    protected void updateForcedChunks() {
        boolean resetStates = true;
        if (canLoadChunks()) {
            forceArea(getLoadingSize());
        } else if (chunkUnloadCooldown >= config().unloadGracePeriod.get()) {
            unforceAllChunks(level.getServer(), getBlockPos(), forcedChunks);
        } else {
            chunkUnloadCooldown += config().chunkUpdateInterval.get();
            resetStates = false;
        }
        if (resetStates) {
            chunkUnloadCooldown = 0;
            lastBlockPos = getProjectedBlockPos();
            lastEnabled = canLoadChunks();
            lastSize = getLoadingSize();
        }
    }

    public boolean canLoadChunks() {
        if (!GridLoaderConfigs.get().specification.isLoaded())
            return powerSatisfied;
        return powerSatisfied && config().enableStatic.get();
    }

    @Override
    public void destroy() {
        super.destroy();
        boolean server = (!level.isClientSide || isVirtual()) && (level instanceof ServerLevel);
        if (server)
            unforceAllChunks(level.getServer(), getBlockPos(), forcedChunks);
        updateAttachedStation(null);
        removeFromManager();
    }

    @Override
    public void remove() {
        super.remove();
        boolean server = (!level.isClientSide || isVirtual()) && (level instanceof ServerLevel);
        if (server)
            unforceAllChunks(level.getServer(), getBlockPos(), forcedChunks);
        updateAttachedStation(null);
        removeFromManager();
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        isLoaderActive = compound.getBoolean("CoreActive");
        powerSatisfied = compound.getBoolean("PowerSatisfied");
        currentSize = compound.getInt("LoadingSize");
        syncedPower = compound.getFloat("PowerDraw");
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putBoolean("CoreActive", isLoaderActive);
        compound.putBoolean("PowerSatisfied", powerSatisfied);
        compound.putInt("LoadingSize", currentSize);
        compound.putFloat("PowerDraw", syncedPower);
        super.write(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        Lang.translate("gui.goggles.loader_stats")
                .forGoggles(tooltip);
        Lang.translate("gui.goggles.power_draw", Lang.number(syncedPower).component())
                .style(ChatFormatting.GRAY)
                .forGoggles(tooltip);
        if (currentSize > 0) {
            Lang.translate("gui.goggles.radius", currentSize, currentSize)
                    .style(ChatFormatting.AQUA)
                    .forGoggles(tooltip);
        } else {
            Lang.translate("gui.goggles.insufficient", Lang.number(sizeThreshold(1)).component())
                    .style(ChatFormatting.GOLD)
                    .forGoggles(tooltip);
        }
        if (currentSize < config().maxSize.get()) {
            Lang.translate("gui.goggles.next_radius", Lang.number(sizeThreshold(currentSize + 1)).component())
                    .style(ChatFormatting.DARK_GRAY)
                    .forGoggles(tooltip);
        }
        return true;
    }

    protected void spawnParticles() {
        if (level == null)
            return;
        if (!canLoadChunks())
            return;

        RandomSource r = level.getRandom();

        Vec3 c = VecHelper.getCenterOf(worldPosition);

        if (r.nextInt(4) != 0)
            return;

        double speed = .0625f;
        Vec3 normal = Vec3.atLowerCornerOf(getBlockState().getValue(FACING).getNormal());
        Vec3 v2 = c.add(VecHelper.offsetRandomly(Vec3.ZERO, r, .5f)
                .multiply(1, 1, 1)
                .normalize()
                .scale((.25f) + r.nextDouble() * .125f))
                .add(normal.scale(0.5f));

        Vec3 motion = normal.scale(speed);
        level.addParticle(ParticleTypes.PORTAL, v2.x, v2.y, v2.z, motion.x, motion.y, motion.z);
    }

    protected BlockPos getProjectedBlockPos() {
        return SableCompat.projectOutOfSubLevel(getLevel(), getBlockPos());
    }
}
