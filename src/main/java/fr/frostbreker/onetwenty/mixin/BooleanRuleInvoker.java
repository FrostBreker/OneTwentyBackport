package fr.frostbreker.onetwenty.mixin;

import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRules.BooleanValue.class)
public interface BooleanRuleInvoker {
    @Invoker("create")
    static GameRules.RuleType<GameRules.BooleanValue> create(boolean usual) {
        throw new AssertionError();
    }
}
