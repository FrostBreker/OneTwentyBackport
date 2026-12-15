package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.EntityCamel;
import fr.frostbreker.onetwenty.entity.EntitySniffer;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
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
        net.minecraftforge.fml.client.registry.ClientRegistry.bindTileEntitySpecialRenderer(
                fr.frostbreker.onetwenty.block.tile.TileEntityHangingSign.class, new TileEntityHangingSignRenderer());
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
