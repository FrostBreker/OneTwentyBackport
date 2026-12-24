package fr.frostbreker.onetwenty.objects.blocks;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.objects.blocks.custom.chiseledbookshelf.ChiseledBookShelfBlockEntity2;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBlockEntities {
    public static final DeferredRegister<TileEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, OneTwentyMod.MOD_ID);

    public static final RegistryObject<TileEntityType<ChiseledBookShelfBlockEntity2>> CHISELED_BOOKSHELF =
            BLOCK_ENTITIES.register("chiseled_bookshelf", () ->
                    TileEntityType.Builder.of(ChiseledBookShelfBlockEntity2::new,
                            ModBlocks.CHISELED_BOOKSHELF.get()).build(null));

    public static final RegistryObject<TileEntityType<ModSignBlockEntity>> SIGN_BLOCK_ENTITIES =
            BLOCK_ENTITIES.register("sign_block_entity", () ->
                    TileEntityType.Builder.of(ModSignBlockEntity::new,
                            ModBlocks.CHERRY_WALL_SIGN.get(),
                            ModBlocks.CHERRY_SIGN.get(),
                            ModBlocks.BAMBOO_WALL_SIGN.get(),
                            ModBlocks.BAMBOO_SIGN.get()
                    ).build(null));

    public static final RegistryObject<TileEntityType<ModHangingSignBlockEntity>> HANGING_SIGN_BLOCK_ENTITIES =
            BLOCK_ENTITIES.register("hanging_sign_block_entity", () ->
                    TileEntityType.Builder.of(ModHangingSignBlockEntity::new,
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

    public static final RegistryObject<TileEntityType<SuspiciousBlockEntity>> SUSPICIOUS_BLOCK =
            BLOCK_ENTITIES.register("suspicious_block", () ->
                    TileEntityType.Builder.of(SuspiciousBlockEntity::new,
                            ModBlocks.SUSPICIOUS_SAND.get(),
                            ModBlocks.SUSPICIOUS_GRAVEL.get()
                    ).build(null));

    public static final RegistryObject<TileEntityType<DecoratedPotBlockEntity>> DECORATED_POT =
            BLOCK_ENTITIES.register("decorated_pot", () ->
                    TileEntityType.Builder.of(DecoratedPotBlockEntity::new,
                            ModBlocks.DECORATED_POT.get()
                    ).build(null));

    public static final RegistryObject<TileEntityType<CalibratedSculkSensorBlockEntity>> CALIBRATED_SCULK_SENSOR =
            BLOCK_ENTITIES.register("calibrated_sculk_sensor", () ->
                    TileEntityType.Builder.of(CalibratedSculkSensorBlockEntity::new,
                            ModBlocks.CALIBRATED_SCULK_SENSOR.get()
                    ).build(null));

    public static final RegistryObject<TileEntityType<PiglinHeadBlockEntity>> PIGLIN_HEAD =
            BLOCK_ENTITIES.register("piglin_head", () ->
                    TileEntityType.Builder.of(PiglinHeadBlockEntity::new,
                            ModBlocks.PIGLIN_HEAD.get(), ModBlocks.PIGLIN_WALL_HEAD.get()
                    ).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
