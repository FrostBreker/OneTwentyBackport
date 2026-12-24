package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.material.Material;

public class BlockTrapdoor120 extends BlockTrapDoor {
    public BlockTrapdoor120(String name) {
        super(Material.WOOD);
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(3.0F);
        this.setSoundType(ModSoundTypes.wood(name));
    }
}
