package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.PlantType;

import java.util.Random;

/** 1.20 pitcher crop: one block tall up to age 2, two blocks tall from age 3, and still a crop once ripe at age 4. */
public class PitcherCropBlock extends DoublePlantBlock implements BonemealableBlock {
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

    public PitcherCropBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HALF, DoubleBlockHalf.LOWER).setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(AGE));
    }

    @Override
    public BlockBehaviour.OffsetType getOffsetType() {
        return BlockBehaviour.OffsetType.NONE;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int age = state.getValue(AGE);
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return age == MAX_AGE ? UPPER_RIPE : UPPER_BUD;
        }
        return age == 0 ? BULB : age == 1 ? YOUNG_LEAVES : LOWER;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            return super.getCollisionShape(state, level, pos, context);
        }
        return state.getValue(AGE) == 0 ? BULB : BASE;
    }

    @Override
    public PlantType getPlantType(BlockGetter level, BlockPos pos) {
        return PlantType.CROP;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.FARMLAND);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState();
    }

    /** The upper half only appears when the crop grows, never when it is planted. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return false;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.PITCHER_POD.get());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return state.canSurvive(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!super.canSurvive(state, level, pos)) {
            return false;
        }
        return state.getValue(HALF) == DoubleBlockHalf.UPPER || hasLight(level, pos)
                && (state.getValue(AGE) < TALL_AGE || isHalf(level.getBlockState(pos.above()), DoubleBlockHalf.UPPER));
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof Ravager && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
            level.destroyBlock(pos, true, entity);
        }
        super.entityInside(state, level, pos, entity);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER && state.getValue(AGE) < MAX_AGE;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, Random random) {
        if (random.nextInt((int) (25.0F / GrowthSpeed.of(this, level, pos)) + 1) == 0) {
            this.grow(level, pos, state);
        }
    }

    private void grow(ServerLevel level, BlockPos pos, BlockState state) {
        if (!this.canGrow(level, pos, state)) {
            return;
        }
        BlockState grown = state.setValue(AGE, state.getValue(AGE) + 1);
        level.setBlock(pos, grown, 2);
        if (grown.getValue(AGE) >= TALL_AGE) {
            level.setBlock(pos.above(), grown.setValue(HALF, DoubleBlockHalf.UPPER), 3);
        }
    }

    private boolean canGrow(LevelReader level, BlockPos pos, BlockState state) {
        if (state.getValue(AGE) >= MAX_AGE || !hasLight(level, pos)) {
            return false;
        }
        BlockState above = level.getBlockState(pos.above());
        return state.getValue(AGE) + 1 < TALL_AGE || above.isAir() || above.is(this);
    }

    private static boolean hasLight(LevelReader level, BlockPos pos) {
        return level.getRawBrightness(pos, 0) >= 8 || level.canSeeSky(pos);
    }

    private boolean isHalf(BlockState state, DoubleBlockHalf half) {
        return state.is(this) && state.getValue(HALF) == half;
    }

    /** Bone meal works on both halves: the lower one always decides. */
    private BlockPos lowerHalf(BlockGetter level, BlockPos pos, BlockState state) {
        return isHalf(state, DoubleBlockHalf.LOWER) ? pos : pos.below();
    }

    @Override
    public boolean isValidBonemealTarget(BlockGetter level, BlockPos pos, BlockState state, boolean isClient) {
        BlockPos lower = lowerHalf(level, pos, state);
        BlockState lowerState = level.getBlockState(lower);
        return level instanceof LevelReader && isHalf(lowerState, DoubleBlockHalf.LOWER) && this.canGrow((LevelReader) level, lower, lowerState);
    }

    @Override
    public boolean isBonemealSuccess(Level level, Random random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, Random random, BlockPos pos, BlockState state) {
        BlockPos lower = lowerHalf(level, pos, state);
        BlockState lowerState = level.getBlockState(lower);
        if (isHalf(lowerState, DoubleBlockHalf.LOWER)) {
            this.grow(level, lower, lowerState);
        }
    }

    /** Opens the protected growth formula of the vanilla crops: hydration, neighbours and rows. */
    private abstract static class GrowthSpeed extends CropBlock {
        private GrowthSpeed(BlockBehaviour.Properties properties) {
            super(properties);
        }

        static float of(Block block, BlockGetter level, BlockPos pos) {
            return getGrowthSpeed(block, level, pos);
        }
    }
}
