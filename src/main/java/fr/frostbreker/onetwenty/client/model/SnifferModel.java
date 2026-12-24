package fr.frostbreker.onetwenty.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.custom.SnifferEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Map;

public class SnifferModel extends AnimatedModel<SnifferEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "sniffer"), "main");

    private static final Map<String, EntityAnimation> ANIMATIONS = EntityAnimation.load("sniffer");

    private final ModelPart head;

    public SnifferModel(ModelPart root) {
        super(root, ANIMATIONS);
        this.part(null, "bone");
        this.part("bone", "body");
        for (String leg : new String[]{"right_front_leg", "right_mid_leg", "right_hind_leg", "left_front_leg", "left_mid_leg", "left_hind_leg"}) {
            this.part("bone", leg);
        }
        this.head = this.part("body", "head");
        this.part("head", "left_ear");
        this.part("head", "right_ear");
        this.part("head", "nose");
        this.part("head", "lower_beak");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition bone = root.addOrReplaceChild("bone", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, 0.0F));

        PartDefinition body = bone.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(62, 68).addBox(-12.5F, -14.0F, -20.0F, 25.0F, 29.0F, 40.0F, new CubeDeformation(0.0F))
                        .texOffs(62, 0).addBox(-12.5F, -14.0F, -20.0F, 25.0F, 24.0F, 40.0F, new CubeDeformation(0.5F))
                        .texOffs(87, 68).addBox(-12.5F, 12.0F, -20.0F, 25.0F, 0.0F, 40.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        bone.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(32, 87).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-7.5F, 10.0F, -15.0F));
        bone.addOrReplaceChild("right_mid_leg",
                CubeListBuilder.create().texOffs(32, 105).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-7.5F, 10.0F, 0.0F));
        bone.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(32, 123).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-7.5F, 10.0F, 15.0F));
        bone.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(0, 87).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(7.5F, 10.0F, -15.0F));
        bone.addOrReplaceChild("left_mid_leg",
                CubeListBuilder.create().texOffs(0, 105).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(7.5F, 10.0F, 0.0F));
        bone.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(0, 123).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(7.5F, 10.0F, 15.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(8, 15).addBox(-6.5F, -7.5F, -11.5F, 13.0F, 18.0F, 11.0F, new CubeDeformation(0.0F))
                        .texOffs(8, 4).addBox(-6.5F, 7.5F, -11.5F, 13.0F, 0.0F, 11.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 6.5F, -19.48F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(2, 0).addBox(0.0F, 0.0F, -3.0F, 1.0F, 19.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offset(6.51F, -7.5F, -4.51F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, 0.0F, -3.0F, 1.0F, 19.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-6.51F, -7.5F, -4.51F));
        head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(10, 45).addBox(-6.5F, -2.0F, -9.0F, 13.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -4.5F, -11.5F));
        head.addOrReplaceChild("lower_beak",
                CubeListBuilder.create().texOffs(10, 57).addBox(-6.5F, -7.0F, -8.0F, 13.0F, 12.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 2.5F, -12.5F));

        return LayerDefinition.create(mesh, 192, 192);
    }

    @Override
    public void setupAnim(SnifferEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.resetPose();
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.animate(entity.isSearching() ? "sniff_search" : "walk", (long) (limbSwing * 450.0F), Math.min(limbSwingAmount * 100.0F, 1.0F));
        this.animate(entity.diggingAnimationState, "dig", ageInTicks);
        this.animate(entity.sniffingAnimationState, "longsniff", ageInTicks);
        this.animate(entity.risingAnimationState, "stand_up", ageInTicks);
        this.animate(entity.feelingHappyAnimationState, "happy", ageInTicks);
        this.animate(entity.scentingAnimationState, "sniffsniff", ageInTicks);
        if (this.young) {
            this.animate("baby_transform", 0L, 1.0F);
        }
    }

    /** A snifflet is half as big, with a larger head. */
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        poseStack.pushPose();
        if (this.young) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
            poseStack.translate(0.0D, 1.5D, 0.0D);
        }
        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        poseStack.popPose();
    }
}
