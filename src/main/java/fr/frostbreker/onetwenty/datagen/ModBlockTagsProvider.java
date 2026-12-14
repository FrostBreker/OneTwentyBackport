package fr.frostbreker.onetwenty.datagen;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import javax.annotation.Nullable;

public class ModBlockTagsProvider extends BlockTagsProvider {

    public ModBlockTagsProvider(DataGenerator generator, @Nullable ExistingFileHelper existingFileHelper) {
        super(generator, OneTwentyMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags() {
        // New 1.20 block tags will be generated here.
    }
}
