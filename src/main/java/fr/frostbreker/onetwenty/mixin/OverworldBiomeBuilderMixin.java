package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.world.biome.ModBiomes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OverworldBiomeBuilder.class)
public class OverworldBiomeBuilderMixin {

    @Shadow
    @Final
    private ResourceKey<Biome>[][] PLATEAU_BIOMES_VARIANT;

    @Inject(method = "pickPlateauBiome", at = @At("HEAD"), cancellable = true)
    private void onetwenty$injectCherryGrove(int temperature, int humidity, Climate.Parameter weirdness,
                                             CallbackInfoReturnable<ResourceKey<Biome>> cir) {
        if (weirdness.max() >= 0L) {
            ResourceKey<Biome> variant = this.PLATEAU_BIOMES_VARIANT[temperature][humidity];
            if (variant == Biomes.CHERRY_GROVE) {
                cir.setReturnValue(ModBiomes.CHERRY_GROVE);
            }
        }
    }
}
