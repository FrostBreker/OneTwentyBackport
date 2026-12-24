package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntityDecoratedPot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Draws the base of a pot and the pattern of each of its four sherds, in the world and as an item. */
@SideOnly(Side.CLIENT)
public class DecoratedPotRenderer extends TileEntitySpecialRenderer<TileEntityDecoratedPot> {
    private static final String DIRECTORY = "textures/entity/decorated_pot/";
    private static final ResourceLocation BASE = OneTwentyMod.id(DIRECTORY + "decorated_pot_base.png");
    private static final ResourceLocation SIDE = OneTwentyMod.id(DIRECTORY + "decorated_pot_side.png");
    private static final Map<Item, ResourceLocation> PATTERNS = new HashMap<>();
    private static final float PI = (float) Math.PI;
    /** Offset and rotations of the back, the left, the right and the front: the order of the sherds. */
    private static final float[][] SIDES = {{15, 16, 1, 0, 0, 180}, {1, 16, 1, 0, -90, 180}, {15, 16, 15, 0, 90, 180}, {1, 16, 15, 180, 0, 0}};

    /** Other mods can add sherds: they keep the pattern in the same place. */
    private static ResourceLocation pattern(Item sherd) {
        return PATTERNS.computeIfAbsent(sherd, item -> {
            ResourceLocation id = item.getRegistryName();
            if (item == Items.BRICK || id == null || !id.getPath().endsWith("_sherd")) {
                return SIDE;
            }
            ResourceLocation texture = new ResourceLocation(id.getNamespace(), DIRECTORY + id.getPath().replace("_sherd", "_pattern") + ".png");
            try {
                Minecraft.getMinecraft().getResourceManager().getResource(texture).close();
                return texture;
            } catch (IOException e) {
                return SIDE;
            }
        });
    }

    @Override
    public void render(TileEntityDecoratedPot pot, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        EnumFacing facing = EnumFacing.byHorizontalIndex(pot.getBlockMetadata() & 3);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5D, y, z + 0.5D);
        GlStateManager.rotate(180.0F - facing.getHorizontalAngle(), 0.0F, 1.0F, 0.0F);
        wobble(pot, partialTicks);
        GlStateManager.translate(-0.5D, 0.0D, -0.5D);
        if (destroyStage >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scale(2.0F, 2.0F, 1.0F);
            GlStateManager.matrixMode(5888);
        }
        draw(pot.getSherds(), destroyStage >= 0 ? DESTROY_STAGES[destroyStage] : null);
        if (destroyStage >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
        GlStateManager.popMatrix();
    }

    /** Around the middle of the pot: it swings when it takes an item and shakes when it refuses one. */
    private static void wobble(TileEntityDecoratedPot pot, float partialTicks) {
        float progress = pot.getWobbleProgress(partialTicks);
        if (progress < 0.0F || progress > 1.0F) {
            return;
        }
        if (pot.getWobbleStyle() == TileEntityDecoratedPot.WobbleStyle.POSITIVE) {
            double angle = progress * PI * 2.0F;
            double tilt = -1.5D * (Math.cos(angle) + 0.5D) * Math.sin(angle / 2.0D);
            GlStateManager.rotate((float) Math.toDegrees(tilt * 0.015625D), 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate((float) Math.toDegrees(Math.sin(angle) * 0.015625D), 0.0F, 0.0F, 1.0F);
        } else {
            GlStateManager.rotate((float) Math.toDegrees(Math.sin(-progress * 3.0F * PI) * 0.125D * (1.0F - progress)), 0.0F, 1.0F, 0.0F);
        }
    }

    private static void draw(List<Item> sherds, ResourceLocation cracks) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        bind(cracks == null ? BASE : cracks);
        GlStateManager.pushMatrix();
        pose(0, 37, 16, 180, 0, 0);
        box(0, 0, 4, 17, 4, 8, 3, 8, -0.1F, 32);
        box(0, 5, 5, 20, 5, 6, 1, 6, 0.2F, 32);
        GlStateManager.popMatrix();
        for (int y = 0; y <= 16; y += 16) {
            GlStateManager.pushMatrix();
            pose(1, y, 1, 0, 0, 0);
            box(-14, 13, 0, 0, 0, 14, 0, 14, 0, 32);
            GlStateManager.popMatrix();
        }
        for (int i = 0; i < SIDES.length; i++) {
            float[] p = SIDES[i];
            bind(cracks == null ? pattern(sherds.get(i)) : cracks);
            GlStateManager.pushMatrix();
            pose(p[0], p[1], p[2], p[3], p[4], p[5]);
            BufferBuilder buffer = begin();
            float[][] v = corners(0, 0, 0, 14, 16, 0, 0);
            quad(buffer, 16, v[1], v[0], v[3], v[2], 1, 0, 15, 16, 0, 0, -1);
            Tessellator.getInstance().draw();
            GlStateManager.popMatrix();
        }
    }

