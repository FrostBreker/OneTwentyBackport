package fr.frostbreker.onetwenty.worldgen;

import fr.frostbreker.onetwenty.block.BlockCherryLeaves;
import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The cherry tree of 1.20: a short trunk, one to three curved branches and a wide canopy with hanging leaves. */
public class WorldGenCherryTree extends WorldGenAbstractTree {
    private static final int LEAF_RADIUS = 3;
    private static final int LEAF_HEIGHT = 5;
    private static final float WIDE_BOTTOM_HOLE_CHANCE = 0.25F;
    private static final float CORNER_HOLE_CHANCE = 0.5F;
    private static final float HANGING_CHANCE = 0.16666667F;
    private static final float HANGING_EXTENSION_CHANCE = 0.33333334F;

    public WorldGenCherryTree(boolean notify) {
        super(notify);
    }

    @Override
    public boolean generate(World world, Random random, BlockPos pos) {
        int height = 7 + random.nextInt(2);
        BlockPos ground = pos.down();
        IBlockState soil = world.getBlockState(ground);
        if (pos.getY() < 1 || pos.getY() + height + LEAF_HEIGHT > world.getHeight()
                || !soil.getBlock().canSustainPlant(soil, world, ground, EnumFacing.UP, (BlockSapling) net.minecraft.init.Blocks.SAPLING)
                || !this.hasSpace(world, pos, height)) {
            return false;
        }
        soil.getBlock().onPlantGrow(soil, world, ground, pos);

        int first = height - 1 + between(random, -4, -3);
        int second = height - 1 - 4;
        if (second >= first) {
            second++;
        }
        int branches = 1 + random.nextInt(3);
        int trunk = branches == 3 ? height : branches == 2 ? Math.max(first, second) + 1 : first + 1;
        for (int y = 0; y < trunk; y++) {
            this.placeLog(world, pos.up(y), EnumFacing.Axis.Y);
        }
        List<BlockPos> canopies = new ArrayList<>();
        if (branches == 3) {
            canopies.add(pos.up(trunk));
        }
        EnumFacing direction = EnumFacing.Plane.HORIZONTAL.random(random);
        canopies.add(this.branch(world, random, pos, height, direction, first, first < trunk - 1));
        if (branches >= 2) {
            canopies.add(this.branch(world, random, pos, height, direction.getOpposite(), second, second < trunk - 1));
        }
        for (BlockPos canopy : canopies) {
            this.canopy(world, random, canopy);
        }
        return true;
    }

    private static int between(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    private boolean hasSpace(World world, BlockPos pos, int height) {
        for (int y = 0; y <= height + 1; y++) {
            int radius = y < 1 ? 0 : 1;
            for (BlockPos p : BlockPos.getAllInBoxMutable(pos.add(-radius, y, -radius), pos.add(radius, y, radius))) {
                if (!this.isReplaceable(world, p)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** @return the middle of the canopy at the end of the branch */
    private BlockPos branch(World world, Random random, BlockPos pos, int height, EnumFacing direction, int start, boolean trunkAbove) {
        BlockPos at = pos.up(start);
        int endHeight = height - 1 + between(random, -1, 0);
        boolean longer = trunkAbove || endHeight < start;
        BlockPos end = pos.offset(direction, between(random, 2, 4) + (longer ? 1 : 0)).up(endHeight);
        for (int i = longer ? 2 : 1; i > 0; i--) {
            at = at.offset(direction);
            this.placeLog(world, at, direction.getAxis());
        }
        EnumFacing vertical = end.getY() > at.getY() ? EnumFacing.UP : EnumFacing.DOWN;
        while (!at.equals(end)) {
            int distance = Math.abs(end.getX() - at.getX()) + Math.abs(end.getY() - at.getY()) + Math.abs(end.getZ() - at.getZ());
            boolean climb = random.nextFloat() < (float) Math.abs(end.getY() - at.getY()) / (float) distance;
            at = at.offset(climb ? vertical : direction);
            this.placeLog(world, at, climb ? EnumFacing.Axis.Y : direction.getAxis());
        }
        return end.up();
    }

    private void placeLog(World world, BlockPos pos, EnumFacing.Axis axis) {
        if (this.isReplaceable(world, pos)) {
            this.setBlockAndNotifyAdequately(world, pos, ModBlocks.CHERRY_LOG.getDefaultState().withProperty(BlockRotatedPillar.AXIS, axis));
        }
    }

    private void canopy(World world, Random random, BlockPos center) {
        this.layer(world, random, center, LEAF_RADIUS - 2, LEAF_HEIGHT - 3);
        this.layer(world, random, center, LEAF_RADIUS - 1, LEAF_HEIGHT - 4);
        for (int y = LEAF_HEIGHT - 5; y >= 0; y--) {
            this.layer(world, random, center, LEAF_RADIUS, y);
        }
        this.layerWithHangingLeaves(world, random, center, LEAF_RADIUS, -1);
        this.layerWithHangingLeaves(world, random, center, LEAF_RADIUS - 1, -2);
    }

    private void layer(World world, Random random, BlockPos center, int radius, int y) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (!isHole(random, Math.abs(x), y, Math.abs(z), radius)) {
                    this.placeLeaf(world, center.add(x, y, z));
                }
            }
        }
    }

    private static boolean isHole(Random random, int x, int y, int z, int radius) {
        if (y == -1 && (x == radius || z == radius) && random.nextFloat() < WIDE_BOTTOM_HOLE_CHANCE) {
            return true;
        }
        boolean corner = x == radius && z == radius;
        if (radius > 2) {
            return corner || x + z > radius * 2 - 2 && random.nextFloat() < CORNER_HOLE_CHANCE;
        }
        return corner && random.nextFloat() < CORNER_HOLE_CHANCE;
    }

    private void layerWithHangingLeaves(World world, Random random, BlockPos center, int radius, int y) {
        this.layer(world, random, center, radius, y);
        for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
            BlockPos pos = center.up(y - 1).offset(side.rotateY(), radius).offset(side, -radius);
            for (int step = -radius; step < radius; step++) {
                if (world.getBlockState(pos.up()).getBlock() == ModBlocks.CHERRY_LEAVES && random.nextFloat() < HANGING_CHANCE) {
                    this.placeLeaf(world, pos);
                    if (random.nextFloat() < HANGING_EXTENSION_CHANCE) {
                        this.placeLeaf(world, pos.down());
                    }
                }
                pos = pos.offset(side);
            }
        }
    }

    private void placeLeaf(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        if (state.getBlock().canBeReplacedByLeaves(state, world, pos)) {
            this.setBlockAndNotifyAdequately(world, pos, ((BlockCherryLeaves) ModBlocks.CHERRY_LEAVES).grown());
        }
    }
}
