package fr.frostbreker.onetwenty.entity;

import fr.frostbreker.onetwenty.entity.custom.CamelEntity;
import fr.frostbreker.onetwenty.entity.custom.ModBoatEntity;
import fr.frostbreker.onetwenty.entity.custom.ModChestBoatEntity;
import fr.frostbreker.onetwenty.entity.custom.SnifferEntity;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.RegistryObject;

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

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
