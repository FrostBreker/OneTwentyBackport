package fr.frostbreker.onetwenty.world;

import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.objects.blocks.custom.PinkPetalsBlock;
import fr.frostbreker.onetwenty.utils.Reference;
import fr.frostbreker.onetwenty.world.tree.CherryFoliagePlacer;
import fr.frostbreker.onetwenty.world.tree.CherryTrunkPlacer;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.util.valueproviders.WeightedListInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.BeehiveDecorator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;

import java.util.List;

public class ModConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHERRY_TREE_KEY = registerKey("trees_cherry");
    public static final ResourceKey<ConfiguredFeature<?, ?>> CHERRY_TREE_SPAWN_KEY = registerKey("cherry_spawn");
    public static final ResourceKey<ConfiguredFeature<?, ?>> PINK_PETALS_PATCH_KEY = registerKey("pink_petals_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SUSPICIOUS_SAND_ORE_KEY = registerKey("suspicious_sand_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SUSPICIOUS_GRAVEL_ORE_KEY = registerKey("suspicious_gravel_ore");

    public static void bootstrap(BootstapContext<ConfiguredFeature<?, ?>> context) {
        HolderGetter<PlacedFeature> placedFeatures = context.lookup(Registries.PLACED_FEATURE);

        register(context, CHERRY_TREE_KEY, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(ModBlocks.CHERRY_LOG.get()),
                new CherryTrunkPlacer(
                        7, 1, 0,
                        new WeightedListInt(SimpleWeightedRandomList.<IntProvider>builder()
                                .add(ConstantInt.of(1), 1)
                                .add(ConstantInt.of(2), 1)
                                .add(ConstantInt.of(3), 1)
                                .build()),
                        UniformInt.of(2, 4),
                        UniformInt.of(-4, -3),
                        UniformInt.of(-1, 0)
                ),
                BlockStateProvider.simple(ModBlocks.CHERRY_LEAVES.get()),
                new CherryFoliagePlacer(
                        ConstantInt.of(4),
                        ConstantInt.of(0),
                        ConstantInt.of(5),
                        0.25F,
                        0.5F,
                        0.16666667F,
                        0.33333334F
                ),
                new TwoLayersFeatureSize(1, 0, 2))
                .decorators(List.of(new BeehiveDecorator(0.05F)))
                .ignoreVines()
                .build());

        register(context, CHERRY_TREE_SPAWN_KEY, Feature.RANDOM_SELECTOR,
                new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(
                        placedFeatures.getOrThrow(ModPlacedFeatures.CHERRY_TREE_CHECKED_KEY),
                        0.5F)), placedFeatures.getOrThrow(ModPlacedFeatures.CHERRY_TREE_CHECKED_KEY)));

        SimpleWeightedRandomList.Builder<BlockState> stateList = SimpleWeightedRandomList.builder();
        for (int amount = 1; amount <= 4; amount++) {
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                stateList.add(ModBlocks.PINK_PETALS.get().defaultBlockState()
                        .setValue(PinkPetalsBlock.AMOUNT, amount)
                        .setValue(PinkPetalsBlock.FACING, dir), 1);
            }
        }
        register(context, PINK_PETALS_PATCH_KEY, Feature.FLOWER,
                new RandomPatchConfiguration(96, 6, 2,
                        PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK,
                                new SimpleBlockConfiguration(new WeightedStateProvider(stateList.build())))));

        register(context, SUSPICIOUS_SAND_ORE_KEY, Feature.ORE,
                new OreConfiguration(new BlockMatchTest(Blocks.SAND), ModBlocks.SUSPICIOUS_SAND.get().defaultBlockState(), 4));

        register(context, SUSPICIOUS_GRAVEL_ORE_KEY, Feature.ORE,
                new OreConfiguration(new BlockMatchTest(Blocks.GRAVEL), ModBlocks.SUSPICIOUS_GRAVEL.get().defaultBlockState(), 4));
    }

    public static ResourceKey<ConfiguredFeature<?, ?>> registerKey(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, new ResourceLocation(Reference.MODID, name));
    }

    private static <FC extends FeatureConfiguration, F extends Feature<FC>> void register(
            BootstapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key, F feature, FC configuration) {
        context.register(key, new ConfiguredFeature<>(feature, configuration));
    }
}
