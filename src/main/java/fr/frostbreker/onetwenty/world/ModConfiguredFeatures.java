package fr.frostbreker.onetwenty.world;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.objects.blocks.custom.PinkPetalsBlock;
import fr.frostbreker.onetwenty.utils.Reference;
import fr.frostbreker.onetwenty.world.tree.CherryFoliagePlacer;
import fr.frostbreker.onetwenty.world.tree.CherryTrunkPlacer;
import fr.frostbreker.onetwenty.world.tree.IntRange;
import net.minecraft.block.Blocks;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.gen.blockplacer.SimpleBlockPlacer;
import net.minecraft.world.gen.blockstateprovider.SimpleBlockStateProvider;
import net.minecraft.world.gen.blockstateprovider.WeightedBlockStateProvider;
import net.minecraft.world.gen.feature.BaseTreeFeatureConfig;
import net.minecraft.world.gen.feature.BlockClusterFeatureConfig;
import net.minecraft.world.gen.feature.ConfiguredFeature;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.FeatureSpread;
import net.minecraft.world.gen.feature.Features;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.MultipleRandomFeatureConfig;
import net.minecraft.world.gen.feature.OreFeatureConfig;
import net.minecraft.world.gen.feature.TwoLayerFeature;
import net.minecraft.world.gen.feature.template.BlockMatchRuleTest;
import net.minecraft.world.gen.placement.AtSurfaceWithExtraConfig;
import net.minecraft.world.gen.placement.NoiseDependant;
import net.minecraft.world.gen.placement.Placement;
import net.minecraft.world.gen.placement.TopSolidRangeConfig;
import net.minecraft.world.gen.treedecorator.BeehiveTreeDecorator;

/**
 * 1.16.5 has no placed features: each feature here already carries its placement, and all are
 * registered in the vanilla worldgen registry during common setup.
 */
public class ModConfiguredFeatures {
    public static ConfiguredFeature<BaseTreeFeatureConfig, ?> CHERRY_TREE;
    public static ConfiguredFeature<?, ?> CHERRY_TREE_PLACED;
    public static ConfiguredFeature<?, ?> PINK_PETALS_PLACED;
    public static ConfiguredFeature<?, ?> SUSPICIOUS_SAND_PLACED;
    public static ConfiguredFeature<?, ?> SUSPICIOUS_GRAVEL_PLACED;

    /** Call from common setup (enqueueWork), after blocks and tree placer types exist. */
    public static void register() {
        CHERRY_TREE = register("trees_cherry", Feature.TREE.configured(new BaseTreeFeatureConfig.Builder(
                new SimpleBlockStateProvider(ModBlocks.CHERRY_LOG.get().defaultBlockState()),
                new SimpleBlockStateProvider(ModBlocks.CHERRY_LEAVES.get().defaultBlockState()),
                new CherryFoliagePlacer(
                        FeatureSpread.fixed(4),
                        FeatureSpread.fixed(0),
                        IntRange.constant(5),
                        0.25F,
                        0.5F,
                        0.16666667F,
                        0.33333334F),
                new CherryTrunkPlacer(
                        7, 1, 0,
                        IntRange.of(1, 3),
                        IntRange.of(2, 4),
                        IntRange.of(-4, -3),
                        IntRange.of(-1, 0)),
                new TwoLayerFeature(1, 0, 2))
                .decorators(ImmutableList.of(new BeehiveTreeDecorator(0.05F)))
                .ignoreVines()
                .build()));

        CHERRY_TREE_PLACED = register("cherry_placed", Feature.RANDOM_SELECTOR.configured(
                        new MultipleRandomFeatureConfig(ImmutableList.of(CHERRY_TREE.weighted(0.5F)), CHERRY_TREE))
                .decorated(Features.Placements.HEIGHTMAP_SQUARE)
                .decorated(Placement.COUNT_EXTRA.configured(new AtSurfaceWithExtraConfig(4, 0.1F, 2))));

        WeightedBlockStateProvider petals = new WeightedBlockStateProvider();
        for (int amount = 1; amount <= 4; amount++) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                petals.add(ModBlocks.PINK_PETALS.get().defaultBlockState()
                        .setValue(PinkPetalsBlock.AMOUNT, amount)
                        .setValue(PinkPetalsBlock.FACING, dir), 1);
            }
        }
        PINK_PETALS_PLACED = register("pink_petals_placed", Feature.FLOWER.configured(
                        new BlockClusterFeatureConfig.Builder(petals, SimpleBlockPlacer.INSTANCE).tries(96).build())
                .decorated(Features.Placements.ADD_32)
                .decorated(Features.Placements.HEIGHTMAP_SQUARE)
                .decorated(Placement.COUNT_NOISE.configured(new NoiseDependant(-0.8D, 5, 10))));

        SUSPICIOUS_SAND_PLACED = register("suspicious_sand_placed", Feature.ORE.configured(
                        new OreFeatureConfig(new BlockMatchRuleTest(Blocks.SAND), ModBlocks.SUSPICIOUS_SAND.get().defaultBlockState(), 4))
                .decorated(Placement.RANGE.configured(new TopSolidRangeConfig(40, 40, 90)))
                .squared()
                .count(3));

        SUSPICIOUS_GRAVEL_PLACED = register("suspicious_gravel_placed", Feature.ORE.configured(
                        new OreFeatureConfig(new BlockMatchRuleTest(Blocks.GRAVEL), ModBlocks.SUSPICIOUS_GRAVEL.get().defaultBlockState(), 4))
                .decorated(Placement.RANGE.configured(new TopSolidRangeConfig(30, 30, 90)))
                .squared()
                .count(3));
    }

    private static <FC extends IFeatureConfig> ConfiguredFeature<FC, ?> register(String name, ConfiguredFeature<FC, ?> feature) {
        return Registry.register(WorldGenRegistries.CONFIGURED_FEATURE, new ResourceLocation(Reference.MODID, name), feature);
    }
}
