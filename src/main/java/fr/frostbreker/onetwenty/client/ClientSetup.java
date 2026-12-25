package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockDecoratedPot;
import fr.frostbreker.onetwenty.block.BlockHangingSign120;
import fr.frostbreker.onetwenty.block.BlockPiglinHead;
import fr.frostbreker.onetwenty.block.tile.TileEntityDecoratedPot;
import fr.frostbreker.onetwenty.block.tile.TileEntityHangingSign;
import fr.frostbreker.onetwenty.block.tile.TileEntityPiglinHead;
import fr.frostbreker.onetwenty.block.tile.TileEntitySign120;
import fr.frostbreker.onetwenty.client.model.ModelCamel;
import fr.frostbreker.onetwenty.client.model.ModelSniffer;
import fr.frostbreker.onetwenty.client.sign.GuiEditSign120;
import fr.frostbreker.onetwenty.client.sign.SignRenderer120;
import fr.frostbreker.onetwenty.display.EntityDisplay;
import fr.frostbreker.onetwenty.display.EntityInteraction;
import fr.frostbreker.onetwenty.entity.ChestBoatNetwork;
import fr.frostbreker.onetwenty.entity.EntityBoat120;
import fr.frostbreker.onetwenty.entity.EntityCamel;
import fr.frostbreker.onetwenty.entity.EntityChestBoat120;
import fr.frostbreker.onetwenty.entity.EntitySniffer;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.sign.SignSides;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.BlockSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityVex;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, value = Side.CLIENT)
public final class ClientSetup {
    private static final ResourceLocation CAMEL_TEX = new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/camel/camel.png");
    private static final ResourceLocation SNIFFER_TEX = new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/sniffer/sniffer.png");

    private ClientSetup() {}

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (Block b : ModBlocks.ALL_BLOCKS) {
            ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(b), 0, new ModelResourceLocation(b.getRegistryName(), "inventory"));
        }
        for (Item i : ModItems.ALL_ITEMS) {
            ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
        }
        RenderingRegistry.registerEntityRenderingHandler(EntityCamel.class,
                m -> new RenderLiving<EntityCamel>(m, new ModelCamel(), 0.7F) {
                    @Override protected ResourceLocation getEntityTexture(EntityCamel entity) { return CAMEL_TEX; }
                });
        RenderingRegistry.registerEntityRenderingHandler(EntitySniffer.class,
                m -> new RenderLiving<EntitySniffer>(m, new ModelSniffer(), 0.9F) {
                    @Override protected ResourceLocation getEntityTexture(EntitySniffer entity) { return SNIFFER_TEX; }
                });
        RenderingRegistry.registerEntityRenderingHandler(EntityVex.class, RenderSmallVex::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityDisplay.OfBlock.class, RenderDisplay::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityDisplay.OfItem.class, RenderDisplay::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityDisplay.OfText.class, RenderDisplay::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityInteraction.class, RenderNothing::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityBoat120.class, manager -> new RenderBoat120(manager, false));
        RenderingRegistry.registerEntityRenderingHandler(EntityChestBoat120.class, manager -> new RenderBoat120(manager, true));
        for (Block block : ModBlocks.all()) {
            if (block instanceof BlockContainer && (block instanceof BlockSign || block instanceof BlockHangingSign120 || block instanceof BlockPiglinHead || block instanceof BlockDecoratedPot)) {
                // A renderer draws them, only the particles come from the model.
                ModelLoader.setCustomStateMapper(block, new StateMapperBase() {
                    @Override
                    protected ModelResourceLocation getModelResourceLocation(IBlockState state) {
                        return new ModelResourceLocation(block.getRegistryName(), "normal");
                    }
                });
            }
        }
        ModelLoader.setCustomStateMapper(ModBlocks.CHERRY_LEAVES, new StateMap.Builder().ignore(BlockLeaves.CHECK_DECAY, BlockLeaves.DECAYABLE).build());
        ModelLoader.setCustomStateMapper(ModBlocks.CHERRY_SAPLING, new StateMap.Builder().ignore(BlockSapling.STAGE).build());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPiglinHead.class, new PiglinHeadRenderer());
        Item.getItemFromBlock(ModBlocks.PIGLIN_HEAD).setTileEntityItemStackRenderer(new PiglinHeadRenderer.ItemRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityDecoratedPot.class, new DecoratedPotRenderer());
        Item.getItemFromBlock(ModBlocks.DECORATED_POT).setTileEntityItemStackRenderer(new DecoratedPotRenderer.ItemRenderer());
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityHangingSign.class, new SignRenderer120(null));
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntitySign120.class, new SignRenderer120(null));
    }

    @SubscribeEvent
    public static void registerSprites(TextureStitchEvent.Pre event) {
        CherryParticle.registerSprites(event.getMap());
    }

    /** The inventory key opens the chest of the boat that the player rides. */
    @SubscribeEvent
    public static void onGuiOpen(GuiOpenEvent event) {
        EntityPlayer player = Minecraft.getMinecraft().player;
        if (event.getGui() instanceof GuiInventory && player != null && player.getRidingEntity() instanceof EntityChestBoat120) {
            event.setCanceled(true);
            ChestBoatNetwork.open();
        } else if (event.getGui() != null && event.getGui().getClass() == GuiEditSign.class) {
            // A new sign of the game, or of another mod.
            TileEntitySign sign = ObfuscationReflectionHelper.getPrivateValue(GuiEditSign.class, (GuiEditSign) event.getGui(), "field_146848_f");
            SignSides sides = sign == null ? null : SignSides.of(sign);
            if (sides != null) {
                event.setGui(new GuiEditSign120(sign, sides, true));
            }
        }
    }

    public static void registerArmorTrimLayers() {
        Minecraft mc = Minecraft.getMinecraft();
        for (RenderPlayer playerRenderer : mc.getRenderManager().getSkinMap().values()) {
            playerRenderer.addLayer(new LayerArmorTrim(playerRenderer));
        }
        for (Render<? extends Entity> render : mc.getRenderManager().entityRenderMap.values()) {
            if (render instanceof RenderLivingBase) {
                RenderLivingBase<?> livingRender = (RenderLivingBase<?>) render;
                if (livingRender.getMainModel() instanceof ModelBiped) {
                    livingRender.addLayer(new LayerArmorTrim(livingRender));
                }
            }
        }
    }
}
