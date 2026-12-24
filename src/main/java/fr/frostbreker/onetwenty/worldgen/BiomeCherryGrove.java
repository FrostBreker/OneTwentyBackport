package fr.frostbreker.onetwenty.worldgen;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockPinkPetals;
import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.block.BlockStone;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraft.world.gen.feature.WorldGenerator;

import java.util.Random;

/** Cherry trees over petals. Like in all the mountains there are emeralds and silverfish below. */
public class BiomeCherryGrove extends Biome {
    private static final int TREES = 10;
    private static final float EXTRA_TREE_CHANCE = 0.1F;
    private static final int PETAL_TRIES = 96;
    /** A cherry tree reaches nine blocks around its trunk: closer to the edge it would load more chunks. */
    private static final int TREE_REACH = 9;
    private final WorldGenerator silverfish = new WorldGenMinable(
            Blocks.MONSTER_EGG.getDefaultState().withProperty(BlockSilverfish.VARIANT, BlockSilverfish.EnumType.STONE), 9);

    public BiomeCherryGrove() {
        super(new BiomeProperties("Cherry Grove").setBaseHeight(0.45F).setHeightVariation(0.2F).setTemperature(0.5F).setRainfall(0.8F));
        this.setRegistryName(OneTwentyMod.id("cherry_grove"));
        this.decorator.treesPerChunk = -999;
        this.decorator.flowersPerChunk = 0;
        this.spawnableCreatureList.clear();
        this.spawnableCreatureList.add(new SpawnListEntry(EntityPig.class, 1, 1, 2));
        this.spawnableCreatureList.add(new SpawnListEntry(EntityRabbit.class, 2, 2, 6));
        this.spawnableCreatureList.add(new SpawnListEntry(EntitySheep.class, 2, 2, 4));
    }

    @Override
    public WorldGenAbstractTree getRandomTreeFeature(Random random) {
        return new WorldGenCherryTree(false);
    }

    @Override
    public int getGrassColorAtPos(BlockPos pos) {
        return 0xB6DB61;
    }

    @Override
    public int getFoliageColorAtPos(BlockPos pos) {
        return 0xB6DB61;
    }

    @Override
    public void decorate(World world, Random random, BlockPos pos) {
        // The same noise as in the plains: more or less grass and petals from place to place.
        int patches = GRASS_COLOR_NOISE.getValue((pos.getX() + 8) / 200.0D, (pos.getZ() + 8) / 200.0D) < -0.8D ? 5 : 10;
        this.decorator.grassPerChunk = patches;
        super.decorate(world, random, pos);

        int trees = TREES + (random.nextFloat() < EXTRA_TREE_CHANCE ? 1 : 0);
        for (int i = 0; i < trees; i++) {
            BlockPos at = pos.add(TREE_REACH + random.nextInt(32 - 2 * TREE_REACH), 0, TREE_REACH + random.nextInt(32 - 2 * TREE_REACH));
            new WorldGenCherryTree(false).generate(world, random, world.getHeight(at));
        }
        for (int i = 0; i < patches; i++) {
            this.petals(world, random, world.getHeight(pos.add(8 + random.nextInt(16), 0, 8 + random.nextInt(16))));
        }
        for (int i = 3 + random.nextInt(6); i > 0; i--) {
            BlockPos at = pos.add(random.nextInt(16) + 8, random.nextInt(28) + 4, random.nextInt(16) + 8);
            IBlockState stone = world.getBlockState(at);
            if (stone.getBlock().isReplaceableOreGen(stone, world, at, s -> s != null && s.getBlock() == Blocks.STONE && s.getValue(BlockStone.VARIANT).isNatural())) {
                world.setBlockState(at, Blocks.EMERALD_ORE.getDefaultState(), 18);
            }
        }
        for (int i = 0; i < 7; i++) {
            this.silverfish.generate(world, random, pos.add(random.nextInt(16), random.nextInt(64), random.nextInt(16)));
        }
    }

    private void petals(World world, Random random, BlockPos center) {
        for (int i = 0; i < PETAL_TRIES; i++) {
            BlockPos at = center.add(random.nextInt(7) - random.nextInt(7), random.nextInt(3) - random.nextInt(3), random.nextInt(7) - random.nextInt(7));
            if (world.isAirBlock(at) && ModBlocks.PINK_PETALS.canPlaceBlockAt(world, at)) {
                world.setBlockState(at, ModBlocks.PINK_PETALS.getDefaultState()
                        .withProperty(BlockHorizontal.FACING, EnumFacing.byHorizontalIndex(random.nextInt(4)))
                        .withProperty(BlockPinkPetals.AMOUNT, 1 + random.nextInt(4)), 2);
            }
        }
    }
}
