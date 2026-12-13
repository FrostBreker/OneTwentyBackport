package fr.frostbreker.onetwenty.world;

import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.objects.blocks.custom.PinkPetalsBlock;
import fr.frostbreker.onetwenty.utils.Reference;
import fr.frostbreker.onetwenty.world.tree.CherryFoliagePlacer;
import fr.frostbreker.onetwenty.world.tree.CherryTrunkPlacer;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.util.valueproviders.WeightedListInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.BeehiveDecorator;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public class ModConfiguredFeatures {

    public static final DeferredRegister<ConfiguredFeature<?, ?>> CONFIGURED_FEATURES =
            DeferredRegister.create(Registry.CONFIGURED_FEATURE_REGISTRY, Reference.MODID);

    public static final RegistryObject<ConfiguredFeature<?, ?>> CHERRY_TREE =
            CONFIGURED_FEATURES.register("trees_cherry", () ->
                    new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                            BlockStateProvider.simple(ModBlocks.CHERRY_LOG.get()),
                            new CherryTrunkPlacer(
                                    7, 1, 0,
                                    new WeightedListInt(SimpleWeightedRandomList.<net.minecraft.util.valueproviders.IntProvider>builder()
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
                            .build()));

    public static final RegistryObject<ConfiguredFeature<?, ?>> CHERRY_TREE_SPAWN =
            CONFIGURED_FEATURES.register("cherry_spawn", () -> new ConfiguredFeature<>(Feature.RANDOM_SELECTOR,
                    new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(
                            ModPlacedFeatures.CHERRY_TREE_CHECKED.getHolder().get(),
                            0.5F)), ModPlacedFeatures.CHERRY_TREE_CHECKED.getHolder().get())));

    public static final RegistryObject<ConfiguredFeature<?, ?>> PINK_PETALS_PATCH =
            CONFIGURED_FEATURES.register("pink_petals_patch", () -> {
                SimpleWeightedRandomList.Builder<BlockState> stateList = SimpleWeightedRandomList.builder();
                for (int amount = 1; amount <= 4; amount++) {
                    for (Direction dir : Direction.Plane.HORIZONTAL) {
                        stateList.add(ModBlocks.PINK_PETALS.get().defaultBlockState()
                                .setValue(PinkPetalsBlock.AMOUNT, amount)
                                .setValue(PinkPetalsBlock.FACING, dir), 1);
                    }
                }
                return new ConfiguredFeature<>(Feature.FLOWER,
                        new RandomPatchConfiguration(96, 6, 2,
                                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK,
                                        new SimpleBlockConfiguration(new WeightedStateProvider(stateList.build())))));
            });

    public static final RegistryObject<ConfiguredFeature<?, ?>> SUSPICIOUS_SAND_ORE =
            CONFIGURED_FEATURES.register("suspicious_sand_ore", () -> new ConfiguredFeature<>(Feature.ORE,
                    new OreConfiguration(new BlockMatchTest(Blocks.SAND), ModBlocks.SUSPICIOUS_SAND.get().defaultBlockState(), 4)));

    public static final RegistryObject<ConfiguredFeature<?, ?>> SUSPICIOUS_GRAVEL_ORE =
            CONFIGURED_FEATURES.register("suspicious_gravel_ore", () -> new ConfiguredFeature<>(Feature.ORE,
                    new OreConfiguration(new BlockMatchTest(Blocks.GRAVEL), ModBlocks.SUSPICIOUS_GRAVEL.get().defaultBlockState(), 4)));

    public static void register(IEventBus eventBus) {
        CONFIGURED_FEATURES.register(eventBus);
    }
}
