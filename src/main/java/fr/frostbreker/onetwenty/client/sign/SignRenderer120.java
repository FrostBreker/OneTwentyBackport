package fr.frostbreker.onetwenty.client.sign;

import com.google.common.collect.ImmutableMap;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockHangingSign120;
import fr.frostbreker.onetwenty.block.tile.TileEntityHangingSign;
import fr.frostbreker.onetwenty.sign.SignEvents;
import fr.frostbreker.onetwenty.sign.SignSides;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Draws every sign, those of other mods too, with the colors and the glow of the text of both sides. */
@SideOnly(Side.CLIENT)
public class SignRenderer120 extends TileEntitySpecialRenderer<TileEntitySign> {
    private static final ResourceLocation OAK = new ResourceLocation("textures/entity/sign.png");
    private static final int GLOWING_BLACK = 0xF0EBCC;
    private static final double OUTLINE_DISTANCE = 256.0D;
    /** The colors of a text, in the order of the dyes. */
    private static final int[] TEXT_COLORS = {0xFFFFFF, 0xFF681F, 0xFF00FF, 0x9AC0CD, 0xFFFF00, 0xBFFF00, 0xFF69B4, 0x808080,
            0xD3D3D3, 0x00FFFF, 0xA020F0, 0x0000FF, 0x8B4513, 0x00FF00, 0xFF0000, 0x000000};
    private static final Map<Block, ResourceLocation> TEXTURES = new HashMap<>();

    private final ModelSign model = new ModelSign();
    private final ModelHangingSign hangingModel = new ModelHangingSign();
    /** Draws a sign whose texture is not known. */
    @Nullable
    private final TileEntitySpecialRenderer<TileEntitySign> original;

    public SignRenderer120(@Nullable TileEntitySpecialRenderer<TileEntitySign> original) {
        this.original = original;
    }

    /** Call it when all mods have set their renderers. */
    @SuppressWarnings("unchecked")
    public static void replaceAll() {
        Map<Class<? extends TileEntity>, TileEntitySpecialRenderer<? extends TileEntity>> renderers = TileEntityRendererDispatcher.instance.renderers;
        for (Class<? extends TileEntity> type : ImmutableMap.copyOf(renderers).keySet()) {
            if (TileEntitySign.class.isAssignableFrom(type) && !(renderers.get(type) instanceof SignRenderer120)) {
                SignRenderer120 renderer = new SignRenderer120((TileEntitySpecialRenderer<TileEntitySign>) renderers.get(type));
                renderer.setRendererDispatcher(TileEntityRendererDispatcher.instance);
                renderers.put(type, renderer);
            }
        }
    }

    static int textColor(EnumDyeColor color) {
        return TEXT_COLORS[color.getMetadata()];
    }

    /** @return the texture of the wood, or null if the mod keeps it elsewhere */
    @Nullable
    static ResourceLocation texture(Block block) {
        return TEXTURES.computeIfAbsent(block, b -> {
            if (b instanceof BlockHangingSign120) {
                return OneTwentyMod.id("textures/entity/signs/hanging/" + ((BlockHangingSign120) b).getWood() + ".png");
            }
            ResourceLocation id = b.getRegistryName();
            if (id == null || id.getNamespace().equals("minecraft")) {
                return OAK;
            }
            String wood = id.getPath().replace("_wall_sign", "").replace("_standing_sign", "").replace("_sign", "");
            for (String name : new String[]{wood, wood + "_sign"}) {
                ResourceLocation texture = new ResourceLocation(id.getNamespace(), "textures/entity/signs/" + name + ".png");
                try {
                    Minecraft.getMinecraft().getResourceManager().getResource(texture).close();
                    return texture;
                } catch (IOException e) {
                    // Try the next name.
                }
            }
            return null;
        });
    }

