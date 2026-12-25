package fr.frostbreker.onetwenty.command;

import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The commands that came from 1.19.3 to 1.20. */
@Mod.EventBusSubscriber(modid = Reference.MODID)
public final class ModCommands {
    private ModCommands() {
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        DamageCommand.register(event.getDispatcher());
        RideCommand.register(event.getDispatcher());
        FillBiomeCommand.register(event.getDispatcher());
        ExecuteCommands.register(event.getDispatcher());
    }
}
