package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.rule.WorldRules;
import net.minecraft.server.commands.ExecuteCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The most blocks at once come from the game rule. */
@Mixin(ExecuteCommand.class)
public abstract class ExecuteCommandMixin {
    @ModifyConstant(method = "checkRegions(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Z)Ljava/util/OptionalInt;", constant = @Constant(intValue = 32768))
    private static int onetwenty$limit(int usual) {
        return WorldRules.blockLimit(usual);
    }
}
