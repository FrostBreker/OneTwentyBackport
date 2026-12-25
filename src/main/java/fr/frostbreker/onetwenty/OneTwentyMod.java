package fr.frostbreker.onetwenty;

import fr.frostbreker.onetwenty.client.model.CamelModel;
import fr.frostbreker.onetwenty.client.model.ModRaftModel;
import fr.frostbreker.onetwenty.client.model.SnifferModel;
import fr.frostbreker.onetwenty.client.model.geom.ModelLayerLocation;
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
import fr.frostbreker.onetwenty.world.biome.ModBiomes;
import fr.frostbreker.onetwenty.world.tree.ModFoliagePlacerTypes;
import fr.frostbreker.onetwenty.world.tree.ModTrunkPlacerTypes;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.WoodType;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.Atlases;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.PlayerRenderer;
import net.minecraft.client.renderer.entity.model.ArmorStandArmorModel;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.tileentity.SignTileEntityRenderer;
import net.minecraft.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ParticleFactoryRegisterEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Reference.MODID)
public class OneTwentyMod {
    public static final net.minecraft.item.ItemGroup TAB = new net.minecraft.item.ItemGroup("onetwenty") {
        @Override
        public net.minecraft.item.ItemStack makeIcon() {
            return new net.minecraft.item.ItemStack(ModBlocks.CHERRY_SAPLING.get());
        }
    };
    public static final String MOD_ID = Reference.MODID;
    public static final Logger LOGGER = LogManager.getLogger();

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
        ModRecipeSerializers.register(modEventBus);
        ModLootModifiers.register(modEventBus);

