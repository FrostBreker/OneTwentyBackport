package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

public class BlockPillar120 extends BlockRotatedPillar {
    public BlockPillar120(String name) {
        super(Material.WOOD);
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(2.0F);
        this.setResistance(2.0F);
        this.setSoundType(SoundType.WOOD);
        this.setHarvestLevel("axe", 0);
    }
}
