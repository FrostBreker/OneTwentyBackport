package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.display.EntityDisplay;
import fr.frostbreker.onetwenty.display.EntityInteraction;
import fr.frostbreker.onetwenty.entity.EntityBoat120;
import fr.frostbreker.onetwenty.entity.EntityCamel;
import fr.frostbreker.onetwenty.entity.EntityChestBoat120;
import fr.frostbreker.onetwenty.entity.EntitySniffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.minecraftforge.fml.common.registry.EntityRegistry;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModEntities {
    private ModEntities() {}

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        event.getRegistry().registerAll(
                EntityEntryBuilder.create().entity(EntityCamel.class).id(OneTwentyMod.id("camel"), 0)
                        .name("camel").tracker(64, 3, true).egg(0xFCC369, 0xCB9337).build(),
                EntityEntryBuilder.create().entity(EntitySniffer.class).id(OneTwentyMod.id("sniffer"), 1)
                        .name("sniffer").tracker(64, 3, true).egg(0x871E09, 0x25AB70).build(),
                EntityEntryBuilder.create().entity(EntityBoat120.class).id(OneTwentyMod.id("boat"), 2)
                        .name("onetwenty.mod_boat").tracker(80, 3, true).build(),
                EntityEntryBuilder.create().entity(EntityChestBoat120.class).id(OneTwentyMod.id("chest_boat"), 3)
                        .name("onetwenty.mod_chest_boat").tracker(80, 3, true).build(),
                EntityEntryBuilder.create().entity(EntityDisplay.OfBlock.class).id(OneTwentyMod.id("block_display"), 4)
                        .name("onetwenty.block_display").tracker(160, 1, false).build(),
                EntityEntryBuilder.create().entity(EntityDisplay.OfItem.class).id(OneTwentyMod.id("item_display"), 5)
                        .name("onetwenty.item_display").tracker(160, 1, false).build(),
                EntityEntryBuilder.create().entity(EntityDisplay.OfText.class).id(OneTwentyMod.id("text_display"), 6)
                        .name("onetwenty.text_display").tracker(160, 1, false).build(),
                EntityEntryBuilder.create().entity(EntityInteraction.class).id(OneTwentyMod.id("interaction"), 7)
                        .name("onetwenty.interaction").tracker(160, 1, false).build()
        );
        // The game has these eggs since 1.19.3.
        EntityRegistry.registerEgg(new ResourceLocation("villager_golem"), 0xDBCDC1, 0x74A332);
        EntityRegistry.registerEgg(new ResourceLocation("snowman"), 0xD9F2F2, 0x81A4A4);
    }
}
