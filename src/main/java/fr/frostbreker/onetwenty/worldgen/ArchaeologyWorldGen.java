package fr.frostbreker.onetwenty.worldgen;

import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

public class ArchaeologyWorldGen implements IWorldGenerator {
    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0 || random.nextInt(10) != 0) return;
        int x = chunkX * 16 + random.nextInt(16);
        int z = chunkZ * 16 + random.nextInt(16);
        BlockPos top = world.getTopSolidOrLiquidBlock(new BlockPos(x, 0, z)).down();
        if (world.getBlockState(top).getBlock() == Blocks.SAND) {
            world.setBlockState(top, ModBlocks.SUSPICIOUS_SAND.getDefaultState(), 2);
        } else if (world.getBlockState(top).getBlock() == Blocks.GRAVEL) {
            world.setBlockState(top, ModBlocks.SUSPICIOUS_GRAVEL.getDefaultState(), 2);
        }
    }
}
