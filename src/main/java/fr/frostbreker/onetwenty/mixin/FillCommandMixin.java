package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.rule.WorldRules;
import net.minecraft.server.commands.FillCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The most blocks at once come from the game rule. */
@Mixin(FillCommand.class)
public abstract class FillCommandMixin {
    @ModifyConstant(method = "fillBlocks", constant = @Constant(intValue = 32768))
    private static int onetwenty$limit(int usual) {
        return WorldRules.blockLimit(usual);
    }
}
