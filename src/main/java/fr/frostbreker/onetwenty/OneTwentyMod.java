package fr.frostbreker.onetwenty;

import fr.frostbreker.onetwenty.client.model.CamelModel;
import fr.frostbreker.onetwenty.client.model.ModRaftModel;
import fr.frostbreker.onetwenty.client.model.SnifferModel;
import fr.frostbreker.onetwenty.client.particle.CherryParticle;
import fr.frostbreker.onetwenty.client.renderer.ArmorTrimLayer;
import fr.frostbreker.onetwenty.client.renderer.CamelRenderer;
import fr.frostbreker.onetwenty.client.renderer.ModBoatRenderer;
import fr.frostbreker.onetwenty.client.renderer.ModHangingSignRenderer;
import fr.frostbreker.onetwenty.client.renderer.SnifferRenderer;
import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import fr.frostbreker.onetwenty.entity.custom.CamelEntity;
import fr.frostbreker.onetwenty.entity.custom.SnifferEntity;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.init.ModParticles;
import fr.frostbreker.onetwenty.init.ModSounds;
import fr.frostbreker.onetwenty.loot.ModLootModifiers;
import fr.frostbreker.onetwenty.objects.blocks.ModBlockEntities;
import fr.frostbreker.onetwenty.objects.blocks.ModWoodTypes;
import fr.frostbreker.onetwenty.recipe.ModRecipeSerializers;
import fr.frostbreker.onetwenty.screen.ModMenuTypes;
import fr.frostbreker.onetwenty.screen.ModSmithingScreen;
import fr.frostbreker.onetwenty.utils.Reference;
import com.mojang.logging.LogUtils;
import fr.frostbreker.onetwenty.world.tree.ModFoliagePlacerTypes;
import fr.frostbreker.onetwenty.world.tree.ModTrunkPlacerTypes;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.CreativeModeTabEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Reference.MODID)
public class OneTwentyMod {
    public static final String MOD_ID = Reference.MODID;
    private static final Logger LOGGER = LogUtils.getLogger();

