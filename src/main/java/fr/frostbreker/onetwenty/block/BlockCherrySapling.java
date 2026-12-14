package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.worldgen.WorldGenCherryTree;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockCherrySapling extends BlockBush implements IGrowable {
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.1, 0.0, 0.1, 0.9, 0.8, 0.9);

    public BlockCherrySapling() {
        this.setRegistryName(OneTwentyMod.id("cherry_sapling"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".cherry_sapling");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setSoundType(SoundType.PLANT);
    }

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) { return AABB; }

    @Override
    public void updateTick(World worldIn, BlockPos pos, IBlockState state, Random rand) {
        super.updateTick(worldIn, pos, state, rand);
        if (!worldIn.isRemote && worldIn.getLightFromNeighbors(pos.up()) >= 9 && rand.nextInt(7) == 0) {
            grow(worldIn, rand, pos, state);
        }
    }

    @Override public boolean canGrow(World worldIn, BlockPos pos, IBlockState state, boolean isClient) { return true; }
    @Override public boolean canUseBonemeal(World worldIn, Random rand, BlockPos pos, IBlockState state) { return rand.nextFloat() < 0.45F; }

    @Override
    public void grow(World worldIn, Random rand, BlockPos pos, IBlockState state) {
        worldIn.setBlockState(pos, Blocks.AIR.getDefaultState(), 4);
        if (!new WorldGenCherryTree().generate(worldIn, rand, pos)) {
            worldIn.setBlockState(pos, state, 4);
        }
    }
}
