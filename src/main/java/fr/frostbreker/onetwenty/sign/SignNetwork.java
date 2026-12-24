package fr.frostbreker.onetwenty.sign;

import fr.frostbreker.onetwenty.OneTwentyMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/** Tells the clients about the sides of a sign and takes the text that a player typed. */
public final class SignNetwork {
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(OneTwentyMod.MOD_ID + ":signs");
    private static final int LINES = 4;
    private static final int MAX_LENGTH = 384;

    private SignNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(new SidesHandler(), SidesMessage.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(new TextHandler(), TextMessage.class, 1, Side.SERVER);
    }

    /** Sends everything that changed on the sign to the players who see it. */
    static void sendToAll(TileEntitySign sign, SignSides sides) {
        sign.markDirty();
        IBlockState state = sign.getWorld().getBlockState(sign.getPos());
        sign.getWorld().notifyBlockUpdate(sign.getPos(), state, state, 3);
        BlockPos pos = sign.getPos();
        CHANNEL.sendToAllTracking(new SidesMessage(pos, sides, false, false),
                new NetworkRegistry.TargetPoint(sign.getWorld().provider.getDimension(), pos.getX(), pos.getY(), pos.getZ(), 0.0D));
    }

    static void sendTo(EntityPlayerMP player, TileEntitySign sign, SignSides sides) {
        CHANNEL.sendTo(new SidesMessage(sign.getPos(), sides, false, false), player);
    }

    /** Lets the player type on one side of the sign. */
    public static void openEditor(EntityPlayerMP player, TileEntitySign sign, boolean front) {
        SignSides sides = SignSides.of(sign);
        if (sides != null) {
            sides.setEditor(player);
            player.connection.sendPacket(new net.minecraft.network.play.server.SPacketBlockChange(sign.getWorld(), sign.getPos()));
            CHANNEL.sendTo(new SidesMessage(sign.getPos(), sides, true, front), player);
        }
    }

    public static void sendText(BlockPos pos, boolean front, String[] lines) {
        CHANNEL.sendToServer(new TextMessage(pos, front, lines));
    }

    public static class SidesMessage implements IMessage {
        BlockPos pos = BlockPos.ORIGIN;
        NBTTagCompound sides = new NBTTagCompound();
        boolean edit;
        boolean front;

        public SidesMessage() {
        }

        SidesMessage(BlockPos pos, SignSides sides, boolean edit, boolean front) {
            this.pos = pos;
            this.sides = sides.serializeNBT();
            this.edit = edit;
            this.front = front;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.pos = BlockPos.fromLong(buf.readLong());
            NBTTagCompound tag = ByteBufUtils.readTag(buf);
            this.sides = tag == null ? new NBTTagCompound() : tag;
            this.edit = buf.readBoolean();
            this.front = buf.readBoolean();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeLong(this.pos.toLong());
            ByteBufUtils.writeTag(buf, this.sides);
            buf.writeBoolean(this.edit);
            buf.writeBoolean(this.front);
        }
    }

    private static final class SidesHandler implements IMessageHandler<SidesMessage, IMessage> {
        @Override
        public IMessage onMessage(SidesMessage message, MessageContext context) {
            OneTwentyMod.proxy.onSignSides(message.pos, message.sides, message.edit, message.front);
            return null;
        }
    }

    public static class TextMessage implements IMessage {
        private BlockPos pos = BlockPos.ORIGIN;
        private boolean front;
        private final String[] lines = new String[LINES];

        public TextMessage() {
        }

        TextMessage(BlockPos pos, boolean front, String[] lines) {
            this.pos = pos;
            this.front = front;
            System.arraycopy(lines, 0, this.lines, 0, LINES);
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            this.pos = BlockPos.fromLong(buf.readLong());
            this.front = buf.readBoolean();
            for (int i = 0; i < LINES; i++) {
                String line = ByteBufUtils.readUTF8String(buf);
                this.lines[i] = line.length() > MAX_LENGTH ? line.substring(0, MAX_LENGTH) : line;
            }
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeLong(this.pos.toLong());
            buf.writeBoolean(this.front);
            for (String line : this.lines) {
                ByteBufUtils.writeUTF8String(buf, line);
            }
        }
    }

    private static final class TextHandler implements IMessageHandler<TextMessage, IMessage> {
        @Override
        public IMessage onMessage(TextMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> setText(player, message));
            return null;
        }
    }

    private static void setText(EntityPlayerMP player, TextMessage message) {
        player.markPlayerActive();
        WorldServer world = player.getServerWorld();
        TileEntity tile = world.isBlockLoaded(message.pos) ? world.getTileEntity(message.pos) : null;
        SignSides sides = tile instanceof TileEntitySign ? SignSides.of((TileEntitySign) tile) : null;
        if (sides == null) {
            return;
        }
        TileEntitySign sign = (TileEntitySign) tile;
        // A sign item of the game or of another mod opens the text in its own way.
        boolean placed = message.front && sign.getIsEditable() && sign.getPlayer() == player;
        if (sides.isWaxed() || !sides.isEditor(player) && !placed) {
            OneTwentyMod.LOGGER.warn("Player {} just tried to change non-editable sign", player.getName());
            return;
        }
        ITextComponent[] text = sides.getText(message.front);
        for (int i = 0; i < LINES; i++) {
            Style style = text[i] == null ? new Style() : text[i].getStyle();
            text[i] = new TextComponentString(TextFormatting.getTextWithoutFormattingCodes(message.lines[i])).setStyle(style);
        }
        sides.setEditor(null);
        sign.setPlayer(null);
        sendToAll(sign, sides);
    }
}
