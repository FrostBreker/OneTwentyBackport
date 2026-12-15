package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.EntitySniffer;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import java.util.Random;

/**
 * Vanilla 1.20 sniffer egg: three hatch stages (not cracked, slightly cracked, very cracked).
 * Each stage lasts a third of the hatch time (24000 ticks, or 12000 ticks on moss) plus up to 300 ticks.
 * After the last stage the egg breaks and a baby sniffer appears.
 */
public class BlockSnifferEgg extends Block {
    public static final PropertyInteger HATCH = PropertyInteger.create("hatch", 0, 2);
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.0625, 0.0, 0.125, 0.9375, 1.0, 0.875);
    private static final int REGULAR_HATCH_TIME = 24000;
    private static final int BOOSTED_HATCH_TIME = 12000;
    private static final int RANDOM_HATCH_OFFSET = 300;

    public BlockSnifferEgg() {
        super(Material.DRAGON_EGG);
        this.setRegistryName(OneTwentyMod.id("sniffer_egg"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".sniffer_egg");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(0.5F);
        this.setSoundType(SoundType.STONE);
        this.setDefaultState(this.blockState.getBaseState().withProperty(HATCH, 0));
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, HATCH); }
    @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(HATCH, Math.min(meta, 2)); }
    @Override public int getMetaFromState(IBlockState state) { return state.getValue(HATCH); }

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) { return AABB; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }

    /** The block below speeds up hatching when it is moss (Caves & Cliffs backport, if installed). */
    private static boolean hatchBoost(World world, BlockPos pos) {
        Block below = world.getBlockState(pos.down()).getBlock();
        return below.getRegistryName() != null && "moss_block".equals(below.getRegistryName().getPath());
    }

    private static int hatchDelay(World world, BlockPos pos) {
        int time = hatchBoost(world, pos) ? BOOSTED_HATCH_TIME : REGULAR_HATCH_TIME;
        return time / 3 + world.rand.nextInt(RANDOM_HATCH_OFFSET);
    }

    @Override
    public void onBlockAdded(World world, BlockPos pos, IBlockState state) {
        super.onBlockAdded(world, pos, state);
        if (!world.isRemote) {
            world.scheduleUpdate(pos, this, hatchDelay(world, pos));
        }
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote) return;
        int hatch = state.getValue(HATCH);
        if (hatch < 2) {
            world.playSound(null, pos, SoundEvents.BLOCK_STONE_HIT, SoundCategory.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
            world.setBlockState(pos, state.withProperty(HATCH, hatch + 1), 2);
            world.scheduleUpdate(pos, this, hatchDelay(world, pos));
            return;
        }
        world.playSound(null, pos, fr.frostbreker.onetwenty.init.ModSounds.SNIFFER_EGG_CRACK, SoundCategory.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
        world.destroyBlock(pos, false);
        EntitySniffer sniffer = new EntitySniffer(world);
        sniffer.setGrowingAge(-24000);
        sniffer.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
        world.spawnEntity(sniffer);
    }
}
