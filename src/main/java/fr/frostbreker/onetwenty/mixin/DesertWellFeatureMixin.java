package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.world.archaeology.Archaeology;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.DesertWellsFeature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/** 1.20 desert well: two suspicious sand blocks under the water. */
@Mixin(DesertWellsFeature.class)
public class DesertWellFeatureMixin {
    @Inject(method = "place(Lnet/minecraft/world/ISeedReader;Lnet/minecraft/world/gen/ChunkGenerator;Ljava/util/Random;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/gen/feature/NoFeatureConfig;)Z",
            at = @At("RETURN"))
    private void onetwenty$archaeology(ISeedReader level, ChunkGenerator generator, Random random, BlockPos origin,
                                       NoFeatureConfig config, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            Archaeology.desertWell(level, origin, random);
        }
    }
}
