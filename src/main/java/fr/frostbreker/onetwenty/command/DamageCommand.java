package fr.frostbreker.onetwenty.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** /damage, as in 1.19.4. */
final class DamageCommand {
    private static final SimpleCommandExceptionType INVULNERABLE = new SimpleCommandExceptionType(new TranslatableComponent("commands.damage.invulnerable"));
    private static final DynamicCommandExceptionType UNKNOWN = new DynamicCommandExceptionType(name -> new TranslatableComponent("argument.resource.not_found", name, "minecraft:damage_type"));

    private DamageCommand() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("damage").requires(source -> source.hasPermission(2))
                .then(Commands.argument("target", EntityArgument.entity())
                        .then(Commands.argument("amount", FloatArgumentType.floatArg(0.0F))
                                .executes(context -> hurt(context, new CommandDamage(DamageKind.GENERIC, null, null, null)))
                                .then(Commands.argument("damageType", ResourceLocationArgument.id())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(DamageKind.names(), builder))
                                        .executes(context -> hurt(context, new CommandDamage(kind(context), null, null, null)))
                                        .then(Commands.literal("at")
                                                .then(Commands.argument("location", Vec3Argument.vec3())
                                                        .executes(context -> hurt(context, new CommandDamage(kind(context), null, null, Vec3Argument.getVec3(context, "location"))))))
                                        .then(Commands.literal("by")
                                                .then(Commands.argument("entity", EntityArgument.entity())
                                                        .executes(context -> {
                                                            Entity entity = EntityArgument.getEntity(context, "entity");
                                                            return hurt(context, new CommandDamage(kind(context), entity, entity, null));
                                                        })
                                                        .then(Commands.literal("from")
                                                                .then(Commands.argument("cause", EntityArgument.entity())
                                                                        .executes(context -> hurt(context, new CommandDamage(kind(context),
                                                                                EntityArgument.getEntity(context, "entity"), EntityArgument.getEntity(context, "cause"), null)))))))))));
    }

    private static DamageKind kind(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ResourceLocation name = ResourceLocationArgument.getId(context, "damageType");
        DamageKind kind = DamageKind.get(name);
        if (kind == null) {
            throw UNKNOWN.create(name);
        }
        return kind;
    }

    private static int hurt(CommandContext<CommandSourceStack> context, CommandDamage damage) throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        float amount = FloatArgumentType.getFloat(context, "amount");
        if (!target.hurt(damage, amount)) {
            throw INVULNERABLE.create();
        }
        context.getSource().sendSuccess(new TranslatableComponent("commands.damage.success", amount, target.getDisplayName()), true);
        return 1;
    }
}
