package fr.frostbreker.onetwenty.item;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.item.Item;

public class ItemSimple120 extends Item {
    public ItemSimple120(String name) {
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
    }
}