    @Override
    public void render(TileEntitySign sign, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        Block block = sign.getBlockType();
        SignSides sides = SignSides.of(sign);
        if (sides == null || block == null) {
            return;
        }
        ResourceLocation texture = texture(block);
        boolean hanging = block instanceof BlockHangingSign120;
        if (texture == null && this.original != null) {
            this.original.render(sign, x, y, z, partialTicks, destroyStage, alpha);
        }
        IBlockState state = block.getStateFromMeta(sign.getBlockMetadata());
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y + (hanging ? 0.9375D : 0.5D), z + 0.5D);
        GlStateManager.rotate(-SignEvents.rotation(state), 0.0F, 1.0F, 0.0F);
        if (hanging) {
            GlStateManager.translate(0.0F, -0.3125F, 0.0F);
        } else if (!(block instanceof BlockStandingSign)) {
            GlStateManager.translate(0.0F, -0.3125F, -0.4375F);
        }
        if (texture != null) {
            this.renderModel(sign, texture, block, destroyStage);
        }
        if (destroyStage < 0) {
            if (texture != null) {
                this.renderText(sign, sides, true, hanging);
            }
            this.renderText(sign, sides, false, hanging);
        }
        GlStateManager.popMatrix();
    }

    private void renderModel(TileEntitySign sign, ResourceLocation texture, Block block, int destroyStage) {
        if (destroyStage >= 0) {
            this.bindTexture(DESTROY_STAGES[destroyStage]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0F, 2.0F, 1.0F);
            GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            this.bindTexture(texture);
        }
        GlStateManager.enableRescaleNormal();
        GlStateManager.pushMatrix();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        if (block instanceof BlockHangingSign120) {
            GlStateManager.scale(1.0F, -1.0F, -1.0F);
            GlStateManager.disableCull();
            boolean attached = sign instanceof TileEntityHangingSign && ((TileEntityHangingSign) sign).isAttached();
            this.hangingModel.render(block instanceof BlockHangingSign120.Wall, attached);
            GlStateManager.enableCull();
        } else {
            GlStateManager.scale(0.6666667F, -0.6666667F, -0.6666667F);
            this.model.signStick.showModel = block instanceof BlockStandingSign;
            this.model.renderSign();
        }
        GlStateManager.popMatrix();
        GlStateManager.disableRescaleNormal();
        if (destroyStage >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }

    private void renderText(TileEntitySign sign, SignSides sides, boolean front, boolean hanging) {
        if (!sides.hasText(front)) {
            return;
        }
        FontRenderer font = this.getFontRenderer();
        GlStateManager.pushMatrix();
        if (!front) {
            GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        }
        float scale = 0.015625F * (hanging ? 0.9F : 0.6666667F);
        GlStateManager.translate(0.0F, hanging ? -0.32F : 0.33333334F, hanging ? 0.073F : 0.046666667F);
        GlStateManager.scale(scale, -scale, scale);
        GlStateManager.glNormal3f(0.0F, 0.0F, -scale);
        GlStateManager.depthMask(false);

        int color = textColor(sides.getColor(front));
        int dark = darken(color);
        boolean glowing = sides.isGlowing(front);
        float blockLight = OpenGlHelper.lastBrightnessX;
        float skyLight = OpenGlHelper.lastBrightnessY;
        if (glowing) {
            dark = color == 0 ? GLOWING_BLACK : dark;
            GlStateManager.disableLighting();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        }
        int lineHeight = hanging ? 9 : 10;
        int width = hanging ? 60 : 90;
        ITextComponent[] lines = sides.getText(front);
        for (int i = 0; i < lines.length; i++) {
            List<ITextComponent> parts = lines[i] == null ? null : GuiUtilRenderComponents.splitText(lines[i], width, font, false, true);
            if (parts == null || parts.isEmpty()) {
                continue;
            }
            String text = parts.get(0).getFormattedText();
            int left = -font.getStringWidth(text) / 2;
            int top = i * lineHeight - lines.length * lineHeight / 2;
            if (glowing && (color == 0 || isNear(sign))) {
                String plain = TextFormatting.getTextWithoutFormattingCodes(text);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        if (dx != 0 || dy != 0) {
                            font.drawString(plain, left + dx, top + dy, dark);
                        }
                    }
                }
            }
            font.drawString(text, left, top, glowing ? color : dark);
        }
        if (glowing) {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, blockLight, skyLight);
            GlStateManager.enableLighting();
        }
        GlStateManager.depthMask(true);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    private static int darken(int color) {
        return (int) ((color >> 16 & 255) * 0.4D) << 16 | (int) ((color >> 8 & 255) * 0.4D) << 8 | (int) ((color & 255) * 0.4D);
    }

    private static boolean isNear(TileEntitySign sign) {
        Entity camera = Minecraft.getMinecraft().getRenderViewEntity();
        return camera != null && camera.getDistanceSqToCenter(sign.getPos()) < OUTLINE_DISTANCE;
    }
}
