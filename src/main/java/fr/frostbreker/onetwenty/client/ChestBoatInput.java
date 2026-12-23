package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.custom.ModChestBoatEntity;
import fr.frostbreker.onetwenty.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenOpenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Vanilla 1.19: the inventory key opens the chest while riding a chest boat. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, value = Dist.CLIENT)
public final class ChestBoatInput {
    private ChestBoatInput() {
    }

    @SubscribeEvent
    public static void onScreenOpen(ScreenOpenEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getScreen() instanceof InventoryScreen && mc.player != null && mc.player.getVehicle() instanceof ModChestBoatEntity) {
            event.setCanceled(true);
            ModNetwork.openChestBoat();
        }
    }
}
