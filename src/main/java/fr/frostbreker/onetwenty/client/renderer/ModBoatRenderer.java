package fr.frostbreker.onetwenty.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.util.math.vector.Quaternion;
import net.minecraft.util.math.vector.Vector3f;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.client.model.ModRaftModel;
import fr.frostbreker.onetwenty.entity.custom.ModBoatEntity;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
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

    public ModBoatRenderer(EntityRendererManager manager) {
        super(manager);
        this.cherryTexture = new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/boat/cherry.png");
        this.bambooTexture = new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/boat/bamboo.png");
        this.bambooModel = new ModRaftModel(ModelLayerLocation.bake(BAMBOO_RAFT_LAYER));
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
        if (getVariant(boat) != ModBoatEntity.Type.BAMBOO) {
            super.render(boat, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
            return;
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
        SegmentedModel<BoatEntity> model = this.bambooModel;
        model.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);
        IVertexBuilder consumer = bufferSource.getBuffer(model.renderType(this.bambooTexture));
        model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
