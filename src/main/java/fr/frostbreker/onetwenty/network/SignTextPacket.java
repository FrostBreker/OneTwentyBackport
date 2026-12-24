package fr.frostbreker.onetwenty.network;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.sign.Signs;
import fr.frostbreker.onetwenty.sign.TwoSidedSign;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraftforge.network.NetworkEvent;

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

    public static void encode(SignTextPacket msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
        buf.writeBoolean(msg.front);
        for (String line : msg.lines) {
            buf.writeUtf(line);
        }
    }

    public static SignTextPacket decode(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        boolean front = buf.readBoolean();
        String[] lines = new String[Signs.LINES];
        for (int i = 0; i < lines.length; i++) {
            lines[i] = buf.readUtf(MAX_LENGTH);
        }
        return new SignTextPacket(pos, front, lines);
    }

    public static void handle(SignTextPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        ctx.get().enqueueWork(() -> msg.write(player));
        ctx.get().setPacketHandled(true);
    }

    private void write(ServerPlayer player) {
        if (player == null) {
            return;
        }
        player.resetLastActionTime();
        ServerLevel level = player.getLevel();
        BlockEntity blockEntity = level.hasChunkAt(this.pos) ? level.getBlockEntity(this.pos) : null;
        if (!(blockEntity instanceof SignBlockEntity)) {
            return;
        }
        SignBlockEntity sign = (SignBlockEntity) blockEntity;
        TwoSidedSign sides = (TwoSidedSign) sign;
        // The game asks for the text of a new sign in its own way.
        boolean placed = this.front && sign.isEditable() && player.getUUID().equals(sign.getPlayerWhoMayEdit());
        if (sides.onetwenty$isWaxed() || !player.getUUID().equals(sides.onetwenty$getEditor()) && !placed) {
            OneTwentyMod.LOGGER.warn("Player {} just tried to change non-editable sign", player.getName().getString());
            return;
        }
        for (int i = 0; i < Signs.LINES; i++) {
            sides.onetwenty$setLine(this.front, i, new TextComponent(ChatFormatting.stripFormatting(this.lines[i])).setStyle(sides.onetwenty$getLine(this.front, i).getStyle()));
        }
        sides.onetwenty$setEditor(null);
        sign.setAllowedPlayerEditor(null);
        sign.setChanged();
        level.sendBlockUpdated(this.pos, sign.getBlockState(), sign.getBlockState(), 3);
    }
}
