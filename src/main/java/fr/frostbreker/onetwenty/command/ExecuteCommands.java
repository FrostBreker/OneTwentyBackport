package fr.frostbreker.onetwenty.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.CommandNode;
import fr.frostbreker.onetwenty.display.InteractionEntity;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.BlockPosArgument;
import net.minecraft.command.arguments.DimensionArgument;
import net.minecraft.command.arguments.EntitySummonArgument;
import net.minecraft.command.arguments.ILocationArgument;
import net.minecraft.command.arguments.SuggestionProviders;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.item.TNTEntity;
import net.minecraft.entity.monster.VexEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.projectile.EvokerFangsEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Function;

/** What /execute learned in 1.19.4: on, summon, positioned over, if loaded and if dimension. */
final class ExecuteCommands {
    private static final SimpleCommandExceptionType FALSE = new SimpleCommandExceptionType(new TranslationTextComponent("commands.execute.conditional.fail"));
    private static final SimpleCommandExceptionType NOT_SUMMONED = new SimpleCommandExceptionType(new TranslationTextComponent("commands.summon.failed"));
    private static final SimpleCommandExceptionType SAME_ID = new SimpleCommandExceptionType(new TranslationTextComponent("commands.summon.failed.uuid"));
    private static final SimpleCommandExceptionType OUTSIDE = new SimpleCommandExceptionType(new TranslationTextComponent("commands.summon.invalidPosition"));

    private ExecuteCommands() {
    }

    /** The game has made its /execute already: what is new goes into it. */
    static void register(CommandDispatcher<CommandSource> dispatcher) {
        CommandNode<CommandSource> execute = dispatcher.getRoot().getChild("execute");
        if (execute == null) {
            return;
        }
        LiteralArgumentBuilder<CommandSource> on = Commands.literal("on");
        relation(on, execute, "owner", ExecuteCommands::owner);
        relation(on, execute, "leasher", entity -> entity instanceof MobEntity ? ((MobEntity) entity).getLeashHolder() : null);
        relation(on, execute, "target", entity -> entity instanceof InteractionEntity ? ((InteractionEntity) entity).last(false) : entity instanceof MobEntity ? ((MobEntity) entity).getTarget() : null);
        relation(on, execute, "attacker", entity -> entity instanceof InteractionEntity ? ((InteractionEntity) entity).last(true)
                : entity instanceof LivingEntity ? ((LivingEntity) entity).getLastHurtByMob() : null);
        relation(on, execute, "vehicle", Entity::getVehicle);
        relation(on, execute, "controller", Entity::getControllingPassenger);
        relation(on, execute, "origin", ExecuteCommands::origin);
        on.then(Commands.literal("passengers").fork(execute, context -> {
            Entity entity = context.getSource().getEntity();
            Collection<CommandSource> sources = new ArrayList<>();
            if (entity != null) {
                for (Entity passenger : entity.getPassengers()) {
                    sources.add(context.getSource().withEntity(passenger));
                }
            }
            return sources;
        }));
        LiteralArgumentBuilder<CommandSource> over = Commands.literal("over");
        for (Heightmap.Type type : new Heightmap.Type[] {Heightmap.Type.WORLD_SURFACE, Heightmap.Type.MOTION_BLOCKING, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, Heightmap.Type.OCEAN_FLOOR}) {
            over.then(Commands.literal(type.getSerializationKey().toLowerCase(Locale.ROOT)).redirect(execute, context -> above(context.getSource(), type)));
        }
        dispatcher.register(Commands.literal("execute").requires(source -> source.hasPermission(2))
                .then(on)
                .then(Commands.literal("positioned").then(over))
                .then(Commands.literal("summon").then(Commands.argument("entity", EntitySummonArgument.id()).suggests(SuggestionProviders.SUMMONABLE_ENTITIES)
                        .redirect(execute, ExecuteCommands::summon)))
                .then(conditions(Commands.literal("if"), execute, true))
                .then(conditions(Commands.literal("unless"), execute, false)));
    }

    private static void relation(LiteralArgumentBuilder<CommandSource> on, CommandNode<CommandSource> execute, String name, Function<Entity, Entity> other) {
        on.then(Commands.literal(name).fork(execute, context -> {
            Entity entity = context.getSource().getEntity();
            Entity found = entity == null ? null : other.apply(entity);
            return found == null || found.removed ? Collections.emptyList() : Collections.singletonList(context.getSource().withEntity(found));
        }));
    }

