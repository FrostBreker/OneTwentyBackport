package fr.frostbreker.onetwenty.item;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.item.ItemBoat;

public class ItemBoat120 extends ItemBoat {
    public ItemBoat120(String name, EntityBoat.Type fallbackType) {
        super(fallbackType);
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
    }
}
