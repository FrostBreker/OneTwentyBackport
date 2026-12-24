package fr.frostbreker.onetwenty.mixin;

import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChickenEntity.class)
public interface ChickenAccessor {
    @Accessor("FOOD_ITEMS")
    static Ingredient onetwenty$getFood() {
        throw new AssertionError();
    }

    @Mutable
    @Accessor("FOOD_ITEMS")
    static void onetwenty$setFood(Ingredient food) {
        throw new AssertionError();
    }
}
