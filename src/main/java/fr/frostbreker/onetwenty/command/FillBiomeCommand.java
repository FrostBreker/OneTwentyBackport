package fr.frostbreker.onetwenty.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import fr.frostbreker.onetwenty.rule.WorldRules;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.ResourceOrTagLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** /fillbiome, as in 1.19.3. */
final class FillBiomeCommand {
    private static final SimpleCommandExceptionType NOT_LOADED = new SimpleCommandExceptionType(Component.translatable("argument.pos.unloaded"));
    private static final Dynamic2CommandExceptionType TOO_BIG = new Dynamic2CommandExceptionType(
            (most, size) -> Component.translatable("commands.fillbiome.toobig", most, size));
    private static final DynamicCommandExceptionType UNKNOWN = new DynamicCommandExceptionType(name -> Component.translatable("argument.resource.not_found", name, "minecraft:worldgen/biome"));

    private FillBiomeCommand() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("fillbiome").requires(source -> source.hasPermission(2))
                .then(Commands.argument("from", BlockPosArgument.blockPos())
                        .then(Commands.argument("to", BlockPosArgument.blockPos())
                                .then(Commands.argument("biome", ResourceLocationArgument.id())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(biomes(context.getSource().getLevel()).keySet(), builder))
                                        .executes(context -> fill(context, holder -> true))
                                        .then(Commands.literal("replace")
                                                .then(Commands.argument("filter", ResourceOrTagLocationArgument.resourceOrTag(Registry.BIOME_REGISTRY))
                                                        .executes(context -> fill(context, ResourceOrTagLocationArgument.getRegistryType(context, "filter", Registry.BIOME_REGISTRY, UNKNOWN)))))))));
    }

    private static Registry<Biome> biomes(ServerLevel level) {
        return level.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY);
    }

    /** Biomes come in cubes of four blocks. */
    private static BlockPos corner(BlockPos pos) {
        return new BlockPos(pos.getX() & ~3, pos.getY() & ~3, pos.getZ() & ~3);
    }

    private static int fill(CommandContext<CommandSourceStack> context, Predicate<Holder<Biome>> filter) throws CommandSyntaxException {
        ServerLevel level = context.getSource().getLevel();
        BoundingBox box = BoundingBox.fromCorners(corner(BlockPosArgument.getLoadedBlockPos(context, "from")), corner(BlockPosArgument.getLoadedBlockPos(context, "to")));
        ResourceLocation name = ResourceLocationArgument.getId(context, "biome");
        Optional<Holder<Biome>> biome = biomes(level).getHolder(ResourceKey.create(Registry.BIOME_REGISTRY, name));
        if (!biome.isPresent()) {
            throw UNKNOWN.create(name);
        }
        int most = level.getGameRules().getInt(WorldRules.BLOCK_LIMIT);
        long size = (long) box.getXSpan() * box.getYSpan() * box.getZSpan();
        if (size > most) {
            throw TOO_BIG.create(most, size);
        }
        List<LevelChunk> chunks = new ArrayList<>();
        for (int z = box.minZ() >> 4; z <= box.maxZ() >> 4; z++) {
            for (int x = box.minX() >> 4; x <= box.maxX() >> 4; x++) {
                LevelChunk chunk = (LevelChunk) level.getChunk(x, z, ChunkStatus.FULL, false);
                if (chunk == null) {
                    throw NOT_LOADED.create();
                }
                chunks.add(chunk);
            }
        }
        int[] changed = {0};
        for (LevelChunk chunk : chunks) {
            chunk.fillBiomesFromNoise((x, y, z, sampler) -> {
                Holder<Biome> old = chunk.getNoiseBiome(x, y, z);
                if (box.isInside(new BlockPos(x << 2, y << 2, z << 2)) && filter.test(old)) {
                    changed[0]++;
                    return biome.get();
                }
                return old;
            }, level.getChunkSource().randomState().sampler());
            chunk.setUnsaved(true);
            ClientboundLevelChunkWithLightPacket packet = new ClientboundLevelChunkWithLightPacket(chunk, level.getLightEngine(), null, null, true);
            for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(chunk.getPos(), false)) {
                player.connection.send(packet);
            }
        }
        context.getSource().sendSuccess(Component.translatable("commands.fillbiome.success.count", changed[0],
                box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()), true);
        return changed[0];
    }
}
