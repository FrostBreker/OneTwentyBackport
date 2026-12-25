package fr.frostbreker.onetwenty.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandResultStats;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.network.play.server.SPacketChunkData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/** /fillbiome, as in 1.19.3. A column has only one biome in this version, whatever the height of the box. */
public final class FillBiomeCommand extends CommandBase {
    /** The most blocks that a command may change, like /fill. */
    private static final int MOST = 32768;

    @Override
    public String getName() {
        return "fillbiome";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "commands.fillbiome.usage";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    private static Biome biome(String name) throws CommandException {
        Biome biome = ForgeRegistries.BIOMES.containsKey(new ResourceLocation(name)) ? ForgeRegistries.BIOMES.getValue(new ResourceLocation(name)) : null;
        if (biome == null) {
            throw new CommandException("argument.resource.not_found", name, "minecraft:worldgen/biome");
        }
        return biome;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 7 && !(args.length == 9 && args[7].equals("replace"))) {
            throw new WrongUsageException(this.getUsage(sender));
        }
        BlockPos from = parseBlockPos(sender, args, 0, false);
        BlockPos to = parseBlockPos(sender, args, 3, false);
        Biome biome = biome(args[6]);
        Biome old = args.length == 9 ? biome(args[8]) : null;
        BlockPos min = new BlockPos(Math.min(from.getX(), to.getX()), Math.min(from.getY(), to.getY()), Math.min(from.getZ(), to.getZ()));
        BlockPos max = new BlockPos(Math.max(from.getX(), to.getX()), Math.max(from.getY(), to.getY()), Math.max(from.getZ(), to.getZ()));
        long size = (max.getX() - min.getX() + 1L) * (max.getY() - min.getY() + 1L) * (max.getZ() - min.getZ() + 1L);
        if (size > MOST) {
            throw new CommandException("commands.fillbiome.toobig", MOST, size);
        }
        WorldServer world = (WorldServer) sender.getEntityWorld();
        for (int x = min.getX() >> 4; x <= max.getX() >> 4; x++) {
            for (int z = min.getZ() >> 4; z <= max.getZ() >> 4; z++) {
                if (world.getChunkProvider().getLoadedChunk(x, z) == null) {
                    throw new CommandException("argument.pos.unloaded");
                }
            }
        }
        int changed = 0;
        for (int x = min.getX() >> 4; x <= max.getX() >> 4; x++) {
            for (int z = min.getZ() >> 4; z <= max.getZ() >> 4; z++) {
                changed += fill(world, world.getChunk(x, z), min, max, biome, old);
            }
        }
        notifyCommandListener(sender, this, "commands.fillbiome.success.count", changed, min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ());
        sender.setCommandStat(CommandResultStats.Type.AFFECTED_BLOCKS, changed);
    }

    private static int fill(WorldServer world, Chunk chunk, BlockPos min, BlockPos max, Biome biome, @Nullable Biome old) {
        int changed = 0;
        for (int x = Math.max(min.getX(), chunk.x << 4); x <= Math.min(max.getX(), (chunk.x << 4) + 15); x++) {
            for (int z = Math.max(min.getZ(), chunk.z << 4); z <= Math.min(max.getZ(), (chunk.z << 4) + 15); z++) {
                if (old == null || chunk.getBiome(new BlockPos(x, 0, z), world.getBiomeProvider()) == old) {
                    chunk.getBiomeArray()[(z & 15) << 4 | x & 15] = (byte) Biome.getIdForBiome(biome);
                    changed++;
                }
            }
        }
        if (changed > 0) {
            chunk.markDirty();
            PlayerChunkMapEntry watched = world.getPlayerChunkMap().getEntry(chunk.x, chunk.z);
            if (watched != null) {
                watched.sendPacket(new SPacketChunkData(chunk, 65535));
            }
        }
        return changed;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos target) {
        if (args.length <= 3) {
            return getTabCompletionCoordinate(args, 0, target);
        }
        if (args.length <= 6) {
            return getTabCompletionCoordinate(args, 3, target);
        }
        if (args.length == 7 || args.length == 9) {
            return getListOfStringsMatchingLastWord(args, ForgeRegistries.BIOMES.getKeys());
        }
        return args.length == 8 ? getListOfStringsMatchingLastWord(args, "replace") : Collections.emptyList();
    }
}
