package fr.frostbreker.onetwenty.mixin;

import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Chicken.class)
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
