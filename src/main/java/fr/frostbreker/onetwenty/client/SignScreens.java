package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.mixin.SignEditScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.EditSignScreen;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Every sign is typed on the screen of 1.20. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, value = Dist.CLIENT)
public final class SignScreens {
    private SignScreens() {
    }

    public static void open(BlockPos pos, boolean front) {
        Minecraft minecraft = Minecraft.getInstance();
        TileEntity blockEntity = minecraft.level == null ? null : minecraft.level.getBlockEntity(pos);
        if (blockEntity instanceof SignTileEntity) {
            minecraft.setScreen(new TwoSidedSignEditScreen((SignTileEntity) blockEntity, front));
        }
    }

    @SubscribeEvent
    public static void onOpen(GuiOpenEvent event) {
        if (event.getGui() != null && event.getGui().getClass() == EditSignScreen.class) {
            event.setGui(new TwoSidedSignEditScreen(((SignEditScreenAccessor) event.getGui()).onetwenty$getSign(), true));
        }
    }
}
