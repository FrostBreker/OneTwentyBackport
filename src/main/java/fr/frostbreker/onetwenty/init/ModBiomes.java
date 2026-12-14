package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.worldgen.BiomeCherryGrove;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModBiomes {
    public static final Biome CHERRY_GROVE = new BiomeCherryGrove();

    private ModBiomes() {}

    @SubscribeEvent
    public static void registerBiomes(RegistryEvent.Register<Biome> event) {
        event.getRegistry().register(CHERRY_GROVE);
    }

    public static void initBiomes() {
        BiomeDictionary.addTypes(CHERRY_GROVE, BiomeDictionary.Type.FOREST, BiomeDictionary.Type.HILLS);
        BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(CHERRY_GROVE, 6));
        BiomeManager.addSpawnBiome(CHERRY_GROVE);
    }
}
