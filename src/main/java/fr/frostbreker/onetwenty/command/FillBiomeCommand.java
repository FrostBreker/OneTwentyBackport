package fr.frostbreker.onetwenty.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import fr.frostbreker.onetwenty.mixin.BiomeContainerAccessor;
import fr.frostbreker.onetwenty.rule.WorldRules;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.ISuggestionProvider;
import net.minecraft.command.arguments.BlockPosArgument;
import net.minecraft.command.arguments.ResourceLocationArgument;
import net.minecraft.network.play.server.SChunkDataPacket;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeContainer;
import net.minecraft.world.biome.ColumnFuzzedBiomeMagnifier;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.server.ServerWorld;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** /fillbiome, as in 1.19.3. */
final class FillBiomeCommand {
    private static final SimpleCommandExceptionType NOT_LOADED = new SimpleCommandExceptionType(new TranslationTextComponent("argument.pos.unloaded"));
    private static final Dynamic2CommandExceptionType TOO_BIG = new Dynamic2CommandExceptionType(
            (most, size) -> new TranslationTextComponent("commands.fillbiome.toobig", most, size));
    private static final DynamicCommandExceptionType UNKNOWN = new DynamicCommandExceptionType(name -> new TranslationTextComponent("argument.resource.not_found", name, "minecraft:worldgen/biome"));

    private FillBiomeCommand() {
    }

    static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("fillbiome").requires(source -> source.hasPermission(2))
                .then(Commands.argument("from", BlockPosArgument.blockPos())
                        .then(Commands.argument("to", BlockPosArgument.blockPos())
                                .then(Commands.argument("biome", ResourceLocationArgument.id())
                                        .suggests((context, builder) -> ISuggestionProvider.suggestResource(biomes(context.getSource().getLevel()).keySet(), builder))
                                        .executes(context -> fill(context, old -> true))
                                        .then(Commands.literal("replace")
                                                .then(Commands.argument("filter", ResourceLocationArgument.id())
                                                        .executes(context -> fill(context, biome(context, "filter")::equals))))))));
    }

    private static Registry<Biome> biomes(ServerWorld level) {
        return level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY);
    }

    /** Biomes come in cubes of four blocks. */
    private static BlockPos corner(BlockPos pos) {
        return new BlockPos(pos.getX() & ~3, pos.getY() & ~3, pos.getZ() & ~3);
    }

    private static Biome biome(CommandContext<CommandSource> context, String argument) throws CommandSyntaxException {
        ResourceLocation name = ResourceLocationArgument.getId(context, argument);
        Biome biome = biomes(context.getSource().getLevel()).get(name);
        if (biome == null) {
            throw UNKNOWN.create(name);
        }
        return biome;
    }

    private static int fill(CommandContext<CommandSource> context, Predicate<Biome> filter) throws CommandSyntaxException {
        ServerWorld level = context.getSource().getLevel();
        BlockPos from = corner(BlockPosArgument.getLoadedBlockPos(context, "from"));
        BlockPos to = corner(BlockPosArgument.getLoadedBlockPos(context, "to"));
        MutableBoundingBox box = MutableBoundingBox.createProper(from.getX(), from.getY(), from.getZ(), to.getX(), to.getY(), to.getZ());
        Biome biome = biome(context, "biome");
        int most = level.getGameRules().getInt(WorldRules.BLOCK_LIMIT);
        long size = (long) box.getXSpan() * box.getYSpan() * box.getZSpan();
        if (size > most) {
            throw TOO_BIG.create(most, size);
        }
        List<Chunk> chunks = new ArrayList<>();
        for (int z = box.z0 >> 4; z <= box.z1 >> 4; z++) {
            for (int x = box.x0 >> 4; x <= box.x1 >> 4; x++) {
                Chunk chunk = (Chunk) level.getChunk(x, z, ChunkStatus.FULL, false);
                if (chunk == null) {
                    throw NOT_LOADED.create();
                }
                chunks.add(chunk);
            }
        }
        int changed = 0;
        // The overworld of this version only looks at the biome of the bottom: there, a column changes as a whole.
        boolean columns = level.dimensionType().getBiomeZoomer() == ColumnFuzzedBiomeMagnifier.INSTANCE;
        for (Chunk chunk : chunks) {
            BiomeContainer container = chunk.getBiomes();
            if (container == null) {
                continue;
            }
            Biome[] biomes = ((BiomeContainerAccessor) container).onetwenty$getBiomes();
            for (int i = 0; i < biomes.length; i++) {
                int y = i >> 4 << 2;
                BlockPos pos = new BlockPos(chunk.getPos().getMinBlockX() + ((i & 3) << 2), columns ? box.y0 : y, chunk.getPos().getMinBlockZ() + ((i >> 2 & 3) << 2));
                if (box.isInside(pos) && filter.test(biomes[i])) {
                    biomes[i] = biome;
                    changed += y >= box.y0 && y <= box.y1 ? 1 : 0;
                }
            }
            chunk.setUnsaved(true);
            SChunkDataPacket packet = new SChunkDataPacket(chunk, 65535);
            level.getChunkSource().chunkMap.getPlayers(chunk.getPos(), false).forEach(player -> player.connection.send(packet));
        }
        context.getSource().sendSuccess(new TranslationTextComponent("commands.fillbiome.success.count", changed,
                box.x0, box.y0, box.z0, box.x1, box.y1, box.z1), true);
        return changed;
    }
}
