package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.display.DisplayLook;
import fr.frostbreker.onetwenty.display.EntityDisplay;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Draws the block, the item or the text of a display. */
public class RenderDisplay extends Render<EntityDisplay> {
    private static final List<String> VIEWS = Arrays.asList("none", "thirdperson_lefthand", "thirdperson_righthand", "firstperson_lefthand", "firstperson_righthand", "head", "gui", "ground", "fixed");
    private static final TransformType[] TRANSFORMS = {TransformType.NONE, TransformType.THIRD_PERSON_LEFT_HAND, TransformType.THIRD_PERSON_RIGHT_HAND, TransformType.FIRST_PERSON_LEFT_HAND,
            TransformType.FIRST_PERSON_RIGHT_HAND, TransformType.HEAD, TransformType.GUI, TransformType.GROUND, TransformType.FIXED};
    private static final int LINE = 10;
    /** The font takes a text that is almost clear for a full one. */
    private static final int LEAST_OPACITY = 4;
    private final FloatBuffer matrix = BufferUtils.createFloatBuffer(16);

    public RenderDisplay(RenderManager manager) {
        super(manager);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityDisplay display) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }

    @Override
    protected int getTeamColor(EntityDisplay display) {
        return display.glowColor() != -1 ? display.glowColor() : super.getTeamColor(display);
    }

    @Override
    public void doRender(EntityDisplay display, double x, double y, double z, float yaw, float partialTicks) {
        DisplayLook look = display.look(partialTicks);
        this.shadowSize = look == null ? 0.0F : look.shadowRadius;
        this.shadowOpaque = look == null ? 0.0F : look.shadowStrength;
        if (look == null) {
            return;
        }
        float lastX = OpenGlHelper.lastBrightnessX;
        float lastY = OpenGlHelper.lastBrightnessY;
        int light = look.light(display.getBrightnessForRender());
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, light % 65536, light / 65536);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        this.turn(display, look.billboard(), partialTicks);
        this.place(look.placement.matrix());
        // The turn and the scale of the display would change the light on its faces.
        GlStateManager.enableNormalize();
        if (this.renderOutlines) {
            GlStateManager.enableColorMaterial();
            GlStateManager.enableOutlineMode(this.getTeamColor(display));
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.draw(display, look);
        if (this.renderOutlines) {
            GlStateManager.disableOutlineMode();
            GlStateManager.disableColorMaterial();
        }
        GlStateManager.disableNormalize();
        GlStateManager.popMatrix();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastX, lastY);
        super.doRender(display, x, y, z, yaw, partialTicks);
    }

    private void draw(EntityDisplay display, DisplayLook look) {
        Minecraft mc = Minecraft.getMinecraft();
        switch (display.kind) {
            case BLOCK:
                if (!(look.content instanceof IBlockState)) {
                    look.content = NBTUtil.readBlockState(look.tag.getCompoundTag("block_state"));
                }
                this.bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
                // The game turns the block by a quarter, this turns it back.
                GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
                mc.getBlockRendererDispatcher().renderBlockBrightness((IBlockState) look.content, 1.0F);
                GlStateManager.disableBlend();
                break;
            case ITEM:
                if (!(look.content instanceof ItemStack)) {
                    look.content = new ItemStack(look.tag.getCompoundTag("item"));
                }
                if (!((ItemStack) look.content).isEmpty()) {
                    GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                    mc.getRenderItem().renderItem((ItemStack) look.content, TRANSFORMS[Math.max(0, VIEWS.indexOf(look.tag.getString("item_display")))]);
                }
                break;
            default:
                this.text(look);
        }
    }

    private void place(float[] rows) {
        this.matrix.clear();
        for (int column = 0; column < 4; column++) {
            for (int row = 0; row < 4; row++) {
                this.matrix.put(rows[row * 4 + column]);
            }
        }
        this.matrix.flip();
        GlStateManager.multMatrix(this.matrix);
    }

    /** Turns the display as its entity, or towards the player. */
    private void turn(EntityDisplay display, String billboard, float partialTicks) {
        boolean sideways = billboard.equals("vertical") || billboard.equals("center");
        boolean upwards = billboard.equals("horizontal") || billboard.equals("center");
        float yaw = display.prevRotationYaw + MathHelper.wrapDegrees(display.rotationYaw - display.prevRotationYaw) * partialTicks;
        float pitch = display.prevRotationPitch + (display.rotationPitch - display.prevRotationPitch) * partialTicks;
        boolean fromAhead = this.renderManager.options != null && this.renderManager.options.thirdPersonView == 2;
        GlStateManager.rotate(sideways ? 180.0F - this.renderManager.playerViewY : -yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(upwards ? (fromAhead ? 1.0F : -1.0F) * this.renderManager.playerViewX : pitch, 1.0F, 0.0F, 0.0F);
    }

    @SuppressWarnings("unchecked")
    private void text(DisplayLook look) {
        NBTTagCompound tag = look.tag;
        FontRenderer font = this.getFontRendererFromRenderManager();
        if (!(look.content instanceof List)) {
            ITextComponent text = tag.getString("text").isEmpty() ? null : ITextComponent.Serializer.jsonToComponent(tag.getString("text"));
            look.content = text == null ? Collections.emptyList() : font.listFormattedStringToWidth(text.getFormattedText(), tag.getInteger("line_width"));
        }
        List<String> lines = (List<String>) look.content;
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, font.getStringWidth(line));
        }
        int height = lines.size() * LINE;
        int background = tag.getBoolean("default_background") ? 0x40000000 : look.background;
        RenderHelper.disableStandardItemLighting();
        if (tag.getBoolean("see_through")) {
            GlStateManager.disableDepth();
            GlStateManager.depthMask(false);
        }
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.scale(-0.025F, -0.025F, -0.025F);
        GlStateManager.translate(1.0D - width / 2.0D, -height, 0.0D);
        if (background != 0) {
            GlStateManager.disableTexture2D();
            BufferBuilder buffer = Tessellator.getInstance().getBuffer();
            buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            corner(buffer, -1, -1, background);
            corner(buffer, -1, height, background);
            corner(buffer, width, height, background);
            corner(buffer, width, -1, background);
            Tessellator.getInstance().draw();
            GlStateManager.enableTexture2D();
        }
        // The text stands a little before its background.
        GlStateManager.translate(0.0D, 0.0D, 0.1D);
        int color = Math.max(LEAST_OPACITY, look.textOpacity & 255) << 24 | 0xFFFFFF;
        String side = tag.getString("alignment");
        for (int i = 0; i < lines.size(); i++) {
            int free = width - font.getStringWidth(lines.get(i));
            float x = side.equals("left") ? 0 : side.equals("right") ? free : free / 2.0F;
            font.drawString(lines.get(i), x, i * LINE, color, tag.getBoolean("shadow"));
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
        RenderHelper.enableStandardItemLighting();
    }

    private static void corner(BufferBuilder buffer, double x, double y, int color) {
        buffer.pos(x, y, 0.0D).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24).endVertex();
    }
}
