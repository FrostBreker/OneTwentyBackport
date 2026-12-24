package fr.frostbreker.onetwenty.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

import javax.annotation.Nullable;

public class ModGuiHandler implements IGuiHandler {
    public static final int SMITHING_GUI_ID = 0;

    @Nullable
    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == SMITHING_GUI_ID) return new ContainerSmithing(player.inventory, world, new BlockPos(x, y, z));
        return null;
    }

    @Nullable
    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == SMITHING_GUI_ID) return new GuiSmithing(new ContainerSmithing(player.inventory, world, new BlockPos(x, y, z)), player.inventory);
        return null;
    }
}
