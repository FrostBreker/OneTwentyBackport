package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.rule.WorldRules;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Snow piles up, and the sounds of the bosses stay near them, when the game rules say so. */
@Mixin(ServerWorld.class)
public abstract class ServerLevelMixin {
    @Redirect(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/biome/Biome;shouldSnow(Lnet/minecraft/world/IWorldReader;Lnet/minecraft/util/math/BlockPos;)Z"))
    private boolean onetwenty$pileUp(Biome biome, IWorldReader level, BlockPos pos) {
        return WorldRules.snow((ServerWorld) (Object) this, biome, pos);
    }

    @Inject(method = "globalLevelEvent", at = @At("HEAD"), cancellable = true)
    private void onetwenty$stayNear(int event, BlockPos pos, int data, CallbackInfo callback) {
        ServerWorld level = (ServerWorld) (Object) this;
        if (!level.getGameRules().getBoolean(WorldRules.GLOBAL_SOUNDS)) {
            level.levelEvent(null, event, pos, data);
            callback.cancel();
        }
    }
}
