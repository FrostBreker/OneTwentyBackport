package fr.frostbreker.onetwenty.mixin;

import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BiomeContainer.class)
public interface BiomeContainerAccessor {
    @Accessor("biomes")
    Biome[] onetwenty$getBiomes();
}
