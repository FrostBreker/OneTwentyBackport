package fr.frostbreker.onetwenty.world;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

/**
 * 1.18.2 has no data-driven biome modifiers: adds Camel spawns and
 * Suspicious Sand / Gravel features to vanilla biomes here instead.
 */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModWorldEvents {
    private static final Set<String> SUSPICIOUS_SAND_BIOMES = Set.of("desert", "warm_ocean");
    private static final Set<String> SUSPICIOUS_GRAVEL_BIOMES = Set.of("cold_ocean", "taiga", "old_growth_birch_forest", "jungle");

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBiomeLoading(BiomeLoadingEvent event) {
        ResourceLocation name = event.getName();
        if (name == null || !"minecraft".equals(name.getNamespace())) {
            return;
        }
        String path = name.getPath();

        if (SUSPICIOUS_SAND_BIOMES.contains(path)) {
            event.getGeneration().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                    ModPlacedFeatures.SUSPICIOUS_SAND_PLACED.getHolder().get());
        }
        if (SUSPICIOUS_GRAVEL_BIOMES.contains(path)) {
            event.getGeneration().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES,
                    ModPlacedFeatures.SUSPICIOUS_GRAVEL_PLACED.getHolder().get());
        }
        if ("desert".equals(path)) {
            event.getSpawns().addSpawn(MobCategory.CREATURE,
                    new MobSpawnSettings.SpawnerData(ModEntityTypes.CAMEL.get(), 4, 1, 2));
        }
    }
}
