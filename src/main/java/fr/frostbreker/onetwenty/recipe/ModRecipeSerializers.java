package fr.frostbreker.onetwenty.recipe;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.item.crafting.SpecialRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

public class ModRecipeSerializers {
    public static final DeferredRegister<IRecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, OneTwentyMod.MOD_ID);

    public static final RegistryObject<IRecipeSerializer<DecoratedPotRecipe>> DECORATED_POT =
            SERIALIZERS.register("crafting_decorated_pot", () -> new SpecialRecipeSerializer<>(DecoratedPotRecipe::new));

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}
