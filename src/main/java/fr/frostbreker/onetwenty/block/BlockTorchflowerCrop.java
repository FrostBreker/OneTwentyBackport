package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** Two ages, then the crop becomes the torchflower itself. */
public class BlockTorchflowerCrop extends BlockCrops {
    private static final int GROWN = 2;
    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, GROWN - 1);
    private static final AxisAlignedBB[] SHAPES = {new AxisAlignedBB(0.3125, 0.0, 0.3125, 0.6875, 0.375, 0.6875),
            new AxisAlignedBB(0.3125, 0.0, 0.3125, 0.6875, 0.625, 0.6875)};

    public BlockTorchflowerCrop() {
        this.setRegistryName(OneTwentyMod.id("torchflower_crop"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".torchflower_crop");
    }

    @Override
    protected PropertyInteger getAgeProperty() {
        return AGE;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, AGE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(AGE, meta & 1);
    }

    @Override
    public int getMaxAge() {
        return GROWN;
    }

    @Override
    public IBlockState withAge(int age) {
        return age >= GROWN ? ModBlocks.TORCHFLOWER.getDefaultState() : super.withAge(age);
    }

    @Override
    protected int getBonemealAgeIncrease(World world) {
        return 1;
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (random.nextInt(3) != 0) {
            super.updateTick(world, pos, state, random);
        } else {
            this.checkAndDropBlock(world, pos, state);
        }
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return SHAPES[state.getValue(AGE)];
    }

    @Override
    protected Item getSeed() {
        return ModItems.TORCHFLOWER_SEEDS;
    }

    @Override
    protected Item getCrop() {
        return Item.getItemFromBlock(ModBlocks.TORCHFLOWER);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        drops.add(new ItemStack(ModItems.TORCHFLOWER_SEEDS));
    }
}
