package fr.frostbreker.onetwenty.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.CommandNode;
import fr.frostbreker.onetwenty.display.InteractionEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.commands.arguments.EntitySummonArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Coordinates;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Function;

/** What /execute learned in 1.19.4: on, summon, positioned over, if loaded and if dimension. */
final class ExecuteCommands {
    private static final SimpleCommandExceptionType FALSE = new SimpleCommandExceptionType(new TranslatableComponent("commands.execute.conditional.fail"));
    private static final SimpleCommandExceptionType NOT_SUMMONED = new SimpleCommandExceptionType(new TranslatableComponent("commands.summon.failed"));
    private static final SimpleCommandExceptionType SAME_ID = new SimpleCommandExceptionType(new TranslatableComponent("commands.summon.failed.uuid"));
    private static final SimpleCommandExceptionType OUTSIDE = new SimpleCommandExceptionType(new TranslatableComponent("commands.summon.invalidPosition"));

    private ExecuteCommands() {
    }

    /** The game has made its /execute already: what is new goes into it. */
    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        CommandNode<CommandSourceStack> execute = dispatcher.getRoot().getChild("execute");
        if (execute == null) {
            return;
        }
        LiteralArgumentBuilder<CommandSourceStack> on = Commands.literal("on");
        relation(on, execute, "owner", ExecuteCommands::owner);
        relation(on, execute, "leasher", entity -> entity instanceof Mob ? ((Mob) entity).getLeashHolder() : null);
        relation(on, execute, "target", entity -> entity instanceof InteractionEntity ? ((InteractionEntity) entity).last(false) : entity instanceof Mob ? ((Mob) entity).getTarget() : null);
        relation(on, execute, "attacker", entity -> entity instanceof InteractionEntity ? ((InteractionEntity) entity).last(true)
                : entity instanceof LivingEntity ? ((LivingEntity) entity).getLastHurtByMob() : null);
        relation(on, execute, "vehicle", Entity::getVehicle);
        relation(on, execute, "controller", Entity::getControllingPassenger);
        relation(on, execute, "origin", ExecuteCommands::origin);
        on.then(Commands.literal("passengers").fork(execute, context -> {
            Entity entity = context.getSource().getEntity();
            Collection<CommandSourceStack> sources = new ArrayList<>();
            if (entity != null) {
                for (Entity passenger : entity.getPassengers()) {
                    sources.add(context.getSource().withEntity(passenger));
                }
            }
            return sources;
        }));
        LiteralArgumentBuilder<CommandSourceStack> over = Commands.literal("over");
        for (Heightmap.Types type : new Heightmap.Types[] {Heightmap.Types.WORLD_SURFACE, Heightmap.Types.MOTION_BLOCKING, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Heightmap.Types.OCEAN_FLOOR}) {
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

    private static void relation(LiteralArgumentBuilder<CommandSourceStack> on, CommandNode<CommandSourceStack> execute, String name, Function<Entity, Entity> other) {
        on.then(Commands.literal(name).fork(execute, context -> {
            Entity entity = context.getSource().getEntity();
            Entity found = entity == null ? null : other.apply(entity);
            return found == null || found.isRemoved() ? Collections.emptyList() : Collections.singletonList(context.getSource().withEntity(found));
        }));
    }

    @Nullable
    private static Entity owner(Entity entity) {
        return entity instanceof OwnableEntity ? ((OwnableEntity) entity).getOwner() : null;
    }

    /** The entity that made this one: who shot the arrow, who lit the TNT, who dropped the item. */
    @Nullable
    private static Entity origin(Entity entity) {
        if (entity instanceof Projectile) {
            return ((Projectile) entity).getOwner();
        }
        if (entity instanceof PrimedTnt) {
            return ((PrimedTnt) entity).getOwner();
        }
        if (entity instanceof AreaEffectCloud) {
            return ((AreaEffectCloud) entity).getOwner();
        }
        if (entity instanceof EvokerFangs) {
            return ((EvokerFangs) entity).getOwner();
        }
        if (entity instanceof Vex) {
            return ((Vex) entity).getOwner();
        }
        if (entity instanceof ItemEntity) {
            UUID thrower = ((ItemEntity) entity).getThrower();
            return thrower == null ? null : ((ServerLevel) entity.level).getEntity(thrower);
        }
        return null;
    }

    private static CommandSourceStack above(CommandSourceStack source, Heightmap.Types type) throws CommandSyntaxException {
        Vec3 place = source.getPosition();
        BlockPos pos = new BlockPos(place);
        if (!source.getLevel().hasChunkAt(pos)) {
            throw BlockPosArgument.ERROR_NOT_LOADED.create();
        }
        return source.withPosition(new Vec3(place.x, source.getLevel().getHeight(type, pos.getX(), pos.getZ()), place.z));
    }

    private static CommandSourceStack summon(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        Vec3 place = source.getPosition();
        if (!Level.isInSpawnableBounds(new BlockPos(place))) {
            throw OUTSIDE.create();
        }
        CompoundTag tag = new CompoundTag();
        tag.putString("id", EntitySummonArgument.getSummonableEntity(context, "entity").toString());
        ServerLevel level = source.getLevel();
        Entity entity = EntityType.loadEntityRecursive(tag, level, made -> {
            made.moveTo(place.x, place.y, place.z, made.getYRot(), made.getXRot());
            return made;
        });
        if (entity == null) {
            throw NOT_SUMMONED.create();
        }
        if (entity instanceof Mob) {
            ((Mob) entity).finalizeSpawn(level, level.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.COMMAND, null, null);
        }
        if (!level.tryAddFreshEntityWithPassengers(entity)) {
            throw SAME_ID.create();
        }
        return source.withEntity(entity);
    }

    private interface Condition {
        boolean test(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> conditions(LiteralArgumentBuilder<CommandSourceStack> builder, CommandNode<CommandSourceStack> execute, boolean wanted) {
        return builder
                .then(Commands.literal("loaded").then(condition(Commands.argument("pos", BlockPosArgument.blockPos()), execute, wanted,
                        context -> loaded(context.getSource().getLevel(), context.getArgument("pos", Coordinates.class).getBlockPos(context.getSource())))))
                .then(Commands.literal("dimension").then(condition(Commands.argument("dimension", DimensionArgument.dimension()), execute, wanted,
                        context -> DimensionArgument.getDimension(context, "dimension") == context.getSource().getLevel())));
    }

    /** Loaded with its entities, as an anchor or a player does. */
    private static boolean loaded(ServerLevel level, BlockPos pos) {
        return level.isInWorldBounds(pos) && level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null && level.isPositionEntityTicking(pos);
    }

    private static ArgumentBuilder<CommandSourceStack, ?> condition(ArgumentBuilder<CommandSourceStack, ?> builder, CommandNode<CommandSourceStack> execute, boolean wanted, Condition condition) {
        return builder.fork(execute, context -> condition.test(context) == wanted ? Collections.singletonList(context.getSource()) : Collections.emptyList())
                .executes(context -> {
                    if (condition.test(context) != wanted) {
                        throw FALSE.create();
                    }
                    context.getSource().sendSuccess(new TranslatableComponent("commands.execute.conditional.pass"), false);
                    return 1;
                });
    }
}
