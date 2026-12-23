package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.objects.blocks.CalibratedSculkSensorBlockEntity;
import fr.frostbreker.onetwenty.objects.blocks.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.gameevent.GameEvent;

import javax.annotation.Nullable;

public class CalibratedSculkSensorBlock extends SculkSensorBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final int RANGE = 16;
    private static final int ACTIVE_TICKS = 10;
    private static final int COOLDOWN_TICKS = 10;

    public CalibratedSculkSensorBlock(BlockBehaviour.Properties properties) {
        super(properties, RANGE);
        this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state != null ? state.setValue(FACING, context.getHorizontalDirection()) : null;
    }

    /** The strength of the redstone signal that enters by the back, which selects the frequency; 0 lets everything in. */
    public static int getBackSignal(Level level, BlockPos pos, BlockState state) {
        Direction back = state.getValue(FACING).getOpposite();
        return level.getSignal(pos.relative(back), back);
    }

    /** Schedules the end of the activation first: the longer delay of the vanilla sensor is then ignored. */
    public static void shortenActivation(Level level, BlockPos pos, BlockState state) {
        if (canActivate(state)) {
            level.scheduleTick(pos, state.getBlock(), ACTIVE_TICKS);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (getPhase(state) == SculkSensorPhase.ACTIVE) {
            level.scheduleTick(pos, this, COOLDOWN_TICKS);
        }
        super.tick(state, level, pos, random);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        BlockEntity sensor = level.getBlockEntity(pos);
        if (sensor instanceof CalibratedSculkSensorBlockEntity && ((CalibratedSculkSensorBlockEntity) sensor).accepts(level, GameEvent.STEP)) {
            shortenActivation(level, pos, state);
            super.stepOn(level, pos, state, entity);
        }
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return direction != state.getValue(FACING) ? super.getSignal(state, level, pos, direction) : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return direction == Direction.UP ? state.getSignal(level, pos, direction) : 0;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CalibratedSculkSensorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.CALIBRATED_SCULK_SENSOR.get(),
                (tickLevel, pos, tickState, sensor) -> sensor.getListener().tick(tickLevel));
    }
}