    @Nullable
    private static Entity owner(Entity entity) {
        return entity instanceof TameableEntity ? ((TameableEntity) entity).getOwner() : null;
    }

    /** The entity that made this one: who shot the arrow, who lit the TNT, who dropped the item. */
    @Nullable
    private static Entity origin(Entity entity) {
        if (entity instanceof ProjectileEntity) {
            return ((ProjectileEntity) entity).getOwner();
        }
        if (entity instanceof TNTEntity) {
            return ((TNTEntity) entity).getOwner();
        }
        if (entity instanceof AreaEffectCloudEntity) {
            return ((AreaEffectCloudEntity) entity).getOwner();
        }
        if (entity instanceof EvokerFangsEntity) {
            return ((EvokerFangsEntity) entity).getOwner();
        }
        if (entity instanceof VexEntity) {
            return ((VexEntity) entity).getOwner();
        }
        if (entity instanceof ItemEntity) {
            UUID thrower = ((ItemEntity) entity).getThrower();
            return thrower == null ? null : ((ServerWorld) entity.level).getEntity(thrower);
        }
        return null;
    }

    private static CommandSource above(CommandSource source, Heightmap.Type type) throws CommandSyntaxException {
        Vector3d place = source.getPosition();
        BlockPos pos = new BlockPos(place);
        if (!source.getLevel().hasChunkAt(pos)) {
            throw BlockPosArgument.ERROR_NOT_LOADED.create();
        }
        return source.withPosition(new Vector3d(place.x, source.getLevel().getHeight(type, pos.getX(), pos.getZ()), place.z));
    }

    private static CommandSource summon(CommandContext<CommandSource> context) throws CommandSyntaxException {
        CommandSource source = context.getSource();
        Vector3d place = source.getPosition();
        if (!World.isInSpawnableBounds(new BlockPos(place))) {
            throw OUTSIDE.create();
        }
        CompoundNBT tag = new CompoundNBT();
        tag.putString("id", EntitySummonArgument.getSummonableEntity(context, "entity").toString());
        ServerWorld level = source.getLevel();
        Entity entity = EntityType.loadEntityRecursive(tag, level, made -> {
            made.moveTo(place.x, place.y, place.z, made.yRot, made.xRot);
            return made;
        });
        if (entity == null) {
            throw NOT_SUMMONED.create();
        }
        if (entity instanceof MobEntity) {
            ((MobEntity) entity).finalizeSpawn(level, level.getCurrentDifficultyAt(entity.blockPosition()), SpawnReason.COMMAND, null, null);
        }
        if (!level.tryAddFreshEntityWithPassengers(entity)) {
            throw SAME_ID.create();
        }
        return source.withEntity(entity);
    }

    private interface Condition {
        boolean test(CommandContext<CommandSource> context) throws CommandSyntaxException;
    }

    private static LiteralArgumentBuilder<CommandSource> conditions(LiteralArgumentBuilder<CommandSource> builder, CommandNode<CommandSource> execute, boolean wanted) {
        return builder
                .then(Commands.literal("loaded").then(condition(Commands.argument("pos", BlockPosArgument.blockPos()), execute, wanted,
                        context -> loaded(context.getSource().getLevel(), context.getArgument("pos", ILocationArgument.class).getBlockPos(context.getSource())))))
                .then(Commands.literal("dimension").then(condition(Commands.argument("dimension", DimensionArgument.dimension()), execute, wanted,
                        context -> DimensionArgument.getDimension(context, "dimension") == context.getSource().getLevel())));
    }

    /** Loaded with its entities, as an anchor or a player does. */
    private static boolean loaded(ServerWorld level, BlockPos pos) {
        return level.isInWorldBounds(pos) && level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null && level.getChunkSource().isEntityTickingChunk(new ChunkPos(pos));
    }

    private static ArgumentBuilder<CommandSource, ?> condition(ArgumentBuilder<CommandSource, ?> builder, CommandNode<CommandSource> execute, boolean wanted, Condition condition) {
        return builder.fork(execute, context -> condition.test(context) == wanted ? Collections.singletonList(context.getSource()) : Collections.emptyList())
                .executes(context -> {
                    if (condition.test(context) != wanted) {
                        throw FALSE.create();
                    }
                    context.getSource().sendSuccess(new TranslationTextComponent("commands.execute.conditional.pass"), false);
                    return 1;
                });
    }
}
