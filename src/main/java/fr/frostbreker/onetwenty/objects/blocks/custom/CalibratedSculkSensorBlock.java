package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.objects.blocks.CalibratedSculkSensorBlockEntity;
import fr.frostbreker.onetwenty.sculk.Resonance;
import fr.frostbreker.onetwenty.sculk.WildUpdateSculk;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Random;

/**
 * 1.20 calibrated sculk sensor. This version has no sculk sensor to extend: the block listens to the vibrations of the
 * FrostBackport library, which the Wild Update backport sends, and borrows the sounds of that mod.
 */
public class CalibratedSculkSensorBlock extends ContainerBlock implements IWaterLoggable {
    public enum Phase implements IStringSerializable {
        INACTIVE("inactive"),
        ACTIVE("active"),
        COOLDOWN("cooldown");

        private final String name;

        Phase(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }

    public static final EnumProperty<Phase> PHASE = EnumProperty.create("sculk_sensor_phase", Phase.class);
    public static final IntegerProperty POWER = BlockStateProperties.POWER;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final DirectionProperty FACING = HorizontalBlock.FACING;
    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D);
    private static final int ACTIVE_TICKS = 10;
    private static final int COOLDOWN_TICKS = 10;

    public CalibratedSculkSensorBlock(AbstractBlock.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(PHASE, Phase.INACTIVE).setValue(POWER, 0)
                .setValue(WATERLOGGED, false).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(PHASE, POWER, WATERLOGGED, FACING);
    }

    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection())
                .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, IWorld level, BlockPos pos, BlockPos facingPos) {
        if (state.getValue(WATERLOGGED)) {
            level.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, facing, facingState, level, pos, facingPos);
    }

    /** The strength of the redstone signal that enters by the back, which selects the frequency; 0 lets everything in. */
    public static int getBackSignal(World level, BlockPos pos, BlockState state) {
        Direction back = state.getValue(FACING).getOpposite();
        return level.getSignal(pos.relative(back), back);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, IBlockReader level, BlockPos pos, Direction direction) {
        return direction != state.getValue(FACING) ? state.getValue(POWER) : 0;
    }

    @Override
    public int getDirectSignal(BlockState state, IBlockReader level, BlockPos pos, Direction direction) {
        return direction == Direction.UP ? this.getSignal(state, level, pos, direction) : 0;
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, World level, BlockPos pos) {
        TileEntity sensor = level.getBlockEntity(pos);
        return sensor instanceof CalibratedSculkSensorBlockEntity && state.getValue(PHASE) == Phase.ACTIVE
                ? ((CalibratedSculkSensorBlockEntity) sensor).getLastVibrationFrequency() : 0;
    }

    public void activate(World level, BlockPos pos, BlockState state, int power, int frequency, @Nullable Entity cause) {
        level.setBlock(pos, state.setValue(PHASE, Phase.ACTIVE).setValue(POWER, power), 3);
        level.getBlockTicks().scheduleTick(pos, this, ACTIVE_TICKS);
        this.updateNeighbours(level, pos);
        if (level instanceof ServerWorld) {
            Resonance.resonate((ServerWorld) level, pos, frequency, cause);
            WildUpdateSculk.click((ServerWorld) level, pos, cause);
        }
        playSound(level, pos, state, "block.sculk_sensor.clicking");
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (state.getValue(PHASE) == Phase.ACTIVE) {
            level.setBlock(pos, state.setValue(PHASE, Phase.COOLDOWN).setValue(POWER, 0), 3);
            level.getBlockTicks().scheduleTick(pos, this, COOLDOWN_TICKS);
            this.updateNeighbours(level, pos);
        } else if (state.getValue(PHASE) == Phase.COOLDOWN) {
            level.setBlock(pos, state.setValue(PHASE, Phase.INACTIVE), 3);
            playSound(level, pos, state, "block.sculk_sensor.clicking_stop");
        }
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && state.getValue(PHASE) == Phase.ACTIVE) {
            this.updateNeighbours(level, pos);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    private void updateNeighbours(World level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.below(), this);
    }

    private static void playSound(World level, BlockPos pos, BlockState state, String name) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("wildupdate", name));
        if (sound != null && !state.getValue(WATERLOGGED)) {
            level.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, level.random.nextFloat() * 0.2F + 0.8F);
        }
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
    public TileEntity newBlockEntity(IBlockReader level) {
        return new CalibratedSculkSensorBlockEntity();
    }
}
