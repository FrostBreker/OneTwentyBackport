package fr.frostbreker.onetwenty.datagen;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.tags.BlockTagsProvider;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

public class ModItemTagsProvider extends ItemTagsProvider {

    public ModItemTagsProvider(DataGenerator generator, BlockTagsProvider blockTagsProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(generator, blockTagsProvider, OneTwentyMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags() {
        // New 1.20 item tags will be generated here.
    }
}
