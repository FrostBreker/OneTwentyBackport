package fr.frostbreker.onetwenty.world;

import com.google.common.collect.ImmutableSet;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import fr.frostbreker.onetwenty.world.biome.ModBiomes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.EntityClassification;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.GenerationStage;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

/**
 * 1.16.5 has no data-driven biome modifiers: adds Camel spawns, Suspicious Sand / Gravel
 * and the Cherry Grove trees and petals here instead.
 */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModWorldEvents {
    private static final Set<String> SUSPICIOUS_SAND_BIOMES = ImmutableSet.of("desert", "warm_ocean");
    private static final Set<String> SUSPICIOUS_GRAVEL_BIOMES = ImmutableSet.of("cold_ocean", "taiga", "tall_birch_forest", "jungle");

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBiomeLoading(BiomeLoadingEvent event) {
        ResourceLocation name = event.getName();
        if (name == null) {
            return;
        }

        if (name.equals(ModBiomes.CHERRY_GROVE_KEY.location())) {
            event.getGeneration().addFeature(GenerationStage.Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.CHERRY_TREE_PLACED);
            event.getGeneration().addFeature(GenerationStage.Decoration.VEGETAL_DECORATION, ModConfiguredFeatures.PINK_PETALS_PLACED);
            return;
        }
        if (!"minecraft".equals(name.getNamespace())) {
            return;
        }
        String path = name.getPath();

        if (SUSPICIOUS_SAND_BIOMES.contains(path)) {
            event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES, ModConfiguredFeatures.SUSPICIOUS_SAND_PLACED);
        }
        if (SUSPICIOUS_GRAVEL_BIOMES.contains(path)) {
            event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_ORES, ModConfiguredFeatures.SUSPICIOUS_GRAVEL_PLACED);
        }
        if ("desert".equals(path)) {
            event.getSpawns().addSpawn(EntityClassification.CREATURE,
                    new MobSpawnInfo.Spawners(ModEntityTypes.CAMEL.get(), 4, 1, 2));
        }
    }
}
