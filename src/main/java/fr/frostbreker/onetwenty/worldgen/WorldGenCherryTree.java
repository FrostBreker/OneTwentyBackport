package fr.frostbreker.onetwenty.worldgen;

import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import java.util.Random;

public class WorldGenCherryTree extends WorldGenAbstractTree {
    public WorldGenCherryTree() { super(false); }

    @Override
    public boolean generate(World world, Random rand, BlockPos pos) {
        int height = 5 + rand.nextInt(3);
        if (pos.getY() < 1 || pos.getY() + height + 2 > 256) return false;
        IBlockState log = ModBlocks.CHERRY_LOG.getDefaultState();
        IBlockState leaves = ModBlocks.CHERRY_LEAVES.getDefaultState();

        for (int y = 0; y < height; y++) world.setBlockState(pos.up(y), log, 2);

        // Spreading pink canopy
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = height - 2; dy <= height + 1; dy++) {
                    if (Math.abs(dx) + Math.abs(dz) <= (dy == height + 1 ? 2 : 3)) {
                        BlockPos lp = pos.add(dx, dy, dz);
                        if (world.isAirBlock(lp)) world.setBlockState(lp, leaves, 2);
                    }
                }
            }
        }
        return true;
    }
}
