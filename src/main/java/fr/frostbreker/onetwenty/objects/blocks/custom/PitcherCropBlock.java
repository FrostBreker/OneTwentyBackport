package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.RavagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.IGrowable;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.state.IntegerProperty;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraftforge.common.PlantType;

import java.util.Random;

/** 1.20 pitcher crop: one block tall up to age 2, two blocks tall from age 3, and still a crop once ripe at age 4. */
public class PitcherCropBlock extends DoublePlantBlock implements IGrowable {
    public static final int MAX_AGE = 4;
    /** From this age on the crop also fills the block above. */
    private static final int TALL_AGE = 3;
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, MAX_AGE);

    private static final VoxelShape BULB = Block.box(5.0D, -1.0D, 5.0D, 11.0D, 3.0D, 11.0D);
    private static final VoxelShape BASE = Block.box(3.0D, -1.0D, 3.0D, 13.0D, 5.0D, 13.0D);
    private static final VoxelShape YOUNG_LEAVES = Block.box(3.0D, -1.0D, 3.0D, 13.0D, 14.0D, 13.0D);
    private static final VoxelShape LOWER = Block.box(3.0D, -1.0D, 3.0D, 13.0D, 16.0D, 13.0D);
    private static final VoxelShape UPPER_BUD = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 11.0D, 13.0D);
    private static final VoxelShape UPPER_RIPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 15.0D, 13.0D);

    public PitcherCropBlock(AbstractBlock.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HALF, DoubleBlockHalf.LOWER).setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(AGE));
    }

    @Override
    public AbstractBlock.OffsetType getOffsetType() {
        return AbstractBlock.OffsetType.NONE;
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        int age = state.getValue(AGE);
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return age == MAX_AGE ? UPPER_RIPE : UPPER_BUD;
        }
        return age == 0 ? BULB : age == 1 ? YOUNG_LEAVES : LOWER;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return super.getCollisionShape(state, level, pos, context);
        }
        return state.getValue(AGE) == 0 ? BULB : BASE;
    }

    @Override
    public PlantType getPlantType(IBlockReader level, BlockPos pos) {
        return PlantType.CROP;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, IBlockReader level, BlockPos pos) {
        return state.is(Blocks.FARMLAND);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return this.defaultBlockState();
    }

    /** The upper half only appears when the crop grows, never when it is planted. */
    @Override
    public void setPlacedBy(World level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockItemUseContext context) {
        return false;
    }

    @Override
    public ItemStack getCloneItemStack(IBlockReader level, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.PITCHER_POD.get());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, IWorld level, BlockPos pos, BlockPos neighborPos) {
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader level, BlockPos pos) {
        if (!super.canSurvive(state, level, pos)) {
            return false;
        }
        return state.getValue(HALF) == DoubleBlockHalf.UPPER || hasLight(level, pos)
                && (state.getValue(AGE) < TALL_AGE || isHalf(level.getBlockState(pos.above()), DoubleBlockHalf.UPPER));
    }

    @Override
    public void entityInside(BlockState state, World level, BlockPos pos, Entity entity) {
        if (entity instanceof RavagerEntity && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            level.destroyBlock(pos, true, entity);
        }
        super.entityInside(state, level, pos, entity);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER && state.getValue(AGE) < MAX_AGE;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (random.nextInt((int) (25.0F / GrowthSpeed.of(this, level, pos)) + 1) == 0) {
            this.grow(level, pos, state);
        }
    }

    private void grow(ServerWorld level, BlockPos pos, BlockState state) {
        if (!this.canGrow(level, pos, state)) {
            return;
        }
        BlockState grown = state.setValue(AGE, state.getValue(AGE) + 1);
        level.setBlock(pos, grown, 2);
        if (grown.getValue(AGE) >= TALL_AGE) {
            level.setBlock(pos.above(), grown.setValue(HALF, DoubleBlockHalf.UPPER), 3);
        }
    }

    private boolean canGrow(IWorldReader level, BlockPos pos, BlockState state) {
        if (state.getValue(AGE) >= MAX_AGE || !hasLight(level, pos)) {
            return false;
        }
        BlockState above = level.getBlockState(pos.above());
        return state.getValue(AGE) + 1 < TALL_AGE || above.isAir() || above.is(this);
    }

    private static boolean hasLight(IWorldReader level, BlockPos pos) {
        return level.getRawBrightness(pos, 0) >= 8 || level.canSeeSky(pos);
    }

    private boolean isHalf(BlockState state, DoubleBlockHalf half) {
        return state.is(this) && state.getValue(HALF) == half;
    }

    /** Bone meal works on both halves: the lower one always decides. */
    private BlockPos lowerHalf(IBlockReader level, BlockPos pos, BlockState state) {
        return isHalf(state, DoubleBlockHalf.LOWER) ? pos : pos.below();
    }

    @Override
    public boolean isValidBonemealTarget(IBlockReader level, BlockPos pos, BlockState state, boolean isClient) {
        BlockPos lower = lowerHalf(level, pos, state);
        BlockState lowerState = level.getBlockState(lower);
        return level instanceof IWorldReader && isHalf(lowerState, DoubleBlockHalf.LOWER) && this.canGrow((IWorldReader) level, lower, lowerState);
    }

    @Override
    public boolean isBonemealSuccess(World level, Random random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerWorld level, Random random, BlockPos pos, BlockState state) {
        BlockPos lower = lowerHalf(level, pos, state);
        BlockState lowerState = level.getBlockState(lower);
        if (isHalf(lowerState, DoubleBlockHalf.LOWER)) {
            this.grow(level, lower, lowerState);
        }
    }

    /** Opens the protected growth formula of the vanilla crops: hydration, neighbours and rows. */
    private abstract static class GrowthSpeed extends CropsBlock {
        private GrowthSpeed(AbstractBlock.Properties properties) {
            super(properties);
        }

        static float of(Block block, IBlockReader level, BlockPos pos) {
            return getGrowthSpeed(block, level, pos);
        }
    }
}
