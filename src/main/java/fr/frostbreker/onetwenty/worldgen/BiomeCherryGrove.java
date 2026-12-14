package fr.frostbreker.onetwenty.worldgen;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;

import java.util.Random;

public class BiomeCherryGrove extends Biome {
    public BiomeCherryGrove() {
        super(new BiomeProperties("Cherry Grove").setBaseHeight(0.45F).setHeightVariation(0.2F).setTemperature(0.5F).setRainfall(0.8F));
        this.setRegistryName(OneTwentyMod.id("cherry_grove"));
        this.decorator.treesPerChunk = 6;
        this.decorator.flowersPerChunk = 8;
        this.decorator.grassPerChunk = 4;
    }

    @Override public WorldGenAbstractTree getRandomTreeFeature(Random rand) { return new WorldGenCherryTree(); }
    @Override public int getGrassColorAtPos(BlockPos pos) { return 0xB6DB61; }
    @Override public int getFoliageColorAtPos(BlockPos pos) { return 0xB6DB61; }

    @Override
    public void decorate(World worldIn, Random rand, BlockPos pos) {
        super.decorate(worldIn, rand, pos);
        for (int i = 0; i < 12; i++) {
            int x = pos.getX() + rand.nextInt(16) + 8;
            int z = pos.getZ() + rand.nextInt(16) + 8;
            BlockPos top = worldIn.getHeight(new BlockPos(x, 0, z));
            if (worldIn.isAirBlock(top) && ModBlocks.PINK_PETALS.canPlaceBlockAt(worldIn, top)) {
                worldIn.setBlockState(top, ModBlocks.PINK_PETALS.getDefaultState(), 2);
            }
        }
    }
}
