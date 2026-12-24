package fr.frostbreker.onetwenty.network;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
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
        CHANNEL.registerMessage(1, SignTextPacket.class, SignTextPacket::encode, SignTextPacket::decode, SignTextPacket::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(2, OpenSignEditorPacket.class, OpenSignEditorPacket::encode, OpenSignEditorPacket::decode, OpenSignEditorPacket::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    /** The inventory key opens the chest of the boat the player rides. */
    public static void openChestBoat() {
        CHANNEL.sendToServer(new OpenChestBoatInventoryPacket());
    }

    /** What the player typed on one side of a sign. */
    public static void sendSignText(BlockPos pos, boolean front, String[] lines) {
        CHANNEL.sendToServer(new SignTextPacket(pos, front, lines));
    }

    public static void openSignEditor(ServerPlayerEntity player, BlockPos pos, boolean front) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new OpenSignEditorPacket(pos, front));
    }
}
