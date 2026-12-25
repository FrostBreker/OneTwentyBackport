package fr.frostbreker.onetwenty.display.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwenty.display.DisplayEntity;
import fr.frostbreker.onetwenty.display.DisplayLook;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.text.ITextComponent;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Draws the block, the item or the text of a display. */
public class DisplayRenderer extends EntityRenderer<DisplayEntity> {
    private static final List<String> VIEWS = Arrays.asList("none", "thirdperson_lefthand", "thirdperson_righthand", "firstperson_lefthand", "firstperson_righthand", "head", "gui", "ground", "fixed");
    private static final TransformType[] TRANSFORMS = {TransformType.NONE, TransformType.THIRD_PERSON_LEFT_HAND, TransformType.THIRD_PERSON_RIGHT_HAND, TransformType.FIRST_PERSON_LEFT_HAND,
            TransformType.FIRST_PERSON_RIGHT_HAND, TransformType.HEAD, TransformType.GUI, TransformType.GROUND, TransformType.FIXED};
    private static final ResourceLocation WHITE = new ResourceLocation(Reference.MODID, "textures/misc/white.png");
    private static final int LINE = 10;

    public DisplayRenderer(EntityRendererManager manager) {
        super(manager);
    }

    @Override
    public ResourceLocation getTextureLocation(DisplayEntity display) {
        return AtlasTexture.LOCATION_BLOCKS;
    }

    @Override
    public void render(DisplayEntity display, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int around) {
        DisplayLook look = display.look(partialTick);
        if (look == null) {
            return;
        }
        this.shadowRadius = look.shadowRadius;
        this.shadowStrength = look.shadowStrength;
        int light = look.light(around);
        super.render(display, yaw, partialTick, pose, buffers, light);
        pose.pushPose();
        this.turn(display, look.billboard(), partialTick, pose);
        pose.last().pose().multiply(matrix(look.placement.matrix()));
        pose.last().normal().mul(new Matrix3f(matrix(look.placement.normals())));
        switch (display.kind) {
            case BLOCK:
                if (!(look.content instanceof BlockState)) {
                    look.content = NBTUtil.readBlockState(look.tag.getCompound("block_state"));
                }
                Minecraft.getInstance().getBlockRenderer().renderSingleBlock((BlockState) look.content, pose, buffers, light, OverlayTexture.NO_OVERLAY);
                break;
            case ITEM:
                if (!(look.content instanceof ItemStack)) {
                    look.content = ItemStack.of(look.tag.getCompound("item"));
                }
                pose.mulPose(Vector3f.YP.rotationDegrees(180.0F));
                Minecraft.getInstance().getItemRenderer().renderStatic((ItemStack) look.content, TRANSFORMS[Math.max(0, VIEWS.indexOf(look.tag.getString("item_display")))],
                        light, OverlayTexture.NO_OVERLAY, pose, buffers);
                break;
            default:
                this.text(look, pose, buffers, light);
        }
        pose.popPose();
    }

    private static Matrix4f matrix(float[] rows) {
        return new Matrix4f(rows);
    }

    /** Turns the display as its entity, or towards the player. */
    private void turn(DisplayEntity display, String billboard, float partialTick, MatrixStack pose) {
        ActiveRenderInfo camera = this.entityRenderDispatcher.camera;
        boolean sideways = billboard.equals("vertical") || billboard.equals("center");
        boolean upwards = billboard.equals("horizontal") || billboard.equals("center");
        float yaw = MathHelper.rotLerp(partialTick, display.yRotO, display.yRot);
        pose.mulPose(Vector3f.YP.rotationDegrees(sideways ? 180.0F - camera.getYRot() : -yaw));
        pose.mulPose(Vector3f.XP.rotationDegrees(upwards ? -camera.getXRot() : MathHelper.lerp(partialTick, display.xRotO, display.xRot)));
    }

    @SuppressWarnings("unchecked")
    private void text(DisplayLook look, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
        CompoundNBT tag = look.tag;
        FontRenderer font = this.getFont();
        if (!(look.content instanceof List)) {
            ITextComponent text = tag.getString("text").isEmpty() ? null : ITextComponent.Serializer.fromJson(tag.getString("text"));
            look.content = text == null ? Collections.emptyList() : font.split(text, tag.getInt("line_width"));
        }
        List<IReorderingProcessor> lines = (List<IReorderingProcessor>) look.content;
        int width = 0;
        for (IReorderingProcessor line : lines) {
            width = Math.max(width, font.width(line));
        }
        int height = lines.size() * LINE;
        boolean seeThrough = tag.getBoolean("see_through");
        int background = tag.getBoolean("default_background") ? (int) (Minecraft.getInstance().options.getBackgroundOpacity(0.25F) * 255.0F) << 24 : look.background;
        pose.mulPose(Vector3f.YP.rotationDegrees(180.0F));
        pose.scale(-0.025F, -0.025F, -0.025F);
        pose.translate(1.0D - width / 2.0D, -height, 0.0D);
        if (background != 0) {
            Matrix4f place = pose.last().pose();
            IVertexBuilder buffer = buffers.getBuffer(seeThrough ? RenderType.textSeeThrough(WHITE) : RenderType.text(WHITE));
            corner(buffer, place, -1, -1, 0, 0, background, light);
            corner(buffer, place, -1, height, 0, 1, background, light);
            corner(buffer, place, width, height, 1, 1, background, light);
            corner(buffer, place, width, -1, 1, 0, background, light);
        }
        // The text stands a little before its background.
        pose.translate(0.0D, 0.0D, 0.1D);
        int color = (look.textOpacity & 255) << 24 | 0xFFFFFF;
        String side = tag.getString("alignment");
        for (int i = 0; i < lines.size(); i++) {
            int free = width - font.width(lines.get(i));
            float x = side.equals("left") ? 0 : side.equals("right") ? free : free / 2.0F;
            font.drawInBatch(lines.get(i), x, i * LINE, color, tag.getBoolean("shadow"), pose.last().pose(), buffers, seeThrough, 0, light);
        }
    }

    private static void corner(IVertexBuilder buffer, Matrix4f place, float x, float y, float u, float v, int color, int light) {
        buffer.vertex(place, x, y, 0.0F).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24).uv(u, v).uv2(light).endVertex();
    }
}
