package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockPiglinHead;
import fr.frostbreker.onetwenty.block.tile.TileEntityPiglinHead;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Draws the head of a piglin in the world, in a hand and on a head. */
@SideOnly(Side.CLIENT)
public class PiglinHeadRenderer extends TileEntitySpecialRenderer<TileEntityPiglinHead> {
    private static final ResourceLocation TEXTURE = OneTwentyMod.id("textures/entity/piglin/piglin.png");
    private static final Model MODEL = new Model();

    @Override
    public void render(TileEntityPiglinHead head, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (!(head.getBlockType() instanceof BlockPiglinHead)) {
            return;
        }
        IBlockState state = head.getBlockType().getStateFromMeta(head.getBlockMetadata());
        float rotation;
        if (state.getBlock() instanceof BlockPiglinHead.Wall) {
            EnumFacing facing = state.getValue(BlockPiglinHead.Wall.FACING);
            rotation = facing.getOpposite().getHorizontalAngle();
            x -= facing.getXOffset() * 0.25D;
            y += 0.25D;
            z -= facing.getZOffset() * 0.25D;
        } else {
            rotation = state.getValue(BlockPiglinHead.Floor.ROTATION) * 22.5F;
        }
        if (destroyStage >= 0) {
            this.bindTexture(DESTROY_STAGES[destroyStage]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0F, 4.0F, 1.0F);
            GlStateManager.matrixMode(5888);
        } else {
            this.bindTexture(TEXTURE);
        }
        draw(x, y, z, rotation, head.getAnimation(partialTicks));
        if (destroyStage >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }

    private static void draw(double x, double y, double z, float rotation, float animation) {
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        GlStateManager.translate(x + 0.5D, y, z + 0.5D);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlpha();
        MODEL.render(rotation, animation);
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }

    /** The head as an item. */
    @SideOnly(Side.CLIENT)
    public static class ItemRenderer extends TileEntityItemStackRenderer {
        @Override
        public void renderByItem(ItemStack stack, float partialTicks) {
            Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE);
            draw(0.0D, 0.0D, 0.0D, 180.0F, 0.0F);
        }
    }

    private static final class Model extends ModelBase {
        private final ModelRenderer head;
        private final ModelRenderer leftEar;
        private final ModelRenderer rightEar;

        Model() {
            this.textureWidth = 64;
            this.textureHeight = 64;
            this.head = new ModelRenderer(this, 0, 0).addBox(-5.0F, -8.0F, -4.0F, 10, 8, 8);
            this.head.setTextureOffset(31, 1).addBox(-2.0F, -4.0F, -5.0F, 4, 4, 1);
            this.head.setTextureOffset(2, 4).addBox(2.0F, -2.0F, -5.0F, 1, 2, 1);
            this.head.setTextureOffset(2, 0).addBox(-3.0F, -2.0F, -5.0F, 1, 2, 1);
            this.leftEar = new ModelRenderer(this, 51, 6).addBox(0.0F, 0.0F, -2.0F, 1, 5, 4);
            this.leftEar.setRotationPoint(4.5F, -6.0F, 0.0F);
            this.rightEar = new ModelRenderer(this, 39, 6).addBox(-1.0F, 0.0F, -2.0F, 1, 5, 4);
            this.rightEar.setRotationPoint(-4.5F, -6.0F, 0.0F);
            this.head.addChild(this.leftEar);
            this.head.addChild(this.rightEar);
        }

        void render(float rotation, float animation) {
            this.head.rotateAngleY = (float) Math.toRadians(rotation);
            this.leftEar.rotateAngleZ = (float) -(Math.cos(animation * Math.PI * 0.2D * 1.2D) + 2.5D) * 0.2F;
            this.rightEar.rotateAngleZ = (float) (Math.cos(animation * Math.PI * 0.2D) + 2.5D) * 0.2F;
            this.head.render(0.0625F);
        }
    }
}
