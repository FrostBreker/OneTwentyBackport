package fr.frostbreker.onetwenty.objects.blocks.custom.signs;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import fr.frostbreker.onetwenty.objects.blocks.ModHangingSignBlockEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.WoodType;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockVoxelShape;
import net.minecraft.util.Direction;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;

import javax.annotation.Nullable;
import java.util.Map;

public class ModWallHangingSignBlock extends AbstractSignBlock {
    public static final DirectionProperty FACING = HorizontalBlock.FACING;

    private static final VoxelShape PLANK_NORTH_SOUTH = Block.box(0.0D, 14.0D, 6.0D, 16.0D, 16.0D, 10.0D);
    private static final VoxelShape PLANK_EAST_WEST = Block.box(6.0D, 14.0D, 0.0D, 10.0D, 16.0D, 16.0D);
    private static final VoxelShape SHAPE_NORTH_SOUTH = VoxelShapes.or(PLANK_NORTH_SOUTH, Block.box(1.0D, 0.0D, 7.0D, 15.0D, 10.0D, 9.0D));
    private static final VoxelShape SHAPE_EAST_WEST = VoxelShapes.or(PLANK_EAST_WEST, Block.box(7.0D, 0.0D, 1.0D, 9.0D, 10.0D, 15.0D));
    private static final Map<Direction, VoxelShape> AABBS = Maps.newEnumMap(ImmutableMap.of(
            Direction.NORTH, SHAPE_NORTH_SOUTH,
            Direction.SOUTH, SHAPE_NORTH_SOUTH,
            Direction.EAST, SHAPE_EAST_WEST,
            Direction.WEST, SHAPE_EAST_WEST
    ));

    public ModWallHangingSignBlock(AbstractBlock.Properties properties, WoodType woodType) {
        super(properties, woodType);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return AABBS.get(state.getValue(FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? PLANK_EAST_WEST : PLANK_NORTH_SOUTH;
    }

    public boolean canPlace(BlockState state, IWorldReader level, BlockPos pos) {
        Direction cw = state.getValue(FACING).getClockWise();
        Direction ccw = state.getValue(FACING).getCounterClockWise();
        return this.canAttachTo(level, state, pos.relative(cw), ccw)
                || this.canAttachTo(level, state, pos.relative(ccw), cw);
    }

    public boolean canAttachTo(IWorldReader level, BlockState state, BlockPos pos, Direction direction) {
        BlockState neighbor = level.getBlockState(pos);
        if (neighbor.getBlock() instanceof ModWallHangingSignBlock) {
            return neighbor.getValue(FACING).getAxis().test(state.getValue(FACING));
        }
        return neighbor.isFaceSturdy(level, pos, direction, BlockVoxelShape.FULL);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        BlockState state = this.defaultBlockState();
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        IWorldReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();

        for (Direction dir : context.getNearestLookingDirections()) {
            if (dir.getAxis().isHorizontal() && !dir.getAxis().test(context.getClickedFace())) {
                Direction opposite = dir.getOpposite();
                state = state.setValue(FACING, opposite);
                if (state.canSurvive(level, pos) && this.canPlace(state, level, pos)) {
                    return state.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
                }
            }
        }
        return null;
    }

    /** Another hanging sign can hang here. */
    @Override
    public VoxelShape getBlockSupportShape(BlockState state, IBlockReader level, BlockPos pos) {
        return this.getShape(state, level, pos, ISelectionContext.empty());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, IWorld level, BlockPos currentPos, BlockPos facingPos) {
        return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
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
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    public TileEntity newBlockEntity(net.minecraft.world.IBlockReader level) {
        return new ModHangingSignBlockEntity();
    }
}
