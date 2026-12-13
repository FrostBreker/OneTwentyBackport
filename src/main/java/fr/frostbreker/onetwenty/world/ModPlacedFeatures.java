package fr.frostbreker.onetwenty.world;

import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.world.level.levelgen.placement.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public class ModPlacedFeatures {
    public static final DeferredRegister<PlacedFeature> PLACED_FEATURES =
            DeferredRegister.create(Registry.PLACED_FEATURE_REGISTRY, Reference.MODID);

    public static final RegistryObject<PlacedFeature> CHERRY_TREE_CHECKED = PLACED_FEATURES.register("cherry_checked",
            () -> new PlacedFeature(ModConfiguredFeatures.CHERRY_TREE.getHolder().get(),
                    List.of(PlacementUtils.filteredByBlockSurvival(ModBlocks.CHERRY_SAPLING.get()))));

    public static final RegistryObject<PlacedFeature> CHERRY_TREE_PLACED = PLACED_FEATURES.register("cherry_placed",
            () -> new PlacedFeature(ModConfiguredFeatures.CHERRY_TREE_SPAWN.getHolder().get(),
                    VegetationPlacements.treePlacement(PlacementUtils.countExtra(4, 0.1f, 2))));

    public static final RegistryObject<PlacedFeature> PINK_PETALS_PLACED = PLACED_FEATURES.register("pink_petals_placed",
            () -> new PlacedFeature(ModConfiguredFeatures.PINK_PETALS_PATCH.getHolder().get(),
                    List.of(
                            NoiseThresholdCountPlacement.of(-0.8D, 5, 10),
                            InSquarePlacement.spread(),
                            PlacementUtils.HEIGHTMAP,
                            BiomeFilter.biome()
                    )));

    public static final RegistryObject<PlacedFeature> SUSPICIOUS_SAND_PLACED = PLACED_FEATURES.register("suspicious_sand_placed",
            () -> new PlacedFeature(ModConfiguredFeatures.SUSPICIOUS_SAND_ORE.getHolder().get(),
                    List.of(
                            CountPlacement.of(3),
                            InSquarePlacement.spread(),
                            HeightRangePlacement.uniform(net.minecraft.world.level.levelgen.VerticalAnchor.absolute(40),
                                    net.minecraft.world.level.levelgen.VerticalAnchor.absolute(90)),
                            BiomeFilter.biome()
                    )));

    public static final RegistryObject<PlacedFeature> SUSPICIOUS_GRAVEL_PLACED = PLACED_FEATURES.register("suspicious_gravel_placed",
            () -> new PlacedFeature(ModConfiguredFeatures.SUSPICIOUS_GRAVEL_ORE.getHolder().get(),
                    List.of(
                            CountPlacement.of(3),
                            InSquarePlacement.spread(),
                            HeightRangePlacement.uniform(net.minecraft.world.level.levelgen.VerticalAnchor.absolute(30),
                                    net.minecraft.world.level.levelgen.VerticalAnchor.absolute(90)),
                            BiomeFilter.biome()
                    )));

    public static void register(IEventBus eventBus) {
        PLACED_FEATURES.register(eventBus);
    }
}
