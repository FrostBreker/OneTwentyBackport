package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockDoublePlant.EnumBlockHalf;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.EnumPlantType;
import net.minecraftforge.common.ForgeHooks;

import javax.annotation.Nullable;
import java.util.Random;

/** Grows out of a pitcher pod: one block tall up to age 2, two from age 3, and ripe at age 4. */
public class BlockPitcherCrop extends BlockBush implements IGrowable {
    public static final int MAX_AGE = 4;
    private static final int TALL_AGE = 3;
    public static final PropertyInteger AGE = PropertyInteger.create("age", 0, MAX_AGE);
    private static final AxisAlignedBB BULB = box(5, -1, 11, 3);
    private static final AxisAlignedBB BASE = box(3, -1, 13, 5);
    private static final AxisAlignedBB YOUNG_LEAVES = box(3, -1, 13, 14);
    private static final AxisAlignedBB LOWER = box(3, -1, 13, 16);
    private static final AxisAlignedBB UPPER_BUD = box(3, 0, 13, 11);
    private static final AxisAlignedBB UPPER_RIPE = box(3, 0, 13, 15);

    public BlockPitcherCrop() {
        this.setRegistryName(OneTwentyMod.id("pitcher_crop"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".pitcher_crop");
        this.setCreativeTab(null);
        this.setSoundType(SoundType.PLANT);
        this.disableStats();
        this.setDefaultState(this.blockState.getBaseState().withProperty(BlockPitcherPlant.HALF, EnumBlockHalf.LOWER).withProperty(AGE, 0));
    }

    private static AxisAlignedBB box(double from, double bottom, double to, double top) {
        return new AxisAlignedBB(from / 16.0D, bottom / 16.0D, from / 16.0D, to / 16.0D, top / 16.0D, to / 16.0D);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BlockPitcherPlant.HALF, AGE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(BlockPitcherPlant.HALF, (meta & 8) != 0 ? EnumBlockHalf.UPPER : EnumBlockHalf.LOWER)
                .withProperty(AGE, Math.min(meta & 7, MAX_AGE));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(AGE) | (isUpper(state) ? 8 : 0);
    }

    private static boolean isUpper(IBlockState state) {
        return state.getValue(BlockPitcherPlant.HALF) == EnumBlockHalf.UPPER;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        int age = state.getValue(AGE);
        if (isUpper(state)) {
            return age == MAX_AGE ? UPPER_RIPE : UPPER_BUD;
        }
        return age == 0 ? BULB : age == 1 ? YOUNG_LEAVES : LOWER;
    }

    @Nullable
    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return isUpper(state) ? NULL_AABB : state.getValue(AGE) == 0 ? BULB : BASE;
    }

    @Override
    public EnumPlantType getPlantType(IBlockAccess world, BlockPos pos) {
        return EnumPlantType.Crop;
    }

    @Override
    protected boolean canSustainBush(IBlockState state) {
        return state.getBlock() == Blocks.FARMLAND;
    }

    @Override
    public boolean canBlockStay(World world, BlockPos pos, IBlockState state) {
        if (isUpper(state)) {
            return this.isHalf(world, pos.down(), EnumBlockHalf.LOWER);
        }
        return this.canSustainBush(world.getBlockState(pos.down())) && hasLight(world, pos)
                && (state.getValue(AGE) < TALL_AGE || this.isHalf(world, pos.up(), EnumBlockHalf.UPPER));
    }

    private boolean isHalf(World world, BlockPos pos, EnumBlockHalf half) {
        IBlockState state = world.getBlockState(pos);
        return state.getBlock() == this && state.getValue(BlockPitcherPlant.HALF) == half;
    }

    private static boolean hasLight(World world, BlockPos pos) {
        return world.getLight(pos) >= 8 || world.canSeeSky(pos);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        super.updateTick(world, pos, state, random);
        if (isUpper(state) || !world.isAreaLoaded(pos, 1) || world.getBlockState(pos).getBlock() != this || !this.canGrowAt(world, pos, state)) {
            return;
        }
        if (ForgeHooks.onCropsGrowPre(world, pos, state, random.nextInt((int) (25.0F / GrowthSpeed.of(this, world, pos)) + 1) == 0)) {
            this.growAt(world, pos, state);
            ForgeHooks.onCropsGrowPost(world, pos, state, world.getBlockState(pos));
        }
    }

    private void growAt(World world, BlockPos pos, IBlockState state) {
        IBlockState grown = state.withProperty(AGE, state.getValue(AGE) + 1);
        // The upper half first, so that the lower one never stands without it.
        if (grown.getValue(AGE) >= TALL_AGE) {
            world.setBlockState(pos.up(), grown.withProperty(BlockPitcherPlant.HALF, EnumBlockHalf.UPPER), 2);
        }
        world.setBlockState(pos, grown, 2);
    }

    private boolean canGrowAt(World world, BlockPos pos, IBlockState state) {
        if (state.getValue(AGE) >= MAX_AGE || !hasLight(world, pos)) {
            return false;
        }
        IBlockState above = world.getBlockState(pos.up());
        return state.getValue(AGE) + 1 < TALL_AGE || above.getBlock().isAir(above, world, pos.up()) || above.getBlock() == this;
    }

    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        BlockPos lower = isUpper(state) ? pos.down() : pos;
        return this.isHalf(world, lower, EnumBlockHalf.LOWER) && this.canGrowAt(world, lower, world.getBlockState(lower));
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos pos, IBlockState state) {
        BlockPos lower = isUpper(state) ? pos.down() : pos;
        this.growAt(world, lower, world.getBlockState(lower));
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return isUpper(state) ? Items.AIR : state.getValue(AGE) == MAX_AGE ? Item.getItemFromBlock(ModBlocks.PITCHER_PLANT) : ModItems.PITCHER_POD;
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
        return new ItemStack(ModItems.PITCHER_POD);
    }

    /** Opens the growth formula of the crops of the game: water, neighbours and rows. */
    private abstract static class GrowthSpeed extends BlockCrops {
        static float of(Block block, World world, BlockPos pos) {
            return getGrowthChance(block, world, pos);
        }
    }
}
