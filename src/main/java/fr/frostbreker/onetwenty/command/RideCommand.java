package fr.frostbreker.onetwenty.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/** /ride, as in 1.19.4. */
public final class RideCommand extends CommandBase {
    @Override
    public String getName() {
        return "ride";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "commands.ride.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 3 && args[1].equals("mount")) {
            this.mount(sender, getEntity(server, sender, args[0]), getEntity(server, sender, args[2]));
        } else if (args.length == 2 && args[1].equals("dismount")) {
            this.dismount(sender, getEntity(server, sender, args[0]));
        } else {
            throw new WrongUsageException(this.getUsage(sender));
        }
    }

    private void mount(ICommandSender sender, Entity rider, Entity vehicle) throws CommandException {
        if (rider.getRidingEntity() != null) {
            throw new CommandException("commands.ride.already_riding", rider.getDisplayName(), rider.getRidingEntity().getDisplayName());
        }
        if (vehicle instanceof EntityPlayer) {
            throw new CommandException("commands.ride.mount.failure.cant_ride_players");
        }
        if (rider == vehicle || rider.isRidingOrBeingRiddenBy(vehicle)) {
            throw new CommandException("commands.ride.mount.failure.loop");
        }
        if (rider.world != vehicle.world) {
            throw new CommandException("commands.ride.mount.failure.wrong_dimension");
        }
        if (!rider.startRiding(vehicle, true)) {
            throw new CommandException("commands.ride.mount.failure.generic", rider.getDisplayName(), vehicle.getDisplayName());
        }
        notifyCommandListener(sender, this, "commands.ride.mount.success", rider.getDisplayName(), vehicle.getDisplayName());
    }

    private void dismount(ICommandSender sender, Entity rider) throws CommandException {
        Entity vehicle = rider.getRidingEntity();
        if (vehicle == null) {
            throw new CommandException("commands.ride.not_riding", rider.getDisplayName());
        }
        rider.dismountRidingEntity();
        notifyCommandListener(sender, this, "commands.ride.dismount.success", rider.getDisplayName(), vehicle.getDisplayName());
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 0;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos target) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        return args.length == 2 ? getListOfStringsMatchingLastWord(args, "mount", "dismount") : Collections.emptyList();
    }
}
