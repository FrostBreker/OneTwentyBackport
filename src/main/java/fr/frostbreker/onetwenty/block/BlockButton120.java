package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import net.minecraft.block.BlockButtonWood;

public class BlockButton120 extends BlockButtonWood {
    public BlockButton120(String name) {
        super();
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(0.5F);
        this.setSoundType(ModSoundTypes.wood(name));
    }
}
