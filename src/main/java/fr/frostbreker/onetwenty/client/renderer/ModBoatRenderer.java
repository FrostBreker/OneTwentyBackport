package fr.frostbreker.onetwenty.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3f;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.client.model.ModRaftModel;
import fr.frostbreker.onetwenty.entity.custom.ModBoatEntity;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import fr.frostbreker.onetwenty.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.item.BoatEntity;

public class ModBoatRenderer extends BoatRenderer {
    public static final ModelLayerLocation BAMBOO_RAFT_LAYER =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "boat/bamboo"), "main");

    private final ResourceLocation cherryTexture;
    private final ResourceLocation bambooTexture;
    private final ModRaftModel bambooModel;
    private final ModelRenderer[] chest;

    public ModBoatRenderer(EntityRendererManager manager, boolean hasChest) {
        super(manager);
        this.cherryTexture = new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/boat/cherry.png");
        this.bambooTexture = new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/boat/bamboo.png");
        this.bambooModel = new ModRaftModel(ModelLayerLocation.bake(BAMBOO_RAFT_LAYER));
        this.chest = !hasChest ? new ModelRenderer[0] : new ModelRenderer[]{
                part(76, 12, 8, 12, -2.0F, -5.0F, -6.0F),
                part(59, 12, 4, 12, -2.0F, -9.0F, -6.0F),
                part(59, 2, 4, 1, -1.0F, -6.0F, -1.0F)
        };
    }

    private static ModelRenderer part(int v, int w, int h, int d, float x, float y, float z) {
        ModelRenderer part = new ModelRenderer(128, 128, 0, v);
        part.addBox(0.0F, 0.0F, 0.0F, w, h, d);
        part.setPos(x, y, z);
        part.yRot = (float) -Math.PI / 2.0F;
        return part;
    }

    /** The chest is in the lower half of the 128x128 chest boat texture; the raft carries it 5.1 pixels higher. */
    private void renderChest(BoatEntity boat, MatrixStack poseStack, IRenderTypeBuffer bufferSource, int packedLight) {
        ModBoatEntity.Type type = getVariant(boat);
        IVertexBuilder buffer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(
                new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/chest_boat/" + type.getName() + ".png")));
        if (type == ModBoatEntity.Type.BAMBOO) poseStack.translate(0.0D, -5.1D / 16.0D, 0.0D);
        for (ModelRenderer part : this.chest) {
            part.render(poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
        }
    }

    private ModBoatEntity.Type getVariant(BoatEntity boat) {
        if (boat instanceof ModBoatEntity) {
            ModBoatEntity modBoat = (ModBoatEntity) boat;
            return modBoat.getModVariant();
        }
        return ModBoatEntity.Type.CHERRY;
    }

    @Override
    public ResourceLocation getTextureLocation(BoatEntity boat) {
        // The Cherry Boat uses the vanilla boat model, which has the same layout in every version.
        return getVariant(boat) == ModBoatEntity.Type.BAMBOO ? this.bambooTexture : this.cherryTexture;
    }

    @Override
    public void render(BoatEntity boat, float entityYaw, float partialTicks, MatrixStack poseStack,
                       IRenderTypeBuffer bufferSource, int packedLight) {
        boolean raft = getVariant(boat) == ModBoatEntity.Type.BAMBOO;
        if (!raft) {
            super.render(boat, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
            if (this.chest.length == 0) return;
        }

        // Render authentic Bamboo Raft (using ModRaftModel, no waterPatch cutout)
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.375D, 0.0D);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F - entityYaw));
        float hurtTime = (float) boat.getHurtTime() - partialTicks;
        float damage = boat.getDamage() - partialTicks;
        if (damage < 0.0F) {
            damage = 0.0F;
        }
        if (hurtTime > 0.0F) {
            poseStack.mulPose(Vector3f.XP.rotationDegrees(MathHelper.sin(hurtTime) * hurtTime * damage / 10.0F * (float) boat.getHurtDir()));
        }
        float bubbleAngle = boat.getBubbleAngle(partialTicks);
        if (!MathHelper.equal(bubbleAngle, 0.0F)) {
            poseStack.mulPose(new Quaternion(new Vector3f(1.0F, 0.0F, 1.0F), boat.getBubbleAngle(partialTicks), true));
        }

        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(90.0F));
        if (raft) {
            SegmentedModel<BoatEntity> model = this.bambooModel;
            model.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);
            IVertexBuilder consumer = bufferSource.getBuffer(model.renderType(this.bambooTexture));
            model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }
        renderChest(boat, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}
