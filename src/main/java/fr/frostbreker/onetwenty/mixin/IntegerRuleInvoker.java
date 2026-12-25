package fr.frostbreker.onetwenty.mixin;

import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRules.IntegerValue.class)
public interface IntegerRuleInvoker {
    @Invoker("create")
    static GameRules.RuleType<GameRules.IntegerValue> create(int usual) {
        throw new AssertionError();
    }
}
