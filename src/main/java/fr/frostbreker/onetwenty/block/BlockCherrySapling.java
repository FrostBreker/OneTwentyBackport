package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import fr.frostbreker.onetwenty.worldgen.WorldGenCherryTree;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.event.terraingen.TerrainGen;

import java.util.Random;

public class BlockCherrySapling extends BlockBush implements IGrowable {
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.1, 0.0, 0.1, 0.9, 0.8, 0.9);

    public BlockCherrySapling() {
        this.setRegistryName(OneTwentyMod.id("cherry_sapling"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".cherry_sapling");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setSoundType(ModSoundTypes.CHERRY_SAPLING);
        this.setDefaultState(this.blockState.getBaseState().withProperty(BlockSapling.STAGE, 0));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BlockSapling.STAGE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(BlockSapling.STAGE, meta & 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BlockSapling.STAGE);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return AABB;
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        super.updateTick(world, pos, state, random);
        if (!world.isRemote && world.isAreaLoaded(pos, 1) && world.getBlockState(pos).getBlock() == this
                && world.getLightFromNeighbors(pos.up()) >= 9 && random.nextInt(7) == 0) {
            this.grow(world, random, pos, state);
        }
    }

    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos pos, IBlockState state) {
        return random.nextFloat() < 0.45F;
    }

    @Override
    public void grow(World world, Random random, BlockPos pos, IBlockState state) {
        if (state.getValue(BlockSapling.STAGE) == 0) {
            world.setBlockState(pos, state.withProperty(BlockSapling.STAGE, 1), 4);
        } else if (TerrainGen.saplingGrowTree(world, random, pos)) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 4);
            if (!new WorldGenCherryTree(true).generate(world, random, pos)) {
                world.setBlockState(pos, state, 4);
            }
        }
    }
}
