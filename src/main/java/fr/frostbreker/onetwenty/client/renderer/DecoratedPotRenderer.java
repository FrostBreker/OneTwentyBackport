package fr.frostbreker.onetwenty.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.objects.blocks.DecoratedPotBlockEntity;
import fr.frostbreker.onetwenty.objects.blocks.custom.DecoratedPotBlock;
import net.minecraft.block.BlockState;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.tileentity.TileEntityRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.item.Item;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Matrix3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Renders a placed decorated pot like 1.20: the base (neck, top, bottom) from decorated_pot_base and one
 * pattern per side, read from the block entity's sherds (back, left, right, front).
 *
 * 1.16.5 has no LayerDefinition with per-face boxes, so the 1.20.1 DecoratedPotRenderer geometry is
 * emitted as quads here, with the same part poses, UVs, vertex order and normals as vanilla ModelPart.
 */
public class DecoratedPotRenderer extends TileEntityRenderer<DecoratedPotBlockEntity> {
    private static final String TEXTURE_DIR = "textures/entity/decorated_pot/";
    private static final ResourceLocation BASE = new ResourceLocation(OneTwentyMod.MOD_ID, TEXTURE_DIR + "decorated_pot_base.png");
    private static final ResourceLocation SIDE = new ResourceLocation(OneTwentyMod.MOD_ID, TEXTURE_DIR + "decorated_pot_side.png");
    private static final Map<Item, ResourceLocation> PATTERNS = new HashMap<>();
    private static final float PI = (float) Math.PI;

    public DecoratedPotRenderer(TileEntityRendererDispatcher dispatcher) {
        super(dispatcher);
    }

    /** The side texture for a sherd item: its pottery pattern, or the plain side for a brick or unknown item. */
    private static ResourceLocation patternFor(Item item) {
        return PATTERNS.computeIfAbsent(item, it -> {
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(it);
            if (key != null && key.getPath().endsWith("_pottery_sherd")
                    && (key.getNamespace().equals(OneTwentyMod.MOD_ID) || key.getNamespace().equals("minecraft"))) {
                String name = key.getPath().substring(0, key.getPath().length() - "_sherd".length());
                return new ResourceLocation(OneTwentyMod.MOD_ID, TEXTURE_DIR + name + "_pattern.png");
            }
            return SIDE;
        });
    }

