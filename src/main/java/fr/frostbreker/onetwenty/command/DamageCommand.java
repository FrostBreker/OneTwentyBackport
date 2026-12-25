package fr.frostbreker.onetwenty.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/** /damage, as in 1.19.4. */
public final class DamageCommand extends CommandBase {
    @Override
    public String getName() {
        return "damage";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "commands.damage.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 2) {
            throw new WrongUsageException(this.getUsage(sender));
        }
        Entity target = getEntity(server, sender, args[0]);
        float amount = (float) parseDouble(args[1], 0.0D);
        DamageKind kind = DamageKind.GENERIC;
        if (args.length > 2) {
            kind = DamageKind.get(new ResourceLocation(args[2]));
            if (kind == null) {
                throw new CommandException("argument.resource.not_found", args[2], "minecraft:damage_type");
            }
        }
        Entity direct = null;
        Entity cause = null;
        Vec3d place = null;
        if (args.length == 7 && args[3].equals("at")) {
            Vec3d here = sender.getPositionVector();
            place = new Vec3d(parseCoordinate(here.x, args[4], true).getResult(), parseCoordinate(here.y, args[5], false).getResult(), parseCoordinate(here.z, args[6], true).getResult());
        } else if ((args.length == 5 || args.length == 7 && args[5].equals("from")) && args[3].equals("by")) {
            direct = getEntity(server, sender, args[4]);
            cause = args.length == 7 ? getEntity(server, sender, args[6]) : direct;
        } else if (args.length > 3) {
            throw new WrongUsageException(this.getUsage(sender));
        }
        if (!target.attackEntityFrom(new CommandDamage(kind, direct, cause, place), amount)) {
            throw new CommandException("commands.damage.invulnerable");
        }
        notifyCommandListener(sender, this, "commands.damage.success", amount, target.getDisplayName());
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 0;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos target) {
        if (args.length == 1 || args.length == 5 && args[3].equals("by") || args.length == 7 && args[5].equals("from")) {
            return getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames());
        }
        if (args.length == 3) {
            return getListOfStringsMatchingLastWord(args, DamageKind.names());
        }
        if (args.length == 4) {
            return getListOfStringsMatchingLastWord(args, "at", "by");
        }
        return args.length == 6 && args[3].equals("by") ? getListOfStringsMatchingLastWord(args, "from") : Collections.emptyList();
    }
}
