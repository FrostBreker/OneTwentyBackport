package fr.frostbreker.onetwenty.recipe;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, OneTwentyMod.MOD_ID);

    public static final RegistryObject<RecipeSerializer<DecoratedPotRecipe>> DECORATED_POT =
            SERIALIZERS.register("crafting_decorated_pot", () -> new SimpleCraftingRecipeSerializer<>(DecoratedPotRecipe::new));

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}
