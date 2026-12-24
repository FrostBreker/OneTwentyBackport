package fr.frostbreker.onetwenty.entity;

import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.mixin.ChickenAccessor;
import fr.frostbreker.onetwenty.mixin.ParrotAccessor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Arrays;
import java.util.Collections;

/** Chickens and parrots like the seeds that a sniffer finds. */
public final class BirdFood {
    private BirdFood() {
    }

    public static void addSniffedSeeds() {
        Item[] seeds = {ModItems.TORCHFLOWER_SEEDS.get(), ModItems.PITCHER_POD.get()};
        ChickenAccessor.onetwenty$setFood(Ingredient.merge(Arrays.asList(ChickenAccessor.onetwenty$getFood(), Ingredient.of(seeds))));
        Collections.addAll(ParrotAccessor.onetwenty$getTameFood(), seeds);
    }
}
