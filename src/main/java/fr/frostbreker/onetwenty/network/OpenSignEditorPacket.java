package fr.frostbreker.onetwenty.network;

import fr.frostbreker.onetwenty.client.SignScreens;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** The server lets the player type on one side of a sign. */
public class OpenSignEditorPacket {
    private final BlockPos pos;
    private final boolean front;

    public OpenSignEditorPacket(BlockPos pos, boolean front) {
        this.pos = pos;
        this.front = front;
    }

    public static void encode(OpenSignEditorPacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
        buf.writeBoolean(msg.front);
    }

    public static OpenSignEditorPacket decode(FriendlyByteBuf buf) {
        return new OpenSignEditorPacket(buf.readBlockPos(), buf.readBoolean());
    }

    public static void handle(OpenSignEditorPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SignScreens.open(msg.pos, msg.front)));
        ctx.get().setPacketHandled(true);
    }
}
