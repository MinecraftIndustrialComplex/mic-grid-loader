package com.minecraftindustrialcomplex.mic_grid_loader.content;

import com.minecraftindustrialcomplex.mic_grid_loader.config.GridLoaderConfigs;
import com.minecraftindustrialcomplex.mic_grid_loader.registry.GridLoaderBlockEntities;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import com.simibubi.create.foundation.block.IBE;
import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.jetbrains.annotations.NotNull;
import org.patryk3211.powergrid.electricity.base.ElectricBlock;
import org.patryk3211.powergrid.electricity.deviceconnector.IAcceptConnector;
import org.patryk3211.powergrid.electricity.info.IHaveElectricProperties;
import org.patryk3211.powergrid.electricity.info.Resistance;
import org.patryk3211.powergrid.electricity.info.Voltage;

import javax.annotation.Nullable;
import java.util.List;

public class ElectricChunkLoaderBlock extends ElectricBlock implements IBE<ElectricChunkLoaderBlockEntity>, IAcceptConnector, IHaveElectricProperties {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;

    public ElectricChunkLoaderBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ATTACHED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(FACING).add(ATTACHED));
    }

    @Override
    public float resistance() {
        return GridLoaderConfigs.get().loader.resistance.getF();
    }

    protected boolean shouldAttach(LevelAccessor level, BlockPos pos, BlockState state) {
        return level
                .getBlockState(pos.relative(state.getValue(FACING).getOpposite()))
                .is(AllBlocks.TRACK_STATION.get());
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState()
                .setValue(FACING, context.getNearestLookingDirection().getOpposite());

        for (Direction direction : Iterate.directions) {
            if (context.getLevel().getBlockState(context.getClickedPos().relative(direction)).is(AllBlocks.TRACK_STATION.get())) {
                state = state.setValue(FACING, direction.getOpposite());
                break;
            }
        }

        if (shouldAttach(context.getLevel(), context.getClickedPos(), state)) {
            state = state.setValue(ATTACHED, true);
        }
        return state;
    }

    private void updateBEStation(LevelAccessor level, BlockPos pos, BlockState state) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof ElectricChunkLoaderBlockEntity clbe)) return;
        if (!state.getValue(ATTACHED)) {
            clbe.updateAttachedStation(null);
            return;
        }
        BlockEntity station = level.getBlockEntity(pos.relative(state.getValue(FACING).getOpposite()));
        if (!(station instanceof StationBlockEntity sbe)) return;
        clbe.updateAttachedStation(sbe);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void neighborChanged(@NotNull BlockState state,
                                @NotNull Level level,
                                @NotNull BlockPos pos,
                                @NotNull Block block,
                                @NotNull BlockPos fromPos,
                                boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (level.isClientSide)
            return;
        boolean attached = state.getValue(ATTACHED);
        boolean shouldAttach = shouldAttach(level, pos, state);
        if (attached == shouldAttach)
            return;
        BlockState newState = state.cycle(ATTACHED);
        level.setBlockAndUpdate(pos, newState);
        updateBEStation(level, pos, newState);
    }

    @SuppressWarnings("deprecation")
    @Override
    public @NotNull BlockState updateShape(@NotNull BlockState pState,
                                           @NotNull Direction pDirection,
                                           @NotNull BlockState pNeighborState,
                                           @NotNull LevelAccessor pLevel,
                                           @NotNull BlockPos pCurrentPos,
                                           @NotNull BlockPos pNeighborPos) {
        BlockState state = super.updateShape(pState, pDirection, pNeighborState, pLevel, pCurrentPos, pNeighborPos);
        BlockState newState = state.setValue(ATTACHED, shouldAttach(pLevel, pCurrentPos, state));
        updateBEStation(pLevel, pCurrentPos, newState);
        return newState;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean hasAnalogOutputSignal(@NotNull BlockState pState) {
        return true;
    }

    @SuppressWarnings("deprecation")
    @Override
    public int getAnalogOutputSignal(@NotNull BlockState pState, @NotNull Level pLevel, @NotNull BlockPos pPos) {
        BlockEntity be = pLevel.getBlockEntity(pPos);
        if (be instanceof ElectricChunkLoaderBlockEntity chunkLoader) {
            boolean attached = pState.getValue(ATTACHED);
            return (attached ? chunkLoader.isLoaderActive : chunkLoader.canLoadChunks()) ? 15 : 0;
        }
        return 0;
    }

    @Override
    public void appendProperties(ItemStack stack, Player player, List<Component> tooltip) {
        var config = GridLoaderConfigs.get().loader;
        float resistance = config.resistance.getF();
        float powerPerChunk = config.powerPerChunk.getF();
        Resistance.series(resistance, player, tooltip);
        Voltage.min((float) Math.sqrt(powerPerChunk * resistance), player, tooltip);
    }

    @Override
    public Class<ElectricChunkLoaderBlockEntity> getBlockEntityClass() {
        return ElectricChunkLoaderBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ElectricChunkLoaderBlockEntity> getBlockEntityType() {
        return GridLoaderBlockEntities.ELECTRIC_CHUNK_LOADER.get();
    }
}
