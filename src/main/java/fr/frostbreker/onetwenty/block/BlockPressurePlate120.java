package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import net.minecraft.block.BlockPressurePlate;
import net.minecraft.block.material.Material;

public class BlockPressurePlate120 extends BlockPressurePlate {
    public BlockPressurePlate120(String name) {
        super(Material.WOOD, Sensitivity.EVERYTHING);
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(0.5F);
        this.setSoundType(ModSoundTypes.wood(name));
    }
}
