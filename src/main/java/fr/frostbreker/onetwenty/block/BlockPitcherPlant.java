package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockDoublePlant.EnumBlockHalf;
import net.minecraft.block.SoundType;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** The grown pitcher plant, two blocks tall. Value 8 is the upper half. */
public class BlockPitcherPlant extends BlockBush {
    public static final PropertyEnum<EnumBlockHalf> HALF = PropertyEnum.create("half", EnumBlockHalf.class);

    public BlockPitcherPlant() {
        this.setRegistryName(OneTwentyMod.id("pitcher_plant"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".pitcher_plant");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setSoundType(SoundType.PLANT);
        this.setDefaultState(this.blockState.getBaseState().withProperty(HALF, EnumBlockHalf.LOWER));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, HALF);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(HALF, (meta & 8) != 0 ? EnumBlockHalf.UPPER : EnumBlockHalf.LOWER);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(HALF) == EnumBlockHalf.UPPER ? 8 : 0;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return FULL_BLOCK_AABB;
    }

    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        return super.canPlaceBlockAt(world, pos) && world.isAirBlock(pos.up()) && pos.getY() < world.getHeight() - 1;
    }

    @Override
    public void onBlockPlacedBy(World world, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        world.setBlockState(pos.up(), this.getDefaultState().withProperty(HALF, EnumBlockHalf.UPPER), 3);
    }

    /** The block is not yet in the world when the game asks whether it can be placed. */
    @Override
    public boolean canBlockStay(World world, BlockPos pos, IBlockState state) {
        if (world.getBlockState(pos).getBlock() != this) {
            return super.canBlockStay(world, pos, state);
        }
        if (state.getValue(HALF) == EnumBlockHalf.UPPER) {
            return isHalf(world, pos.down(), EnumBlockHalf.LOWER);
        }
        return super.canBlockStay(world, pos, state) && isHalf(world, pos.up(), EnumBlockHalf.UPPER);
    }

    private boolean isHalf(World world, BlockPos pos, EnumBlockHalf half) {
        IBlockState state = world.getBlockState(pos);
        return state.getBlock() == this && state.getValue(HALF) == half;
    }

    /** The upper half appears one step after the lower one: it does not break in between. */
    @Override
    public void onBlockAdded(World world, BlockPos pos, IBlockState state) {
    }

    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, net.minecraft.block.Block block, BlockPos from) {
        if (from.equals(pos.up()) || from.equals(pos.down())) {
            this.checkAndDropBlock(world, pos, state);
        }
    }

    @Override
    public void onBlockHarvested(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (player.capabilities.isCreativeMode && state.getValue(HALF) == EnumBlockHalf.UPPER && isHalf(world, pos.down(), EnumBlockHalf.LOWER)) {
            world.setBlockState(pos.down(), Blocks.AIR.getDefaultState(), 35);
        }
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return state.getValue(HALF) == EnumBlockHalf.UPPER ? Items.AIR : super.getItemDropped(state, random, fortune);
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }
}
