package fr.frostbreker.onetwenty.network;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(OneTwentyMod.MOD_ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, OpenChestBoatInventoryPacket.class, OpenChestBoatInventoryPacket::encode,
                OpenChestBoatInventoryPacket::decode, OpenChestBoatInventoryPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    /** The inventory key opens the chest of the boat the player rides. */
    public static void openChestBoat() {
        CHANNEL.sendToServer(new OpenChestBoatInventoryPacket());
    }
}
