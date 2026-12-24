package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.mixin.SignEditScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Every sign is typed on the screen of 1.20. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, value = Dist.CLIENT)
public final class SignScreens {
    private SignScreens() {
    }

    public static void open(BlockPos pos, boolean front) {
        Minecraft minecraft = Minecraft.getInstance();
        BlockEntity blockEntity = minecraft.level == null ? null : minecraft.level.getBlockEntity(pos);
        if (blockEntity instanceof SignBlockEntity) {
            minecraft.setScreen(new TwoSidedSignEditScreen((SignBlockEntity) blockEntity, front));
        }
    }

    @SubscribeEvent
    public static void onOpen(ScreenEvent.Opening event) {
        if (event.getScreen() != null && event.getScreen().getClass() == SignEditScreen.class) {
            event.setNewScreen(new TwoSidedSignEditScreen(((SignEditScreenAccessor) event.getScreen()).onetwenty$getSign(), true));
        }
    }
}
