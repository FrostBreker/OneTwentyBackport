package fr.frostbreker.onetwenty;

import com.mojang.logging.LogUtils;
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
import fr.frostbreker.onetwenty.world.ModConfiguredFeatures;
import fr.frostbreker.onetwenty.world.ModPlacedFeatures;
import fr.frostbreker.onetwenty.world.biome.ModBiomes;
import fr.frostbreker.onetwenty.world.tree.ModFoliagePlacerTypes;
import fr.frostbreker.onetwenty.world.tree.ModTrunkPlacerTypes;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.common.MinecraftForge;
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
    public static final net.minecraft.world.item.CreativeModeTab TAB = new net.minecraft.world.item.CreativeModeTab("onetwenty") {
        @Override
        public net.minecraft.world.item.ItemStack makeIcon() {
            return new net.minecraft.world.item.ItemStack(ModBlocks.CHERRY_SAPLING.get());
        }
    };
    public static final String MOD_ID = Reference.MODID;
    public static final Logger LOGGER = LogUtils.getLogger();

    public OneTwentyMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        fr.frostbreker.onetwenty.rule.WorldRules.register();
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);

        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);

        ModEntityTypes.register(modEventBus);
        ModParticles.register(modEventBus);
        ModSounds.register(modEventBus);
        fr.frostbreker.onetwenty.sculk.Frequencies.register(modEventBus);
        ModRecipeSerializers.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        ModTrunkPlacerTypes.register(modEventBus);
        ModFoliagePlacerTypes.register(modEventBus);
        ModConfiguredFeatures.register(modEventBus);
        ModPlacedFeatures.register(modEventBus);
        ModBiomes.register(modEventBus);
        fr.frostbreker.onetwenty.world.archaeology.TrailRuins.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerAttributes);
        MinecraftForge.EVENT_BUS.register(this);

    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntityTypes.CAMEL.get(), CamelEntity.createAttributes().build());
        event.put(ModEntityTypes.SNIFFER.get(), SnifferEntity.createAttributes().build());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        fr.frostbreker.onetwenty.network.ModNetwork.register();
        event.enqueueWork(() -> {
            fr.frostbreker.onetwenty.sculk.Frequencies.apply();
            fr.frostbreker.onetwenty.entity.BirdFood.addSniffedSeeds();
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.CHERRY_SAPLING.getId(), ModBlocks.POTTED_CHERRY);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.TORCHFLOWER.getId(), ModBlocks.POTTED_TORCHFLOWER);
            net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.CHERRY_BOAT.get(),
                    new fr.frostbreker.onetwenty.objects.items.ModBoatDispenseBehavior(fr.frostbreker.onetwenty.entity.custom.ModBoatEntity.Type.CHERRY, false));
            net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.CHERRY_CHEST_BOAT.get(),
                    new fr.frostbreker.onetwenty.objects.items.ModBoatDispenseBehavior(fr.frostbreker.onetwenty.entity.custom.ModBoatEntity.Type.CHERRY, true));
            net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.BAMBOO_RAFT.get(),
                    new fr.frostbreker.onetwenty.objects.items.ModBoatDispenseBehavior(fr.frostbreker.onetwenty.entity.custom.ModBoatEntity.Type.BAMBOO, false));
            net.minecraft.world.level.block.DispenserBlock.registerBehavior(ModItems.BAMBOO_CHEST_RAFT.get(),
                    new fr.frostbreker.onetwenty.objects.items.ModBoatDispenseBehavior(fr.frostbreker.onetwenty.entity.custom.ModBoatEntity.Type.BAMBOO, true));
        });
    }


    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                fr.frostbreker.onetwenty.client.TrimTexture.registerItemProperty();
                MenuScreens.register(ModMenuTypes.SMITHING_MENU.get(), ModSmithingScreen::new);
                Sheets.addWoodType(ModWoodTypes.CHERRY);
                Sheets.addWoodType(ModWoodTypes.BAMBOO);
                // 1.18.2 ignores "render_type" in block models: set render layers here
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.BAMBOO_DOOR.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.BAMBOO_TRAPDOOR.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.BAMBOO_SAPLING.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_BAMBOO.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.CHERRY_DOOR.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.CHERRY_TRAPDOOR.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.CHERRY_SAPLING.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_CHERRY.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.PINK_PETALS.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.CALIBRATED_SCULK_SENSOR.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.TORCHFLOWER.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.POTTED_TORCHFLOWER.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.TORCHFLOWER_CROP.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.PITCHER_PLANT.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.PITCHER_CROP.get(), RenderType.cutout());
                ItemBlockRenderTypes.setRenderLayer(ModBlocks.CHERRY_LEAVES.get(), RenderType.cutoutMipped());
            });
            WoodType.register(ModWoodTypes.CHERRY);
            WoodType.register(ModWoodTypes.BAMBOO);
            BlockEntityRenderers.register(ModBlockEntities.SIGN_BLOCK_ENTITIES.get(), SignRenderer::new);
            BlockEntityRenderers.register(ModBlockEntities.PIGLIN_HEAD.get(), net.minecraft.client.renderer.blockentity.SkullBlockRenderer::new);
            BlockEntityRenderers.register(ModBlockEntities.HANGING_SIGN_BLOCK_ENTITIES.get(), ModHangingSignRenderer::new);
            BlockEntityRenderers.register(ModBlockEntities.DECORATED_POT.get(), fr.frostbreker.onetwenty.client.renderer.DecoratedPotRenderer::new);
        }

        @SubscribeEvent
        public static void registerParticles(ParticleFactoryRegisterEvent event) {
            net.minecraft.client.Minecraft.getInstance().particleEngine.register(ModParticles.CHERRY_LEAVES.get(), CherryParticle.Provider::new);
            net.minecraft.client.Minecraft.getInstance().particleEngine.register(ModParticles.DUST_PLUME.get(), fr.frostbreker.onetwenty.client.particle.DustPlumeParticle.Provider::new);
        }

        @SubscribeEvent
        public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(ModBoatRenderer.CHERRY_BOAT_LAYER, BoatModel::createBodyModel);
            event.registerLayerDefinition(ModBoatRenderer.BAMBOO_RAFT_LAYER, () -> ModRaftModel.createBodyModel(false));
            event.registerLayerDefinition(ModBoatRenderer.BAMBOO_CHEST_RAFT_LAYER, () -> ModRaftModel.createBodyModel(true));
            event.registerLayerDefinition(ModBoatRenderer.CHERRY_CHEST_BOAT_LAYER, fr.frostbreker.onetwenty.client.model.ModChestBoatModel::createChestBoatLayer);
            event.registerLayerDefinition(ModHangingSignRenderer.HANGING_SIGN_LAYER, ModHangingSignRenderer::createHangingSignLayer);
            event.registerLayerDefinition(CamelModel.LAYER_LOCATION, CamelModel::createBodyLayer);
            event.registerLayerDefinition(SnifferModel.LAYER_LOCATION, SnifferModel::createBodyLayer);
            event.registerLayerDefinition(fr.frostbreker.onetwenty.client.model.SmallVexModel.LAYER, fr.frostbreker.onetwenty.client.model.SmallVexModel::createLayer);
        }

        @SubscribeEvent
        public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ModEntityTypes.MOD_BOAT.get(), context -> new ModBoatRenderer(context, false));
            event.registerEntityRenderer(ModEntityTypes.MOD_CHEST_BOAT.get(), context -> new ModBoatRenderer(context, true));
            event.registerEntityRenderer(ModEntityTypes.CAMEL.get(), CamelRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.SNIFFER.get(), SnifferRenderer::new);
            event.registerEntityRenderer(EntityType.VEX, fr.frostbreker.onetwenty.client.renderer.SmallVexRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.BLOCK_DISPLAY.get(), fr.frostbreker.onetwenty.display.client.DisplayRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.ITEM_DISPLAY.get(), fr.frostbreker.onetwenty.display.client.DisplayRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.TEXT_DISPLAY.get(), fr.frostbreker.onetwenty.display.client.DisplayRenderer::new);
            event.registerEntityRenderer(ModEntityTypes.INTERACTION.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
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
