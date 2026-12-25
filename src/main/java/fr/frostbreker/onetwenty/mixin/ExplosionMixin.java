package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.rule.WorldRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import javax.annotation.Nullable;

/** The game rules decide whether an explosion destroys a part of the drops. */
@Mixin(Explosion.class)
public abstract class ExplosionMixin {
    @Shadow
    @Final
    private Level level;
    @Shadow
    @Final
    @Nullable
    private Entity source;

    @Shadow
    @Final
    private Explosion.BlockInteraction blockInteraction;

    // The first read asks whether blocks break at all, the second one whether drops are lost.
    @Redirect(method = "finalizeExplosion", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/Explosion;blockInteraction:Lnet/minecraft/world/level/Explosion$BlockInteraction;", ordinal = 1))
    private Explosion.BlockInteraction onetwenty$loseDrops(Explosion explosion) {
        boolean usual = this.blockInteraction == Explosion.BlockInteraction.DESTROY;
        return WorldRules.losesDrops(this.level, this.source, usual) ? Explosion.BlockInteraction.DESTROY : Explosion.BlockInteraction.BREAK;
    }
}
