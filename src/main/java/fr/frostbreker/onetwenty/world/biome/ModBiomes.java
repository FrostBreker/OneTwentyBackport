package fr.frostbreker.onetwenty.world.biome;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeAmbience;
import net.minecraft.world.biome.BiomeGenerationSettings;
import net.minecraft.world.biome.DefaultBiomeFeatures;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.biome.MoodSoundAmbience;
import net.minecraft.world.gen.surfacebuilders.ConfiguredSurfaceBuilders;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBiomes {
    public static final DeferredRegister<Biome> BIOMES =
            DeferredRegister.create(ForgeRegistries.BIOMES, OneTwentyMod.MOD_ID);

    public static final RegistryKey<Biome> CHERRY_GROVE_KEY =
            RegistryKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(OneTwentyMod.MOD_ID, "cherry_grove"));

    /** Spawn weight in the Forge biome lists (most vanilla overworld biomes use 10). */
    private static final int CHERRY_GROVE_WEIGHT = 6;

    public static final RegistryObject<Biome> CHERRY_GROVE =
            BIOMES.register("cherry_grove", ModBiomes::createCherryGrove);

    /**
     * The cherry trees and pink petals are added in ModWorldEvents, because 1.16.5 configured
     * features are registered after biomes.
     */
    private static Biome createCherryGrove() {
        MobSpawnInfo.Builder spawnBuilder = new MobSpawnInfo.Builder();
        spawnBuilder.addSpawn(EntityClassification.CREATURE, new MobSpawnInfo.Spawners(EntityType.PIG, 1, 1, 2));
        spawnBuilder.addSpawn(EntityClassification.CREATURE, new MobSpawnInfo.Spawners(EntityType.RABBIT, 2, 2, 6));
        spawnBuilder.addSpawn(EntityClassification.CREATURE, new MobSpawnInfo.Spawners(EntityType.SHEEP, 2, 2, 4));
        DefaultBiomeFeatures.commonSpawns(spawnBuilder);

        BiomeGenerationSettings.Builder generationBuilder = new BiomeGenerationSettings.Builder()
                .surfaceBuilder(ConfiguredSurfaceBuilders.GRASS);
        DefaultBiomeFeatures.addDefaultOverworldLandStructures(generationBuilder);
        DefaultBiomeFeatures.addDefaultCarvers(generationBuilder);
        DefaultBiomeFeatures.addDefaultLakes(generationBuilder);
        DefaultBiomeFeatures.addDefaultMonsterRoom(generationBuilder);
        DefaultBiomeFeatures.addDefaultUndergroundVariety(generationBuilder);
        DefaultBiomeFeatures.addDefaultOres(generationBuilder);
        DefaultBiomeFeatures.addDefaultSoftDisks(generationBuilder);
        DefaultBiomeFeatures.addPlainGrass(generationBuilder);
        DefaultBiomeFeatures.addDefaultSprings(generationBuilder);
        DefaultBiomeFeatures.addSurfaceFreezing(generationBuilder);
        DefaultBiomeFeatures.addExtraEmeralds(generationBuilder);
        DefaultBiomeFeatures.addInfestedStone(generationBuilder);

        return new Biome.Builder()
                .precipitation(Biome.RainType.RAIN)
                .biomeCategory(Biome.Category.FOREST)
                .depth(0.3F)
                .scale(0.25F)
                .temperature(0.5F)
                .downfall(0.8F)
                .specialEffects(new BiomeAmbience.Builder()
                        .waterColor(0x5DB7EF)
                        .waterFogColor(0x5DB7EF)
                        .fogColor(0xC0D8FF)
                        .skyColor(0xB6DBFF)
                        .grassColorOverride(0xB6DB61)
                        .foliageColorOverride(0xB6DB61)
                        .ambientMoodSound(MoodSoundAmbience.LEGACY_CAVE_SETTINGS)
                        .build())
                .mobSpawnSettings(spawnBuilder.build())
                .generationSettings(generationBuilder.build())
                .build();
    }

    /** Call from common setup (enqueueWork): puts the Cherry Grove in the overworld biome lists. */
    public static void addToOverworld() {
        BiomeDictionary.addTypes(CHERRY_GROVE_KEY, BiomeDictionary.Type.OVERWORLD, BiomeDictionary.Type.FOREST,
                BiomeDictionary.Type.LUSH, BiomeDictionary.Type.HILLS);
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(CHERRY_GROVE_KEY, CHERRY_GROVE_WEIGHT));
        BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(CHERRY_GROVE_KEY, CHERRY_GROVE_WEIGHT));
        BiomeManager.addAdditionalOverworldBiomes(CHERRY_GROVE_KEY);
    }

    public static void register(IEventBus eventBus) {
        BIOMES.register(eventBus);
    }
}
