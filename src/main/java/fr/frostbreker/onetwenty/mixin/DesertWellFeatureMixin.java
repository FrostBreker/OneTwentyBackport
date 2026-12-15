package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.world.archaeology.Archaeology;
import net.minecraft.world.level.levelgen.feature.DesertWellFeature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 1.20 desert well: two suspicious sand blocks under the water. */
@Mixin(DesertWellFeature.class)
public class DesertWellFeatureMixin {
    @Inject(method = "place", at = @At("RETURN"))
    private void onetwenty$archaeology(FeaturePlaceContext<NoneFeatureConfiguration> context, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            Archaeology.desertWell(context.level(), context.origin(), context.random());
        }
    }
}
