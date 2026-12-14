package fr.frostbreker.onetwenty.item;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.item.ItemRecord;
import net.minecraft.util.SoundEvent;

public class ItemRecord120 extends ItemRecord {
    public ItemRecord120(String name, SoundEvent sound) {
        super(name, sound);
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
    }
}
