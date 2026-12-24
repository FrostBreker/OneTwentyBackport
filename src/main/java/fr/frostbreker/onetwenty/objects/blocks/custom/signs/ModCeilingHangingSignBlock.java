package fr.frostbreker.onetwenty.objects.blocks.custom.signs;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import fr.frostbreker.onetwenty.objects.blocks.ModHangingSignBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.Map;

public class ModCeilingHangingSignBlock extends SignBlock {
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

    public ModCeilingHangingSignBlock(BlockBehaviour.Properties properties, WoodType woodType) {
        super(properties, woodType);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(ROTATION, 0)
                .setValue(ATTACHED, false)
                .setValue(WATERLOGGED, false));
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN, SupportType.CENTER);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        FluidState fluidState = level.getFluidState(context.getClickedPos());
        BlockPos abovePos = context.getClickedPos().above();
        BlockState aboveState = level.getBlockState(abovePos);
        boolean isHangingAbove = aboveState.getBlock() instanceof ModCeilingHangingSignBlock
                || aboveState.getBlock() instanceof ModWallHangingSignBlock;
        Direction direction = Direction.fromYRot(context.getRotation());
        boolean attached = !Block.isFaceFull(aboveState.getCollisionShape(level, abovePos), Direction.DOWN) || context.isSecondaryUseActive();
        if (isHangingAbove && !context.isSecondaryUseActive()) {
            // Below a sign that looks the same way the chains hang straight.
            int above = aboveState.hasProperty(ROTATION) ? aboveState.getValue(ROTATION) : aboveState.getValue(ModWallHangingSignBlock.FACING).get2DDataValue() * 4;
            attached &= above % 4 != 0 || Direction.from2DDataValue(above / 4).getAxis() != direction.getAxis();
        }
        int rotation = attached ? Mth.floor((180.0F + context.getRotation()) * 16.0F / 360.0F + 0.5D) & 15 : direction.getOpposite().get2DDataValue() * 4;
        return this.defaultBlockState()
                .setValue(ATTACHED, attached)
                .setValue(ROTATION, rotation)
                .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = AABBS.get(state.getValue(ROTATION));
        return shape == null ? SHAPE_DEFAULT : shape;
    }

    /** Another hanging sign can hang here. */
    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return this.getShape(state, level, pos, CollisionContext.empty());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ROTATION, ATTACHED, WATERLOGGED);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ModHangingSignBlockEntity(pos, state);
    }
}