        ModFoliagePlacerTypes.register(modEventBus);
        ModConfiguredFeatures.FEATURES.register(modEventBus);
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
            ModTrunkPlacerTypes.register();
            ModConfiguredFeatures.register();
            fr.frostbreker.onetwenty.world.archaeology.TrailRuins.setup();
            ModBiomes.addToOverworld();
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.CHERRY_SAPLING.getId(), ModBlocks.POTTED_CHERRY);
            ((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(ModBlocks.TORCHFLOWER.getId(), ModBlocks.POTTED_TORCHFLOWER);
            net.minecraft.block.DispenserBlock.registerBehavior(ModItems.CHERRY_BOAT.get(),
                    new fr.frostbreker.onetwenty.objects.items.ModBoatDispenseBehavior(fr.frostbreker.onetwenty.entity.custom.ModBoatEntity.Type.CHERRY, false));
            net.minecraft.block.DispenserBlock.registerBehavior(ModItems.CHERRY_CHEST_BOAT.get(),
                    new fr.frostbreker.onetwenty.objects.items.ModBoatDispenseBehavior(fr.frostbreker.onetwenty.entity.custom.ModBoatEntity.Type.CHERRY, true));
            net.minecraft.block.DispenserBlock.registerBehavior(ModItems.BAMBOO_RAFT.get(),
                    new fr.frostbreker.onetwenty.objects.items.ModBoatDispenseBehavior(fr.frostbreker.onetwenty.entity.custom.ModBoatEntity.Type.BAMBOO, false));
            net.minecraft.block.DispenserBlock.registerBehavior(ModItems.BAMBOO_CHEST_RAFT.get(),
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
                ScreenManager.register(ModMenuTypes.SMITHING_MENU.get(), ModSmithingScreen::new);
                Atlases.addWoodType(ModWoodTypes.CHERRY);
                Atlases.addWoodType(ModWoodTypes.BAMBOO);
                // 1.16.5 ignores "render_type" in block models: set render layers here
                RenderTypeLookup.setRenderLayer(ModBlocks.BAMBOO_DOOR.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.BAMBOO_TRAPDOOR.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.BAMBOO_SAPLING.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.POTTED_BAMBOO.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.CHERRY_DOOR.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.CHERRY_TRAPDOOR.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.CHERRY_SAPLING.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.POTTED_CHERRY.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.PINK_PETALS.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.CALIBRATED_SCULK_SENSOR.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.TORCHFLOWER.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.POTTED_TORCHFLOWER.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.TORCHFLOWER_CROP.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.PITCHER_PLANT.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.PITCHER_CROP.get(), RenderType.cutout());
                RenderTypeLookup.setRenderLayer(ModBlocks.CHERRY_LEAVES.get(), RenderType.cutoutMipped());
                RenderTypeLookup.setRenderLayer(ModBlocks.DECORATED_POT.get(), RenderType.cutout());
                registerArmorTrimLayers();
            });
            WoodType.register(ModWoodTypes.CHERRY);
            WoodType.register(ModWoodTypes.BAMBOO);

            // 1.16.5 has no model layer registry: the 1.17-style layers live in ModelLayerLocation.
            ModelLayerLocation.register(ModBoatRenderer.BAMBOO_RAFT_LAYER, ModRaftModel::createBodyModel);
            ModelLayerLocation.register(ModHangingSignRenderer.HANGING_SIGN_LAYER, ModHangingSignRenderer::createHangingSignLayer);
            ModelLayerLocation.register(CamelModel.LAYER_LOCATION, CamelModel::createBodyLayer);
            ModelLayerLocation.register(SnifferModel.LAYER_LOCATION, SnifferModel::createBodyLayer);
            ModelLayerLocation.register(fr.frostbreker.onetwenty.client.model.SmallVexModel.LAYER, fr.frostbreker.onetwenty.client.model.SmallVexModel::createLayer);

            ClientRegistry.bindTileEntityRenderer(ModBlockEntities.SIGN_BLOCK_ENTITIES.get(), SignTileEntityRenderer::new);
            fr.frostbreker.onetwenty.client.model.PiglinHeadModel.register();
            ClientRegistry.bindTileEntityRenderer(ModBlockEntities.PIGLIN_HEAD.get(), net.minecraft.client.renderer.tileentity.SkullTileEntityRenderer::new);
            ClientRegistry.bindTileEntityRenderer(ModBlockEntities.HANGING_SIGN_BLOCK_ENTITIES.get(), ModHangingSignRenderer::new);
            ClientRegistry.bindTileEntityRenderer(ModBlockEntities.DECORATED_POT.get(), fr.frostbreker.onetwenty.client.renderer.DecoratedPotRenderer::new);

            RenderingRegistry.registerEntityRenderingHandler(ModEntityTypes.MOD_BOAT.get(), manager -> new ModBoatRenderer(manager, false));
            RenderingRegistry.registerEntityRenderingHandler(ModEntityTypes.MOD_CHEST_BOAT.get(), manager -> new ModBoatRenderer(manager, true));
            RenderingRegistry.registerEntityRenderingHandler(ModEntityTypes.CAMEL.get(), CamelRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(ModEntityTypes.SNIFFER.get(), SnifferRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(EntityType.VEX, fr.frostbreker.onetwenty.client.renderer.SmallVexRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(ModEntityTypes.BLOCK_DISPLAY.get(), fr.frostbreker.onetwenty.display.client.DisplayRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(ModEntityTypes.ITEM_DISPLAY.get(), fr.frostbreker.onetwenty.display.client.DisplayRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(ModEntityTypes.TEXT_DISPLAY.get(), fr.frostbreker.onetwenty.display.client.DisplayRenderer::new);
            RenderingRegistry.registerEntityRenderingHandler(ModEntityTypes.INTERACTION.get(), fr.frostbreker.onetwenty.display.client.InvisibleRenderer::new);
        }

        @SubscribeEvent
        public static void registerParticles(ParticleFactoryRegisterEvent event) {
            net.minecraft.client.Minecraft.getInstance().particleEngine.register(ModParticles.CHERRY_LEAVES.get(), CherryParticle.Provider::new);
            net.minecraft.client.Minecraft.getInstance().particleEngine.register(ModParticles.DUST_PLUME.get(), fr.frostbreker.onetwenty.client.particle.DustPlumeParticle.Provider::new);
        }

        /** Adds the armor trim layer to players, armor stands and humanoid mobs (vanilla renderers exist by client setup). */
        @SuppressWarnings({"unchecked", "rawtypes"})
        private static void registerArmorTrimLayers() {
            EntityRendererManager manager = net.minecraft.client.Minecraft.getInstance().getEntityRenderDispatcher();
            for (PlayerRenderer playerRenderer : manager.getSkinMap().values()) {
                playerRenderer.addLayer(new ArmorTrimLayer<>(playerRenderer, new BipedModel<>(0.5F), new BipedModel<>(1.0F)));
            }

            EntityRenderer<?> armorStandRenderer = manager.renderers.get(EntityType.ARMOR_STAND);
            if (armorStandRenderer instanceof LivingRenderer) {
                ((LivingRenderer) armorStandRenderer).addLayer(new ArmorTrimLayer(
                        (LivingRenderer) armorStandRenderer, new ArmorStandArmorModel(0.5F), new ArmorStandArmorModel(1.0F)));
            }

            EntityType<?>[] humanoidMobs = new EntityType<?>[]{
                    EntityType.ZOMBIE, EntityType.HUSK, EntityType.DROWNED, EntityType.ZOMBIE_VILLAGER,
                    EntityType.SKELETON, EntityType.STRAY, EntityType.WITHER_SKELETON,
                    EntityType.PIGLIN, EntityType.PIGLIN_BRUTE, EntityType.ZOMBIFIED_PIGLIN
            };
            for (EntityType<?> type : humanoidMobs) {
                EntityRenderer<?> renderer = manager.renderers.get(type);
                if (renderer instanceof LivingRenderer && ((LivingRenderer) renderer).getModel() instanceof BipedModel) {
                    ((LivingRenderer) renderer).addLayer(new ArmorTrimLayer(
                            (LivingRenderer) renderer, new BipedModel<>(0.5F), new BipedModel<>(1.0F)));
                }
            }
        }
    }
}
