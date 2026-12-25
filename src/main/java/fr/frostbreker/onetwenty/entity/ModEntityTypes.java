package fr.frostbreker.onetwenty.entity;

import fr.frostbreker.onetwenty.display.DisplayEntity;
import fr.frostbreker.onetwenty.display.InteractionEntity;
import fr.frostbreker.onetwenty.entity.custom.CamelEntity;
import fr.frostbreker.onetwenty.entity.custom.ModBoatEntity;
import fr.frostbreker.onetwenty.entity.custom.ModChestBoatEntity;
import fr.frostbreker.onetwenty.entity.custom.SnifferEntity;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.EntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModEntityTypes {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, Reference.MODID);

    public static final RegistryObject<EntityType<ModBoatEntity>> MOD_BOAT =
            ENTITY_TYPES.register("mod_boat", () -> EntityType.Builder.<ModBoatEntity>of(ModBoatEntity::new, EntityClassification.MISC)
                    .sized(1.375f, 0.5625f)
                    .clientTrackingRange(10)
                    .build("mod_boat"));

    public static final RegistryObject<EntityType<ModChestBoatEntity>> MOD_CHEST_BOAT =
            ENTITY_TYPES.register("mod_chest_boat", () -> EntityType.Builder.<ModChestBoatEntity>of(ModChestBoatEntity::new, EntityClassification.MISC)
                    .sized(1.375f, 0.5625f)
                    .clientTrackingRange(10)
                    .build("mod_chest_boat"));

    public static final RegistryObject<EntityType<CamelEntity>> CAMEL =
            ENTITY_TYPES.register("camel", () -> EntityType.Builder.of(CamelEntity::new, EntityClassification.CREATURE)
                    .sized(1.7f, 2.375f)
                    .clientTrackingRange(10)
                    .build("camel"));

    public static final RegistryObject<EntityType<SnifferEntity>> SNIFFER =
            ENTITY_TYPES.register("sniffer", () -> EntityType.Builder.of(SnifferEntity::new, EntityClassification.CREATURE)
                    .sized(1.9f, 1.75f)
                    .clientTrackingRange(10)
                    .build("sniffer"));

    public static final RegistryObject<EntityType<DisplayEntity>> BLOCK_DISPLAY = display("block_display", DisplayEntity.Kind.BLOCK);
    public static final RegistryObject<EntityType<DisplayEntity>> ITEM_DISPLAY = display("item_display", DisplayEntity.Kind.ITEM);
    public static final RegistryObject<EntityType<DisplayEntity>> TEXT_DISPLAY = display("text_display", DisplayEntity.Kind.TEXT);

    public static final RegistryObject<EntityType<InteractionEntity>> INTERACTION =
            ENTITY_TYPES.register("interaction", () -> EntityType.Builder.<InteractionEntity>of(InteractionEntity::new, EntityClassification.MISC)
                    .sized(0.0f, 0.0f)
                    .clientTrackingRange(10)
                    .build("interaction"));

    private static RegistryObject<EntityType<DisplayEntity>> display(String name, DisplayEntity.Kind kind) {
        return ENTITY_TYPES.register(name, () -> EntityType.Builder.<DisplayEntity>of((type, level) -> new DisplayEntity(kind, type, level), EntityClassification.MISC)
                .sized(0.0f, 0.0f)
                .clientTrackingRange(10)
                .updateInterval(1)
                .build(name));
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