    private static void bind(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
    }

    /** Offset in pixels, then the rotations around Z, Y and X in degrees. */
    private static void pose(float x, float y, float z, float rotationX, float rotationY, float rotationZ) {
        GlStateManager.translate(x / 16.0F, y / 16.0F, z / 16.0F);
        GlStateManager.rotate(rotationZ, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(rotationY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(rotationX, 1.0F, 0.0F, 0.0F);
    }

    private static BufferBuilder begin() {
        BufferBuilder buffer = Tessellator.getInstance().getBuffer();
        buffer.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
        return buffer;
    }

    private static float[][] corners(float x, float y, float z, float w, float h, float d, float grow) {
        float x0 = (x - grow) / 16, y0 = (y - grow) / 16, z0 = (z - grow) / 16;
        float x1 = (x + w + grow) / 16, y1 = (y + h + grow) / 16, z1 = (z + d + grow) / 16;
        return new float[][]{{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}, {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
    }

    /** A cube with the texture layout of the entity models of the game. */
    private static void box(int u, int v, float x, float y, float z, float w, float h, float d, float grow, int size) {
        float[][] c = corners(x, y, z, w, h, d, grow);
        float u1 = u + d, u2 = u1 + w, u3 = u2 + w, u4 = u2 + d, u5 = u4 + w;
        float v1 = v + d, v2 = v1 + h;
        BufferBuilder buffer = begin();
        quad(buffer, size, c[5], c[4], c[0], c[1], u1, v, u2, v1, 0, -1, 0);
        quad(buffer, size, c[2], c[3], c[7], c[6], u2, v1, u3, v, 0, 1, 0);
        quad(buffer, size, c[0], c[4], c[7], c[3], u, v1, u1, v2, -1, 0, 0);
        quad(buffer, size, c[1], c[0], c[3], c[2], u1, v1, u2, v2, 0, 0, -1);
        quad(buffer, size, c[5], c[1], c[2], c[6], u2, v1, u4, v2, 1, 0, 0);
        quad(buffer, size, c[4], c[5], c[6], c[7], u4, v1, u5, v2, 0, 0, 1);
        Tessellator.getInstance().draw();
    }

    private static void quad(BufferBuilder buffer, int size, float[] a, float[] b, float[] c, float[] d,
                             float u1, float v1, float u2, float v2, int nx, int ny, int nz) {
        float[][] corners = {a, b, c, d};
        float[][] uvs = {{u2, v1}, {u1, v1}, {u1, v2}, {u2, v2}};
        for (int i = 0; i < 4; i++) {
            buffer.pos(corners[i][0], corners[i][1], corners[i][2]).tex(uvs[i][0] / size, uvs[i][1] / size).normal(nx, ny, nz).endVertex();
        }
    }

    /** The pot as an item, with its own sherds. */
    @SideOnly(Side.CLIENT)
    public static class ItemRenderer extends TileEntityItemStackRenderer {
        @Override
        public void renderByItem(ItemStack stack, float partialTicks) {
            NBTTagCompound tag = stack.getSubCompound("BlockEntityTag");
            GlStateManager.pushMatrix();
            // As a block that faces north.
            GlStateManager.enableRescaleNormal();
            draw(TileEntityDecoratedPot.loadSherds(tag == null ? new NBTTagCompound() : tag), null);
            GlStateManager.popMatrix();
        }
    }
}
