package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.custom.ModChestBoatEntity;
import fr.frostbreker.onetwenty.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Vanilla 1.19: the inventory key opens the chest while riding a chest boat. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, value = Dist.CLIENT)
public final class ChestBoatInput {
    private ChestBoatInput() {
    }

    @SubscribeEvent
    public static void onScreenOpen(GuiOpenEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getGui() instanceof InventoryScreen && mc.player != null && mc.player.getVehicle() instanceof ModChestBoatEntity) {
            event.setCanceled(true);
            ModNetwork.openChestBoat();
        }
    }
}
