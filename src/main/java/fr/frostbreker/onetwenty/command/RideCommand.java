package fr.frostbreker.onetwenty.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** /ride, as in 1.19.4. */
final class RideCommand {
    private static final DynamicCommandExceptionType NOT_RIDING = new DynamicCommandExceptionType(rider -> new TranslatableComponent("commands.ride.not_riding", rider));
    private static final Dynamic2CommandExceptionType ALREADY_RIDING = new Dynamic2CommandExceptionType(
            (rider, vehicle) -> new TranslatableComponent("commands.ride.already_riding", rider, vehicle));
    private static final Dynamic2CommandExceptionType FAILED = new Dynamic2CommandExceptionType(
            (rider, vehicle) -> new TranslatableComponent("commands.ride.mount.failure.generic", rider, vehicle));
    private static final SimpleCommandExceptionType PLAYER = new SimpleCommandExceptionType(new TranslatableComponent("commands.ride.mount.failure.cant_ride_players"));
    private static final SimpleCommandExceptionType LOOP = new SimpleCommandExceptionType(new TranslatableComponent("commands.ride.mount.failure.loop"));
    private static final SimpleCommandExceptionType OTHER_WORLD = new SimpleCommandExceptionType(new TranslatableComponent("commands.ride.mount.failure.wrong_dimension"));

    private RideCommand() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ride").requires(source -> source.hasPermission(2))
                .then(Commands.argument("target", EntityArgument.entity())
                        .then(Commands.literal("mount")
                                .then(Commands.argument("vehicle", EntityArgument.entity())
                                        .executes(context -> mount(context.getSource(), EntityArgument.getEntity(context, "target"), EntityArgument.getEntity(context, "vehicle")))))
                        .then(Commands.literal("dismount")
                                .executes(context -> dismount(context.getSource(), EntityArgument.getEntity(context, "target"))))));
    }

    private static int mount(CommandSourceStack source, Entity rider, Entity vehicle) throws CommandSyntaxException {
        if (rider.getVehicle() != null) {
            throw ALREADY_RIDING.create(rider.getDisplayName(), rider.getVehicle().getDisplayName());
        }
        if (vehicle instanceof Player) {
            throw PLAYER.create();
        }
        if (rider == vehicle || rider.hasIndirectPassenger(vehicle)) {
            throw LOOP.create();
        }
        if (rider.level != vehicle.level) {
            throw OTHER_WORLD.create();
        }
        if (!rider.startRiding(vehicle, true)) {
            throw FAILED.create(rider.getDisplayName(), vehicle.getDisplayName());
        }
        source.sendSuccess(new TranslatableComponent("commands.ride.mount.success", rider.getDisplayName(), vehicle.getDisplayName()), true);
        return 1;
    }

    private static int dismount(CommandSourceStack source, Entity rider) throws CommandSyntaxException {
        Entity vehicle = rider.getVehicle();
        if (vehicle == null) {
            throw NOT_RIDING.create(rider.getDisplayName());
        }
        rider.stopRiding();
        source.sendSuccess(new TranslatableComponent("commands.ride.dismount.success", rider.getDisplayName(), vehicle.getDisplayName()), true);
        return 1;
    }
}
