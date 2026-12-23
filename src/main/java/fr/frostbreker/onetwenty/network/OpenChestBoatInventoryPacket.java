package fr.frostbreker.onetwenty.network;

import fr.frostbreker.onetwenty.entity.custom.ModChestBoatEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class OpenChestBoatInventoryPacket {
    public OpenChestBoatInventoryPacket() {
    }

    public static void encode(OpenChestBoatInventoryPacket msg, PacketBuffer buf) {
    }

    public static OpenChestBoatInventoryPacket decode(PacketBuffer buf) {
        return new OpenChestBoatInventoryPacket();
    }

    public static void handle(OpenChestBoatInventoryPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity player = ctx.get().getSender();
            if (player != null && player.getVehicle() instanceof ModChestBoatEntity) {
                ((ModChestBoatEntity) player.getVehicle()).openChestMenu(player);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
