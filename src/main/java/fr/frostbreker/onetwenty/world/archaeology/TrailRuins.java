package fr.frostbreker.onetwenty.world.archaeology;

import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Trail ruins: the structure itself is data (worldgen/structure, structure_set, template_pool, processor_list).
 * Code only adds the 1.20 capped processor it needs.
 */
public final class TrailRuins {
    public static final DeferredRegister<StructureProcessorType<?>> PROCESSORS =
            DeferredRegister.create(Registry.STRUCTURE_PROCESSOR_REGISTRY, Reference.MODID);
    public static final RegistryObject<StructureProcessorType<CappedProcessor>> CAPPED =
            PROCESSORS.register("capped", () -> () -> CappedProcessor.CODEC);

    private TrailRuins() {}

    public static void register(IEventBus modEventBus) {
        PROCESSORS.register(modEventBus);
    }
}
