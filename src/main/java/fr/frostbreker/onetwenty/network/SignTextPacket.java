package fr.frostbreker.onetwenty.network;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.sign.Signs;
import fr.frostbreker.onetwenty.sign.TwoSidedSign;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/** The text that a player typed on one side of a sign. */
public class SignTextPacket {
    private static final int MAX_LENGTH = 384;

    private final BlockPos pos;
    private final boolean front;
    private final String[] lines;

    public SignTextPacket(BlockPos pos, boolean front, String[] lines) {
        this.pos = pos;
        this.front = front;
        this.lines = lines;
    }

    public static void encode(SignTextPacket msg, PacketBuffer buf) {
        buf.writeBlockPos(msg.pos);
        buf.writeBoolean(msg.front);
        for (String line : msg.lines) {
            buf.writeUtf(line);
        }
    }

    public static SignTextPacket decode(PacketBuffer buf) {
        BlockPos pos = buf.readBlockPos();
        boolean front = buf.readBoolean();
        String[] lines = new String[Signs.LINES];
        for (int i = 0; i < lines.length; i++) {
            lines[i] = buf.readUtf(MAX_LENGTH);
        }
        return new SignTextPacket(pos, front, lines);
    }

    public static void handle(SignTextPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayerEntity player = ctx.get().getSender();
        ctx.get().enqueueWork(() -> msg.write(player));
        ctx.get().setPacketHandled(true);
    }

    private void write(ServerPlayerEntity player) {
        if (player == null) {
            return;
        }
        player.resetLastActionTime();
        ServerWorld level = player.getLevel();
        TileEntity blockEntity = level.hasChunkAt(this.pos) ? level.getBlockEntity(this.pos) : null;
        if (!(blockEntity instanceof SignTileEntity)) {
            return;
        }
        SignTileEntity sign = (SignTileEntity) blockEntity;
        TwoSidedSign sides = (TwoSidedSign) sign;
        // The game asks for the text of a new sign in its own way.
        boolean placed = this.front && sign.isEditable() && player == sign.getPlayerWhoMayEdit();
        if (sides.onetwenty$isWaxed() || !player.getUUID().equals(sides.onetwenty$getEditor()) && !placed) {
            OneTwentyMod.LOGGER.warn("Player {} just tried to change non-editable sign", player.getName().getString());
            return;
        }
        for (int i = 0; i < Signs.LINES; i++) {
            sides.onetwenty$setLine(this.front, i, new StringTextComponent(TextFormatting.stripFormatting(this.lines[i])).setStyle(sides.onetwenty$getLine(this.front, i).getStyle()));
        }
        sides.onetwenty$setEditor(null);
        sign.setAllowedPlayerEditor(null);
        sign.setChanged();
        level.sendBlockUpdated(this.pos, sign.getBlockState(), sign.getBlockState(), 3);
    }
}
