package fr.frostbreker.onetwenty.objects.blocks.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.vibrations.VibrationListener;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class CalibratedSculkSensorBlock extends SculkSensorBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    public CalibratedSculkSensorBlock(BlockBehaviour.Properties properties) {
        super(properties, 16);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state != null ? state.setValue(FACING, context.getHorizontalDirection()) : null;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return direction != state.getValue(FACING) ? super.getSignal(state, level, pos, direction) : 0;
    }

    public int getInputSignal(Level level, BlockPos pos, BlockState state) {
        Direction back = state.getValue(FACING).getOpposite();
        return level.getSignal(pos.relative(back), back);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> GameEventListener getListener(ServerLevel level, T blockEntity) {
        if (blockEntity instanceof SculkSensorBlockEntity sensor) {
            VibrationListener baseListener = sensor.getListener();
            return new GameEventListener() {
                @Override
                public net.minecraft.world.level.gameevent.PositionSource getListenerSource() {
                    return baseListener.getListenerSource();
                }

                @Override
                public int getListenerRadius() {
                    return 16;
                }

                @Override
                public boolean handleGameEvent(ServerLevel serverLevel, GameEvent gameEvent, GameEvent.Context context, Vec3 posVec) {
                    BlockPos pos = sensor.getBlockPos();
                    BlockState state = serverLevel.getBlockState(pos);
                    if (state.getBlock() instanceof CalibratedSculkSensorBlock calibrated) {
                        int filterFrequency = calibrated.getInputSignal(serverLevel, pos, state);
                        int eventFrequency = VibrationListener.getGameEventFrequency(gameEvent);
                        if (filterFrequency != 0 && filterFrequency != eventFrequency) {
                            return false;
                        }
                    }
                    return baseListener.handleGameEvent(serverLevel, gameEvent, context, posVec);
                }
            };
        }
        return super.getListener(level, blockEntity);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return super.getTicker(level, state, type);
    }
}
