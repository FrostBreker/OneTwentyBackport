package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.EntityCamel;
import fr.frostbreker.onetwenty.entity.EntitySniffer;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModEntities {
    private ModEntities() {}

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        event.getRegistry().registerAll(
                EntityEntryBuilder.create().entity(EntityCamel.class).id(OneTwentyMod.id("camel"), 0)
                        .name("camel").tracker(64, 3, true).egg(0xFCC369, 0xCB9337).build(),
                EntityEntryBuilder.create().entity(EntitySniffer.class).id(OneTwentyMod.id("sniffer"), 1)
                        .name("sniffer").tracker(64, 3, true).egg(0x871E09, 0x25AB70).build()
        );
    }
}