    public OneTwentyMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);

        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);

        ModEntityTypes.register(modEventBus);
        ModParticles.register(modEventBus);
        ModSounds.register(modEventBus);
        ModRecipeSerializers.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        ModTrunkPlacerTypes.register(modEventBus);
        ModFoliagePlacerTypes.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::addCreative);
        MinecraftForge.EVENT_BUS.register(this);

    }

    private void addCreative(CreativeModeTabEvent.BuildContents event) {
        if (event.getTab() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ModBlocks.BAMBOO_BLOCK);
            event.accept(ModBlocks.STRIPPED_BAMBOO_BLOCK);
            event.accept(ModBlocks.BAMBOO_PLANKS);
            event.accept(ModBlocks.BAMBOO_MOSAIC);
            event.accept(ModBlocks.BAMBOO_STAIRS);
            event.accept(ModBlocks.BAMBOO_MOSAIC_STAIRS);
            event.accept(ModBlocks.BAMBOO_SLAB);
            event.accept(ModBlocks.BAMBOO_MOSAIC_SLAB);
            event.accept(ModBlocks.BAMBOO_FENCE);
            event.accept(ModBlocks.BAMBOO_FENCE_GATE);
            event.accept(ModBlocks.BAMBOO_DOOR);
            event.accept(ModBlocks.BAMBOO_TRAPDOOR);
            event.accept(ModBlocks.BAMBOO_PRESSURE_PLATE);
            event.accept(ModBlocks.BAMBOO_BUTTON);
            event.accept(ModBlocks.CHERRY_LOG);
            event.accept(ModBlocks.CHERRY_WOOD);
            event.accept(ModBlocks.STRIPPED_CHERRY_LOG);
            event.accept(ModBlocks.STRIPPED_CHERRY_WOOD);
            event.accept(ModBlocks.CHERRY_PLANKS);
            event.accept(ModBlocks.CHERRY_STAIRS);
            event.accept(ModBlocks.CHERRY_SLAB);
            event.accept(ModBlocks.CHERRY_FENCE);
            event.accept(ModBlocks.CHERRY_FENCE_GATE);
            event.accept(ModBlocks.CHERRY_DOOR);
            event.accept(ModBlocks.CHERRY_TRAPDOOR);
            event.accept(ModBlocks.CHERRY_PRESSURE_PLATE);
            event.accept(ModBlocks.CHERRY_BUTTON);
        } else if (event.getTab() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModBlocks.CHERRY_LEAVES);
            event.accept(ModBlocks.CHERRY_SAPLING);
            event.accept(ModBlocks.PINK_PETALS);
            event.accept(ModBlocks.SUSPICIOUS_SAND);
            event.accept(ModBlocks.SUSPICIOUS_GRAVEL);
            event.accept(ModBlocks.SNIFFER_EGG);
            event.accept(ModBlocks.TORCHFLOWER);
            event.accept(ModBlocks.PITCHER_PLANT);
            event.accept(ModItems.TORCHFLOWER_SEEDS);
            event.accept(ModItems.PITCHER_POD);
        } else if (event.getTab() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModBlocks.CHISELED_BOOKSHELF);
            event.accept(ModBlocks.DECORATED_POT);
            event.accept(ModItems.PIGLIN_HEAD);
            event.accept(ModItems.CHERRY_SIGN);
            event.accept(ModItems.BAMBOO_SIGN);
            event.accept(ModItems.OAK_HANGING_SIGN);
            event.accept(ModItems.SPRUCE_HANGING_SIGN);
            event.accept(ModItems.BIRCH_HANGING_SIGN);
            event.accept(ModItems.JUNGLE_HANGING_SIGN);
            event.accept(ModItems.ACACIA_HANGING_SIGN);
            event.accept(ModItems.DARK_OAK_HANGING_SIGN);
            event.accept(ModItems.MANGROVE_HANGING_SIGN);
            event.accept(ModItems.CRIMSON_HANGING_SIGN);
            event.accept(ModItems.WARPED_HANGING_SIGN);
            event.accept(ModItems.BAMBOO_HANGING_SIGN);
            event.accept(ModItems.CHERRY_HANGING_SIGN);
        } else if (event.getTab() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(ModBlocks.CHISELED_BOOKSHELF);
            event.accept(ModBlocks.CALIBRATED_SCULK_SENSOR);
            event.accept(ModBlocks.BAMBOO_PRESSURE_PLATE);
            event.accept(ModBlocks.BAMBOO_BUTTON);
            event.accept(ModBlocks.CHERRY_PRESSURE_PLATE);
            event.accept(ModBlocks.CHERRY_BUTTON);
        } else if (event.getTab() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.BRUSH);
            event.accept(ModItems.CHERRY_BOAT);
            event.accept(ModItems.CHERRY_CHEST_BOAT);
            event.accept(ModItems.BAMBOO_RAFT);
            event.accept(ModItems.BAMBOO_CHEST_RAFT);
            event.accept(ModItems.MUSIC_DISC_RELIC);
        } else if (event.getTab() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.NETHERITE_UPGRADE_SMITHING_TEMPLATE);
            event.accept(ModItems.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.COAST_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.EYE_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.RIB_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.VEX_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.WARD_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.WILD_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.HOST_ARMOR_TRIM_SMITHING_TEMPLATE);
            event.accept(ModItems.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE);
            ModItems.getAllPotterySherds().forEach(event::accept);
        } else if (event.getTab() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.CAMEL_SPAWN_EGG);
            event.accept(ModItems.SNIFFER_SPAWN_EGG);
        }
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntityTypes.CAMEL.get(), CamelEntity.createAttributes().build());
        event.put(ModEntityTypes.SNIFFER.get(), SnifferEntity.createAttributes().build());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.CHERRY_SAPLING.getId(), ModBlocks.POTTED_CHERRY);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.TORCHFLOWER.getId(), ModBlocks.POTTED_TORCHFLOWER);
        });
    }


    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> MenuScreens.register(ModMenuTypes.SMITHING_MENU.get(), ModSmithingScreen::new));
            BlockEntityRenderers.register(ModBlockEntities.SIGN_BLOCK_ENTITIES.get(), SignRenderer::new);
            BlockEntityRenderers.register(ModBlockEntities.HANGING_SIGN_BLOCK_ENTITIES.get(), ModHangingSignRenderer::new);
        }

        @SubscribeEvent
        public static void registerParticles(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ModParticles.CHERRY_LEAVES.get(), CherryParticle.Provider::new);
        }

        @SubscribeEvent
        public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(ModBoatRenderer.CHERRY_BOAT_LAYER, BoatModel::createBodyModel);
            event.registerLayerDefinition(ModBoatRenderer.CHERRY_CHEST_BOAT_LAYER, ChestBoatModel::createBodyModel);
            event.registerLayerDefinition(ModBoatRenderer.BAMBOO_RAFT_LAYER, () -> ModRaftModel.createBodyModel(false));
            event.registerLayerDefinition(ModBoatRenderer.BAMBOO_CHEST_RAFT_LAYER, () -> ModRaftModel.createBodyModel(true));
            event.registerLayerDefinition(ModHangingSignRenderer.HANGING_SIGN_LAYER, ModHangingSignRenderer::createHangingSignLayer);
            event.registerLayerDefinition(CamelModel.LAYER_LOCATION, CamelModel::createBodyLayer);
            event.registerLayerDefinition(SnifferModel.LAYER_LOCATION, SnifferModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntityTypes.MOD_BOAT.get(), context -> new ModBoatRenderer(context, false));
            event.registerEntityRenderer(ModEntityTypes.MOD_CHEST_BOAT.get(), context -> new ModBoatRenderer(context, true));
            event.registerEntityRenderer(ModEntityTypes.CAMEL.get(), CamelRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SNIFFER.get(), SnifferRenderer::new);
        }

        @SubscribeEvent
        @SuppressWarnings({"unchecked", "rawtypes"})
        public static void addArmorTrimLayers(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                PlayerRenderer playerRenderer = event.getSkin(skin);
                if (playerRenderer != null) {
                    playerRenderer.addLayer(new ArmorTrimLayer<>(
                            playerRenderer,
                            new HumanoidModel<>(event.getEntityModels().bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                            new HumanoidModel<>(event.getEntityModels().bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR))
                    ));
                }
            }

            LivingEntityRenderer<ArmorStand, ?> armorStandRenderer = event.getRenderer(EntityType.ARMOR_STAND);
            if (armorStandRenderer != null) {
                armorStandRenderer.addLayer(new ArmorTrimLayer(
                        armorStandRenderer,
                        new ArmorStandArmorModel(event.getEntityModels().bakeLayer(ModelLayers.ARMOR_STAND_INNER_ARMOR)),
                        new ArmorStandArmorModel(event.getEntityModels().bakeLayer(ModelLayers.ARMOR_STAND_OUTER_ARMOR))
                ));
            }

            EntityType<? extends LivingEntity>[] humanoidMobs = new EntityType[]{
                    EntityType.ZOMBIE, EntityType.HUSK, EntityType.DROWNED, EntityType.ZOMBIE_VILLAGER,
                    EntityType.SKELETON, EntityType.STRAY, EntityType.WITHER_SKELETON,
                    EntityType.PIGLIN, EntityType.PIGLIN_BRUTE, EntityType.ZOMBIFIED_PIGLIN
            };
            for (EntityType<? extends LivingEntity> type : humanoidMobs) {
                LivingEntityRenderer renderer = event.getRenderer(type);
                if (renderer != null && renderer.getModel() instanceof HumanoidModel) {
                    renderer.addLayer(new ArmorTrimLayer(
                            renderer,
                            new HumanoidModel<>(event.getEntityModels().bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                            new HumanoidModel<>(event.getEntityModels().bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR))
                    ));
                }
            }
        }
    }
}
