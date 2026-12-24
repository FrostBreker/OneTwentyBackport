package fr.frostbreker.onetwenty.objects.blocks;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.objects.blocks.custom.chiseledbookshelf.ChiseledBookShelfBlockEntity2;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, OneTwentyMod.MOD_ID);

    public static final RegistryObject<BlockEntityType<ChiseledBookShelfBlockEntity2>> CHISELED_BOOKSHELF =
            BLOCK_ENTITIES.register("chiseled_bookshelf", () ->
                    BlockEntityType.Builder.of(ChiseledBookShelfBlockEntity2::new,
                            ModBlocks.CHISELED_BOOKSHELF.get()).build(null));

    public static final RegistryObject<BlockEntityType<ModSignBlockEntity>> SIGN_BLOCK_ENTITIES =
            BLOCK_ENTITIES.register("sign_block_entity", () ->
                    BlockEntityType.Builder.of(ModSignBlockEntity::new,
                            ModBlocks.CHERRY_WALL_SIGN.get(),
                            ModBlocks.CHERRY_SIGN.get(),
                            ModBlocks.BAMBOO_WALL_SIGN.get(),
                            ModBlocks.BAMBOO_SIGN.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<ModHangingSignBlockEntity>> HANGING_SIGN_BLOCK_ENTITIES =
            BLOCK_ENTITIES.register("hanging_sign_block_entity", () ->
                    BlockEntityType.Builder.of(ModHangingSignBlockEntity::new,
                            ModBlocks.OAK_HANGING_SIGN.get(), ModBlocks.OAK_WALL_HANGING_SIGN.get(),
                            ModBlocks.SPRUCE_HANGING_SIGN.get(), ModBlocks.SPRUCE_WALL_HANGING_SIGN.get(),
                            ModBlocks.BIRCH_HANGING_SIGN.get(), ModBlocks.BIRCH_WALL_HANGING_SIGN.get(),
                            ModBlocks.JUNGLE_HANGING_SIGN.get(), ModBlocks.JUNGLE_WALL_HANGING_SIGN.get(),
                            ModBlocks.ACACIA_HANGING_SIGN.get(), ModBlocks.ACACIA_WALL_HANGING_SIGN.get(),
                            ModBlocks.DARK_OAK_HANGING_SIGN.get(), ModBlocks.DARK_OAK_WALL_HANGING_SIGN.get(),
                            ModBlocks.MANGROVE_HANGING_SIGN.get(), ModBlocks.MANGROVE_WALL_HANGING_SIGN.get(),
                            ModBlocks.CRIMSON_HANGING_SIGN.get(), ModBlocks.CRIMSON_WALL_HANGING_SIGN.get(),
                            ModBlocks.WARPED_HANGING_SIGN.get(), ModBlocks.WARPED_WALL_HANGING_SIGN.get(),
                            ModBlocks.BAMBOO_HANGING_SIGN.get(), ModBlocks.BAMBOO_WALL_HANGING_SIGN.get(),
                            ModBlocks.CHERRY_HANGING_SIGN.get(), ModBlocks.CHERRY_WALL_HANGING_SIGN.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<SuspiciousBlockEntity>> SUSPICIOUS_BLOCK =
            BLOCK_ENTITIES.register("suspicious_block", () ->
                    BlockEntityType.Builder.of(SuspiciousBlockEntity::new,
                            ModBlocks.SUSPICIOUS_SAND.get(),
                            ModBlocks.SUSPICIOUS_GRAVEL.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<DecoratedPotBlockEntity>> DECORATED_POT =
            BLOCK_ENTITIES.register("decorated_pot", () ->
                    BlockEntityType.Builder.of(DecoratedPotBlockEntity::new,
                            ModBlocks.DECORATED_POT.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<CalibratedSculkSensorBlockEntity>> CALIBRATED_SCULK_SENSOR =
            BLOCK_ENTITIES.register("calibrated_sculk_sensor", () ->
                    BlockEntityType.Builder.of(CalibratedSculkSensorBlockEntity::new,
                            ModBlocks.CALIBRATED_SCULK_SENSOR.get()
                    ).build(null));

    public static final RegistryObject<BlockEntityType<PiglinHeadBlockEntity>> PIGLIN_HEAD =
            BLOCK_ENTITIES.register("piglin_head", () ->
                    BlockEntityType.Builder.of(PiglinHeadBlockEntity::new,
                            ModBlocks.PIGLIN_HEAD.get(), ModBlocks.PIGLIN_WALL_HEAD.get()
                    ).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
