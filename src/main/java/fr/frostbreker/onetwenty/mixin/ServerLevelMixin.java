package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.rule.WorldRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Snow piles up, and the sounds of the bosses stay near them, when the game rules say so. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
    @Redirect(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;shouldSnow(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean onetwenty$pileUp(Biome biome, LevelReader level, BlockPos pos) {
        return WorldRules.snow((ServerLevel) (Object) this, biome, pos);
    }

    @Inject(method = "globalLevelEvent", at = @At("HEAD"), cancellable = true)
    private void onetwenty$stayNear(int event, BlockPos pos, int data, CallbackInfo callback) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (!level.getGameRules().getBoolean(WorldRules.GLOBAL_SOUNDS)) {
            level.levelEvent(null, event, pos, data);
            callback.cancel();
        }
    }
}
