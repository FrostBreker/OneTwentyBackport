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
import net.minecraftforge.event.world.WorldEvent;
import net.minecraft.world.server.ServerWorld;
import fr.frostbreker.onetwenty.world.archaeology.TrailRuins;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

/**
 * 1.16.5 has no data-driven biome modifiers: adds Camel spawns, the trail ruins structure
 * and the Cherry Grove trees and petals here instead.
 */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModWorldEvents {
    /** Vanilla trail ruins biomes, with their 1.16 names (old growth birch forest is tall_birch_forest). */
    private static final Set<String> TRAIL_RUINS_BIOMES = ImmutableSet.of("taiga", "snowy_taiga", "giant_tree_taiga",
            "giant_spruce_taiga", "tall_birch_forest", "jungle");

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

        if (TRAIL_RUINS_BIOMES.contains(path)) {
            if (TrailRuins.CONFIGURED != null) {
                event.getGeneration().getStructures().add(() -> TrailRuins.CONFIGURED);
            }
        }
        if ("desert".equals(path)) {
            event.getSpawns().addSpawn(EntityClassification.CREATURE,
                    new MobSpawnInfo.Spawners(ModEntityTypes.CAMEL.get(), 4, 1, 2));
        }
    }

    @SubscribeEvent
    public static void onWorldLoad(WorldEvent.Load event) {
        if (event.getWorld() instanceof ServerWorld) {
            TrailRuins.onWorldLoad((ServerWorld) event.getWorld());
        }
    }
}
