package fr.frostbreker.onetwenty.entity;

import fr.frostbreker.onetwenty.OneTwentyMod;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/** Asks the server to open the chest of the boat that the player rides. */
public final class ChestBoatNetwork {
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(OneTwentyMod.MOD_ID + ":boats");

    private ChestBoatNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(new Handler(), OpenMessage.class, 0, Side.SERVER);
    }

    public static void open() {
        CHANNEL.sendToServer(new OpenMessage());
    }

    public static class OpenMessage implements IMessage {
        @Override
        public void fromBytes(ByteBuf buf) {
        }

        @Override
        public void toBytes(ByteBuf buf) {
        }
    }

    private static final class Handler implements IMessageHandler<OpenMessage, IMessage> {
        @Override
        public IMessage onMessage(OpenMessage message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (player.getRidingEntity() instanceof EntityChestBoat120) {
                    player.displayGUIChest((EntityChestBoat120) player.getRidingEntity());
                }
            });
            return null;
        }
    }
}
