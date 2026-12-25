package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.rule.WorldRules;
import net.minecraft.server.commands.CloneCommands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The most blocks at once come from the game rule. */
@Mixin(CloneCommands.class)
public abstract class CloneCommandsMixin {
    @ModifyConstant(method = "clone", constant = @Constant(intValue = 32768))
    private static int onetwenty$limit(int usual) {
        return WorldRules.blockLimit(usual);
    }
}
