package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.CommonProxy;
import fr.frostbreker.onetwenty.client.sign.GuiEditSign120;
import fr.frostbreker.onetwenty.client.sign.SignRenderer120;
import fr.frostbreker.onetwenty.entity.EntitySniffer;
import fr.frostbreker.onetwenty.sign.SignSides;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ClientProxy extends CommonProxy {
    @Override
    public void postInit() {
        ClientSetup.registerArmorTrimLayers();
        SignRenderer120.replaceAll();
    }

    @Override
    public void playDiggingSound(EntitySniffer sniffer) {
        Minecraft.getMinecraft().getSoundHandler().playSound(new SnifferDiggingSound(sniffer));
    }

    @Override
    public void spawnPotDust(World world, BlockPos pos) {
        PotDustParticle.spawn(world, pos);
    }

    @Override
    public void onSignSides(BlockPos pos, NBTTagCompound tag, boolean edit, boolean front) {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> {
            TileEntity tile = mc.world == null ? null : mc.world.getTileEntity(pos);
            SignSides sides = tile instanceof TileEntitySign ? SignSides.of((TileEntitySign) tile) : null;
            if (sides != null) {
                sides.deserializeNBT(tag);
                if (edit) {
                    mc.displayGuiScreen(new GuiEditSign120((TileEntitySign) tile, sides, front));
                }
            }
        });
    }
}
