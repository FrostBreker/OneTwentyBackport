package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockPlanks;

public class BlockFenceGate120 extends BlockFenceGate {
    public BlockFenceGate120(String name) {
        super(BlockPlanks.EnumType.OAK);
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(2.0F);
        this.setResistance(5.0F);
        this.setSoundType(ModSoundTypes.wood(name));
    }
}
