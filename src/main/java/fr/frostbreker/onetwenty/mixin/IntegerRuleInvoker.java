package fr.frostbreker.onetwenty.mixin;

import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRules.IntegerValue.class)
public interface IntegerRuleInvoker {
    @Invoker("create")
    static GameRules.Type<GameRules.IntegerValue> create(int usual) {
        throw new AssertionError();
    }
}
