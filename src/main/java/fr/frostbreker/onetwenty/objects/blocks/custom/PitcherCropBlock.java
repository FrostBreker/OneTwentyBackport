package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import java.util.Random;
import net.minecraft.world.IBlockReader;
import net.minecraft.util.IItemProvider;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.state.IntegerProperty;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;

public class PitcherCropBlock extends CropsBlock {
    public static final int MAX_AGE = 4;
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 4);
    private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{
            Block.box(5.0D, 0.0D, 5.0D, 11.0D, 4.0D, 11.0D),
            Block.box(4.0D, 0.0D, 4.0D, 12.0D, 8.0D, 12.0D),
            Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D),
            Block.box(3.0D, 0.0D, 3.0D, 13.0D, 16.0D, 13.0D),
            Block.box(3.0D, 0.0D, 3.0D, 13.0D, 16.0D, 13.0D)
    };

    public PitcherCropBlock(AbstractBlock.Properties properties) {
        super(properties);
    }

    @Override
    public IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return SHAPE_BY_AGE[this.getAge(state)];
    }

    @Override
    protected IItemProvider getBaseSeedId() {
        return ModItems.PITCHER_POD.get();
    }

    @Override
    public void growCrops(World level, BlockPos pos, BlockState state) {
        int nextAge = Math.min(MAX_AGE, this.getAge(state) + 1);
        if (nextAge == MAX_AGE && level.getBlockState(pos.above()).isAir()) {
            level.setBlock(pos, ModBlocks.PITCHER_PLANT.get().defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER), 2);
            level.setBlock(pos.above(), ModBlocks.PITCHER_PLANT.get().defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), 2);
        } else {
            level.setBlock(pos, this.getStateForAge(Math.min(nextAge, MAX_AGE - 1)), 2);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        // Vanilla PitcherCropBlock: chance 1 / (25 / growthSpeed + 1) per random tick, needs light 8
        float speed = getGrowthSpeed(this, level, pos);
        if (level.getRawBrightness(pos, 0) >= 8 && random.nextInt((int) (25.0F / speed) + 1) == 0) {
            this.growCrops(level, pos, state);
        }
    }

    @Override
    protected int getBonemealAgeIncrease(World level) {
        return 1;
    }
}
