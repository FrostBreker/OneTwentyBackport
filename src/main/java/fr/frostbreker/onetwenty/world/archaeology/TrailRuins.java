package fr.frostbreker.onetwenty.world.archaeology;

import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Trail ruins: the structure type is code (TrailRuinsFeature), the rest is data (configured_structure_feature,
 * structure_set, template_pool, processor_list), plus the 1.20 capped processor.
 */
public final class TrailRuins {
    public static final DeferredRegister<StructureFeature<?>> STRUCTURES =
            DeferredRegister.create(ForgeRegistries.STRUCTURE_FEATURES, Reference.MODID);
    public static final RegistryObject<StructureFeature<JigsawConfiguration>> TRAIL_RUINS =
            STRUCTURES.register("trail_ruins", TrailRuinsFeature::new);

    public static final DeferredRegister<StructureProcessorType<?>> PROCESSORS =
            DeferredRegister.create(Registry.STRUCTURE_PROCESSOR_REGISTRY, Reference.MODID);
    public static final RegistryObject<StructureProcessorType<CappedProcessor>> CAPPED =
            PROCESSORS.register("capped", () -> () -> CappedProcessor.CODEC);

    private TrailRuins() {}

    public static void register(IEventBus modEventBus) {
        STRUCTURES.register(modEventBus);
        PROCESSORS.register(modEventBus);
    }
}
