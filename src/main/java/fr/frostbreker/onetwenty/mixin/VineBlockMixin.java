package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.rule.WorldRules;
import net.minecraft.block.BlockState;
import net.minecraft.block.VineBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/** Vines stand still when the game rule says so. */
@Mixin(VineBlock.class)
public abstract class VineBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void onetwenty$standStill(BlockState state, ServerWorld level, BlockPos pos, Random random, CallbackInfo callback) {
        if (!level.getGameRules().getBoolean(WorldRules.VINES_SPREAD)) {
            callback.cancel();
        }
    }
}
