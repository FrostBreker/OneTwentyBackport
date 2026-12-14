package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.block.BlockFence;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;

public class BlockFence120 extends BlockFence {
    public BlockFence120(String name) {
        super(Material.WOOD, MapColor.WOOD);
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(2.0F);
        this.setResistance(5.0F);
        this.setSoundType(SoundType.WOOD);
    }
}
