package fr.frostbreker.onetwenty.objects.blocks.custom.signs;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import fr.frostbreker.onetwenty.objects.blocks.ModHangingSignBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.util.BlockVoxelShape;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.block.WoodType;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.Map;

public class ModCeilingHangingSignBlock extends AbstractSignBlock {
    public static final IntegerProperty ROTATION = BlockStateProperties.ROTATION_16;
    public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;

    private static final VoxelShape PLANK_NORTH_SOUTH = Block.box(1.0D, 0.0D, 7.0D, 15.0D, 10.0D, 9.0D);
    private static final VoxelShape PLANK_EAST_WEST = Block.box(7.0D, 0.0D, 1.0D, 9.0D, 10.0D, 15.0D);
    private static final VoxelShape SHAPE_DEFAULT = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 16.0D, 13.0D);
    private static final Map<Integer, VoxelShape> AABBS = Maps.newHashMap(ImmutableMap.of(
            0, PLANK_NORTH_SOUTH,
            4, PLANK_EAST_WEST,
            8, PLANK_NORTH_SOUTH,
            12, PLANK_EAST_WEST
    ));

    public ModCeilingHangingSignBlock(AbstractBlock.Properties properties, WoodType woodType) {
        super(properties, woodType);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(ROTATION, 0)
                .setValue(ATTACHED, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN, BlockVoxelShape.CENTER);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        IWorldReader level = context.getLevel();
        FluidState fluidState = level.getFluidState(context.getClickedPos());
        BlockPos abovePos = context.getClickedPos().above();
        BlockState aboveState = level.getBlockState(abovePos);
        boolean isHangingAbove = aboveState.getBlock() instanceof ModCeilingHangingSignBlock
                || aboveState.getBlock() instanceof ModWallHangingSignBlock;
        boolean attached = !aboveState.isFaceSturdy(level, abovePos, Direction.DOWN, BlockVoxelShape.FULL) || context.isSecondaryUseActive();
        int rotation;
        if (isHangingAbove && !context.isSecondaryUseActive()) {
            if (aboveState.hasProperty(ModWallHangingSignBlock.FACING)) {
                Direction dir = aboveState.getValue(ModWallHangingSignBlock.FACING);
                rotation = dir.get2DDataValue() * 4;
            } else {
                rotation = aboveState.getValue(ROTATION);
            }
        } else {
            rotation = MathHelper.floor((double) ((180.0F + context.getRotation()) * 16.0F / 360.0F) + 0.5D) & 15;
            if (!attached) {
                rotation = (rotation + 2) / 4 * 4 & 15;
            }
        }
        return this.defaultBlockState()
                .setValue(ATTACHED, attached)
                .setValue(ROTATION, rotation)
                .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        VoxelShape shape = AABBS.get(state.getValue(ROTATION));
        return shape == null ? SHAPE_DEFAULT : shape;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, IWorld level, BlockPos currentPos, BlockPos facingPos) {
        return facing == Direction.UP && !this.canSurvive(state, level, currentPos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(ROTATION, rotation.rotate(state.getValue(ROTATION), 16));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(ROTATION, mirror.mirror(state.getValue(ROTATION), 16));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ROTATION, ATTACHED, WATERLOGGED);
    }

    @Override
    public TileEntity newBlockEntity(net.minecraft.world.IBlockReader level) {
        return new ModHangingSignBlockEntity();
    }
}
