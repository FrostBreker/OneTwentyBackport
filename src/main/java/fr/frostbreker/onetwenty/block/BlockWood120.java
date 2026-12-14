package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

public class BlockWood120 extends Block {
    public BlockWood120(String name, Material mat, SoundType sound, float hardness, float resistance) {
        super(mat);
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(hardness);
        this.setResistance(resistance);
        this.setSoundType(sound);
    }
}
