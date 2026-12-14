package fr.frostbreker.onetwenty.world;

import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.*;

import java.util.List;

public class ModPlacedFeatures {
    public static final ResourceKey<PlacedFeature> CHERRY_TREE_CHECKED_KEY = createKey("cherry_checked");
    public static final ResourceKey<PlacedFeature> CHERRY_TREE_PLACED_KEY = createKey("cherry_placed");
    public static final ResourceKey<PlacedFeature> PINK_PETALS_PLACED_KEY = createKey("pink_petals_placed");
    public static final ResourceKey<PlacedFeature> SUSPICIOUS_SAND_PLACED_KEY = createKey("suspicious_sand_placed");
    public static final ResourceKey<PlacedFeature> SUSPICIOUS_GRAVEL_PLACED_KEY = createKey("suspicious_gravel_placed");

    public static void bootstrap(BootstapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configuredFeatures = context.lookup(Registries.CONFIGURED_FEATURE);

        register(context, CHERRY_TREE_CHECKED_KEY,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.CHERRY_TREE_KEY),
                List.of(PlacementUtils.filteredByBlockSurvival(ModBlocks.CHERRY_SAPLING.get())));

        register(context, CHERRY_TREE_PLACED_KEY,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.CHERRY_TREE_SPAWN_KEY),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(4, 0.1f, 2)));

        register(context, PINK_PETALS_PLACED_KEY,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.PINK_PETALS_PATCH_KEY),
                List.of(
                        NoiseThresholdCountPlacement.of(-0.8D, 5, 10),
                        InSquarePlacement.spread(),
                        PlacementUtils.HEIGHTMAP,
                        BiomeFilter.biome()
                ));

        register(context, SUSPICIOUS_SAND_PLACED_KEY,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.SUSPICIOUS_SAND_ORE_KEY),
                List.of(
                        CountPlacement.of(3),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(40), VerticalAnchor.absolute(90)),
                        BiomeFilter.biome()
                ));

        register(context, SUSPICIOUS_GRAVEL_PLACED_KEY,
                configuredFeatures.getOrThrow(ModConfiguredFeatures.SUSPICIOUS_GRAVEL_ORE_KEY),
                List.of(
                        CountPlacement.of(3),
                        InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(30), VerticalAnchor.absolute(90)),
                        BiomeFilter.biome()
                ));
    }

    private static ResourceKey<PlacedFeature> createKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, new ResourceLocation(Reference.MODID, name));
    }

    private static void register(BootstapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key,
                                 Holder<ConfiguredFeature<?, ?>> configuration, List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }
}
