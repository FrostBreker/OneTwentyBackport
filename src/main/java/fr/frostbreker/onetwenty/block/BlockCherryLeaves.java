package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.client.CherryParticle;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;

/** Cherry leaves drop petals. Like all leaves since 1.13 they live up to six blocks from a log: the canopy is wide. */
public class BlockCherryLeaves extends BlockLeaves {
    private static final float[] SAPLING_CHANCES = {0.05F, 0.0625F, 0.083333336F, 0.1F};
    private static final float[] STICK_CHANCES = {0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F};
    private static final int MAX_DISTANCE = 6;

    public BlockCherryLeaves() {
        this.setRegistryName(OneTwentyMod.id("cherry_leaves"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".cherry_leaves");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setSoundType(ModSoundTypes.CHERRY_LEAVES);
        this.setDefaultState(this.blockState.getBaseState().withProperty(CHECK_DECAY, false).withProperty(DECAYABLE, false));
        this.leavesFancy = true;
    }

    /** The leaves of a tree, which decay without a log. Those that a player places do not. */
    public IBlockState grown() {
        return this.getDefaultState().withProperty(DECAYABLE, true);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote || !state.getValue(CHECK_DECAY) || !state.getValue(DECAYABLE) || !world.isAreaLoaded(pos, MAX_DISTANCE + 1)) {
            return;
        }
        if (this.nearLog(world, pos)) {
            world.setBlockState(pos, state.withProperty(CHECK_DECAY, false), 4);
        } else {
            this.dropBlockAsItem(world, pos, state, 0);
            world.setBlockToAir(pos);
        }
    }

    private boolean nearLog(World world, BlockPos start) {
        Map<BlockPos, Integer> distances = new HashMap<>();
        Queue<BlockPos> queue = new ArrayDeque<>();
        distances.put(start, 0);
        queue.add(start);
        while (!queue.isEmpty()) {
            BlockPos pos = queue.remove();
            int distance = distances.get(pos) + 1;
            for (EnumFacing side : EnumFacing.values()) {
                BlockPos next = pos.offset(side);
                IBlockState state = world.getBlockState(next);
                if (state.getBlock().canSustainLeaves(state, world, next)) {
                    return true;
                }
                if (distance < MAX_DISTANCE && !distances.containsKey(next) && state.getBlock().isLeaves(state, world, next)) {
                    distances.put(next, distance);
                    queue.add(next);
                }
            }
        }
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(IBlockState state, World world, BlockPos pos, Random random) {
        super.randomDisplayTick(state, world, pos, random);
        if (random.nextInt(10) == 0
                && world.getBlockState(pos.down()).getBlockFaceShape(world, pos.down(), EnumFacing.UP) != BlockFaceShape.SOLID) {
            CherryParticle.spawn(world, pos.getX() + random.nextDouble(), pos.getY() - 0.05D, pos.getZ() + random.nextDouble());
        }
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return Item.getItemFromBlock(ModBlocks.CHERRY_SAPLING);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        if (RANDOM.nextFloat() < SAPLING_CHANCES[Math.min(fortune, SAPLING_CHANCES.length - 1)]) {
            drops.add(new ItemStack(ModBlocks.CHERRY_SAPLING));
        }
        if (RANDOM.nextFloat() < STICK_CHANCES[Math.min(fortune, STICK_CHANCES.length - 1)]) {
            drops.add(new ItemStack(Items.STICK, 1 + RANDOM.nextInt(2)));
        }
    }

    @Override
    protected ItemStack getSilkTouchDrop(IBlockState state) {
        return new ItemStack(this);
    }

    @Nonnull
    @Override
    public List<ItemStack> onSheared(@Nonnull ItemStack item, IBlockAccess world, BlockPos pos, int fortune) {
        return Collections.singletonList(new ItemStack(this));
    }

    @Override
    public BlockPlanks.EnumType getWoodType(int meta) {
        return BlockPlanks.EnumType.OAK;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, CHECK_DECAY, DECAYABLE);
    }

    /** Leaves of worlds from before the decay have the value 0: they stay. */
    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(DECAYABLE, (meta & 1) != 0).withProperty(CHECK_DECAY, (meta & 2) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return (state.getValue(DECAYABLE) ? 1 : 0) | (state.getValue(CHECK_DECAY) ? 2 : 0);
    }

    @Override
    public void getSubBlocks(CreativeTabs tab, NonNullList<ItemStack> items) {
        items.add(new ItemStack(this));
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT_MIPPED;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return true;
    }
}
