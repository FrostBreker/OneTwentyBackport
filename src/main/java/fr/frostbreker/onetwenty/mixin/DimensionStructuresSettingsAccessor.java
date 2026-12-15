package fr.frostbreker.onetwenty.mixin;

import com.google.common.collect.ImmutableMap;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.settings.DimensionStructuresSettings;
import net.minecraft.world.gen.settings.StructureSeparationSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** 1.16.5 keeps structure spacing in final maps: these setters let the trail ruins add theirs. */
@Mixin(DimensionStructuresSettings.class)
public interface DimensionStructuresSettingsAccessor {
    @Accessor("DEFAULTS")
    @Mutable
    static void onetwenty$setDefaults(ImmutableMap<Structure<?>, StructureSeparationSettings> defaults) {
        throw new AssertionError();
    }

    @Accessor("structureConfig")
    @Mutable
    void onetwenty$setStructureConfig(Map<Structure<?>, StructureSeparationSettings> config);
}
