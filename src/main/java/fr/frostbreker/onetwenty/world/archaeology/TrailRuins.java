package fr.frostbreker.onetwenty.world.archaeology;

import com.google.common.collect.ImmutableMap;
import fr.frostbreker.onetwenty.mixin.DimensionStructuresSettingsAccessor;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.WorldGenRegistries;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.FlatChunkGenerator;
import net.minecraft.world.gen.feature.IFeatureConfig;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.StructureFeature;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.template.IStructureProcessorType;
import net.minecraft.world.gen.settings.DimensionStructuresSettings;
import net.minecraft.world.gen.settings.StructureSeparationSettings;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

/**
 * Trail ruins for 1.16.5: the structure (TrailRuinsStructure), its spacing (vanilla structure set: spacing 34,
 * separation 8, salt 83469867), and the 1.20 capped processor. Pools, processor lists and templates are data.
 */
public final class TrailRuins {
    public static final DeferredRegister<Structure<?>> STRUCTURES =
            DeferredRegister.create(ForgeRegistries.STRUCTURE_FEATURES, Reference.MODID);
    public static final RegistryObject<Structure<NoFeatureConfig>> TRAIL_RUINS =
            STRUCTURES.register("trail_ruins", TrailRuinsStructure::new);

    /** Vanilla registry, not wrapped by Forge: registered when this class loads (mod construction). */
    public static final IStructureProcessorType<CappedProcessor> CAPPED =
            IStructureProcessorType.register(Reference.MODID + ":capped", CappedProcessor.CODEC);

    private static final StructureSeparationSettings SPACING = new StructureSeparationSettings(34, 8, 83469867);
    public static StructureFeature<?, ?> CONFIGURED;

    private TrailRuins() {}

    public static void register(IEventBus modEventBus) {
        STRUCTURES.register(modEventBus);
    }

    /** Call from common setup (enqueueWork). */
    public static void setup() {
        Structure<NoFeatureConfig> structure = TRAIL_RUINS.get();
        Structure.STRUCTURES_REGISTRY.put(TRAIL_RUINS.getId().toString(), structure);
        DimensionStructuresSettingsAccessor.onetwenty$setDefaults(ImmutableMap.<Structure<?>, StructureSeparationSettings>builder()
                .putAll(DimensionStructuresSettings.DEFAULTS).put(structure, SPACING).build());
        WorldGenRegistries.NOISE_GENERATOR_SETTINGS.entrySet().forEach(entry -> addSpacing(entry.getValue().structureSettings()));
        CONFIGURED = structure.configured(IFeatureConfig.NONE);
        Registry.register(WorldGenRegistries.CONFIGURED_STRUCTURE_FEATURE, new ResourceLocation(Reference.MODID, "trail_ruins"), CONFIGURED);
    }

    /** Worlds loaded from a save keep the spacing map they were created with: add the trail ruins to it. */
    public static void onWorldLoad(ServerWorld world) {
        ChunkGenerator generator = world.getChunkSource().getGenerator();
        if (generator instanceof FlatChunkGenerator) return;
        addSpacing(generator.getSettings());
    }

    private static void addSpacing(DimensionStructuresSettings settings) {
        if (settings.structureConfig().containsKey(TRAIL_RUINS.get())) return;
        Map<Structure<?>, StructureSeparationSettings> map = new HashMap<>(settings.structureConfig());
        map.put(TRAIL_RUINS.get(), SPACING);
        ((DimensionStructuresSettingsAccessor) settings).onetwenty$setStructureConfig(map);
    }
}
