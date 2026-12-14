package fr.frostbreker.onetwenty.datagen;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.data.DataGenerator;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.forge.event.lifecycle.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        if (event.includeServer()) generator.addProvider(new ModRecipeProvider(generator));
        if (event.includeServer()) generator.addProvider(new ModLootTableProvider(generator));

        ModBlockTagsProvider blockTagsProvider = new ModBlockTagsProvider(generator, existingFileHelper);
        if (event.includeServer()) generator.addProvider(blockTagsProvider);
        if (event.includeServer()) generator.addProvider(new ModItemTagsProvider(generator, blockTagsProvider, existingFileHelper));

        if (event.includeClient()) generator.addProvider(new ModBlockStateProvider(generator, existingFileHelper));
        if (event.includeClient()) generator.addProvider(new ModItemModelProvider(generator, existingFileHelper));
    }
}
