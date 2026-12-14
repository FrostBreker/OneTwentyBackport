package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.gui.ModGuiHandler;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockSmithingTable extends Block {
    public BlockSmithingTable() {
        super(Material.WOOD);
        this.setRegistryName(OneTwentyMod.id("smithing_table"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".smithing_table");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(2.5F);
        this.setResistance(2.5F);
        this.setSoundType(SoundType.WOOD);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(OneTwentyMod.instance, ModGuiHandler.SMITHING_GUI_ID, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}