    @Override
    public void render(DecoratedPotBlockEntity pot, float partialTicks, MatrixStack poseStack, IRenderTypeBuffer buffers,
                       int light, int overlay) {
        BlockState state = pot.getBlockState();
        Direction facing = state.hasProperty(DecoratedPotBlock.HORIZONTAL_FACING)
                ? state.getValue(DecoratedPotBlock.HORIZONTAL_FACING) : Direction.NORTH;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F - facing.toYRot()));
        wobble(pot, partialTicks, poseStack);
        poseStack.translate(-0.5D, 0.0D, -0.5D);

        IVertexBuilder base = buffers.getBuffer(RenderType.entitySolid(BASE));
        // neck: offset (0, 37, 16), xRot PI; two boxes with CubeDeformation -0.1 and 0.2
        poseStack.pushPose();
        pose(poseStack, 0, 37, 16, PI, 0, 0);
        box(poseStack, base, light, overlay, 0, 0, 4, 17, 4, 8, 3, 8, -0.1F, 32, 32, ALL_FACES);
        box(poseStack, base, light, overlay, 0, 5, 5, 20, 5, 6, 1, 6, 0.2F, 32, 32, ALL_FACES);
        poseStack.popPose();
        // top and bottom: a 14x0x14 box at y 16 and y 0
        for (float y : new float[] {16, 0}) {
            poseStack.pushPose();
            pose(poseStack, 1, y, 1, 0, 0, 0);
            box(poseStack, base, light, overlay, -14, 13, 0, 0, 0, 14, 0, 14, 0, 32, 32, ALL_FACES);
            poseStack.popPose();
        }

        List<Item> sherds = pot.getSherds();
        // back, left, right, front: same order as the 1.20 sherds list
        float[][] sidePoses = {
                {15, 16, 1, 0, 0, PI},
                {1, 16, 1, 0, -PI / 2, PI},
                {15, 16, 15, 0, PI / 2, PI},
                {1, 16, 15, PI, 0, 0},
        };
        for (int i = 0; i < 4; i++) {
            float[] p = sidePoses[i];
            IVertexBuilder side = buffers.getBuffer(RenderType.entityCutout(patternFor(sherds.get(i))));
            poseStack.pushPose();
            pose(poseStack, p[0], p[1], p[2], p[3], p[4], p[5]);
            box(poseStack, side, light, overlay, 1, 0, 0, 0, 0, 14, 16, 0, 0, 16, 16, NORTH_ONLY);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    /** Around the middle of the pot: it swings when it takes an item and shakes when it refuses one. */
    private static void wobble(DecoratedPotBlockEntity pot, float partialTicks, MatrixStack poseStack) {
        DecoratedPotBlockEntity.WobbleStyle style = pot.lastWobbleStyle;
        if (style == null || pot.getLevel() == null) {
            return;
        }
        float progress = ((float) (pot.getLevel().getGameTime() - pot.wobbleStartedAtTick) + partialTicks) / (float) style.duration;
        if (progress < 0.0F || progress > 1.0F) {
            return;
        }
        if (style == DecoratedPotBlockEntity.WobbleStyle.POSITIVE) {
            float angle = progress * PI * 2.0F;
            float tilt = -1.5F * (net.minecraft.util.math.MathHelper.cos(angle) + 0.5F) * net.minecraft.util.math.MathHelper.sin(angle / 2.0F);
            poseStack.mulPose(Vector3f.XP.rotation(tilt * 0.015625F));
            poseStack.mulPose(Vector3f.ZP.rotation(net.minecraft.util.math.MathHelper.sin(angle) * 0.015625F));
        } else {
            poseStack.mulPose(Vector3f.YP.rotation(net.minecraft.util.math.MathHelper.sin(-progress * 3.0F * PI) * 0.125F * (1.0F - progress)));
        }
    }

    /** ModelPart.translateAndRotate: offset in pixels, then Z, Y and X rotations. */
    private static void pose(MatrixStack poseStack, float x, float y, float z, float xRot, float yRot, float zRot) {
        poseStack.translate(x / 16.0F, y / 16.0F, z / 16.0F);
        if (zRot != 0) poseStack.mulPose(Vector3f.ZP.rotation(zRot));
        if (yRot != 0) poseStack.mulPose(Vector3f.YP.rotation(yRot));
        if (xRot != 0) poseStack.mulPose(Vector3f.XP.rotation(xRot));
    }

    private static final int DOWN = 1, UP = 2, WEST = 4, NORTH = 8, EAST = 16, SOUTH = 32;
    private static final int ALL_FACES = DOWN | UP | WEST | NORTH | EAST | SOUTH;
    private static final int NORTH_ONLY = NORTH;

    /** One ModelPart cube: same vertices, UVs (from the undeformed size) and winding as vanilla. */
    private static void box(MatrixStack poseStack, IVertexBuilder buffer, int light, int overlay,
                            int texU, int texV, float x, float y, float z, float w, float h, float d,
                            float grow, float texW, float texH, int faces) {
        float x0 = (x - grow) / 16, y0 = (y - grow) / 16, z0 = (z - grow) / 16;
        float x1 = (x + w + grow) / 16, y1 = (y + h + grow) / 16, z1 = (z + d + grow) / 16;
        float[] v0 = {x0, y0, z0}, v1 = {x1, y0, z0}, v2 = {x1, y1, z0}, v3 = {x0, y1, z0};
        float[] v4 = {x0, y0, z1}, v5 = {x1, y0, z1}, v6 = {x1, y1, z1}, v7 = {x0, y1, z1};
        float f4 = texU, f5 = texU + d, f6 = texU + d + w, f7 = texU + d + w + w;
        float f8 = texU + d + w + d, f9 = texU + d + w + d + w;
        float f10 = texV, f11 = texV + d, f12 = texV + d + h;
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        if ((faces & DOWN) != 0) quad(pose, normal, buffer, light, overlay, texW, texH, v5, v4, v0, v1, f5, f10, f6, f11, 0, -1, 0);
        if ((faces & UP) != 0) quad(pose, normal, buffer, light, overlay, texW, texH, v2, v3, v7, v6, f6, f11, f7, f10, 0, 1, 0);
        if ((faces & WEST) != 0) quad(pose, normal, buffer, light, overlay, texW, texH, v0, v4, v7, v3, f4, f11, f5, f12, -1, 0, 0);
        if ((faces & NORTH) != 0) quad(pose, normal, buffer, light, overlay, texW, texH, v1, v0, v3, v2, f5, f11, f6, f12, 0, 0, -1);
        if ((faces & EAST) != 0) quad(pose, normal, buffer, light, overlay, texW, texH, v5, v1, v2, v6, f6, f11, f8, f12, 1, 0, 0);
        if ((faces & SOUTH) != 0) quad(pose, normal, buffer, light, overlay, texW, texH, v4, v5, v6, v7, f8, f11, f9, f12, 0, 0, 1);
    }

    /** ModelPart.Polygon: vertex 0 gets (u2, v1), 1 (u1, v1), 2 (u1, v2), 3 (u2, v2). */
    private static void quad(Matrix4f pose, Matrix3f normalMatrix, IVertexBuilder buffer, int light, int overlay,
                             float texW, float texH, float[] a, float[] b, float[] c, float[] e,
                             float u1, float v1, float u2, float v2, float nx, float ny, float nz) {
        Vector3f n = new Vector3f(nx, ny, nz);
        n.transform(normalMatrix);
        float[][] vertices = {a, b, c, e};
        float[][] uvs = {{u2, v1}, {u1, v1}, {u1, v2}, {u2, v2}};
        for (int i = 0; i < 4; i++) {
            float[] p = vertices[i];
            buffer.vertex(pose, p[0], p[1], p[2])
                    .color(1.0F, 1.0F, 1.0F, 1.0F)
                    .uv(uvs[i][0] / texW, uvs[i][1] / texH)
                    .overlayCoords(overlay)
                    .uv2(light)
                    .normal(n.x(), n.y(), n.z())
                    .endVertex();
        }
    }
}
