package fr.frostbreker.onetwenty.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.custom.CamelEntity;
import net.minecraft.client.model.HierarchicalModel;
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
import net.minecraft.world.entity.AnimationState;

import java.util.Map;

public class CamelModel extends HierarchicalModel<CamelEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "camel"), "main");

    private static final Map<String, EntityAnimation> ANIMATIONS = EntityAnimation.load("camel");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart saddle;
    private final ModelPart bridle;
    private final ModelPart reins;

    public CamelModel(ModelPart root) {
        this.root = root;
        ModelPart body = root.getChild("body");
        this.head = body.getChild("head");
        this.saddle = body.getChild("saddle");
        this.bridle = this.head.getChild("bridle");
        this.reins = this.head.getChild("reins");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        CubeDeformation outer = new CubeDeformation(0.1F);

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 25).addBox(-7.5F, -12.0F, -23.5F, 15.0F, 12.0F, 27.0F),
                PartPose.offset(0.0F, 4.0F, 9.5F));
        body.addOrReplaceChild("hump",
                CubeListBuilder.create().texOffs(74, 0).addBox(-4.5F, -5.0F, -5.5F, 9.0F, 5.0F, 11.0F),
                PartPose.offset(0.0F, -12.0F, -10.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(122, 0).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 14.0F, 0.0F),
                PartPose.offset(0.0F, -9.0F, 3.5F));
        body.addOrReplaceChild("saddle",
                CubeListBuilder.create()
                        .texOffs(74, 64).addBox(-4.5F, -17.0F, -15.5F, 9.0F, 5.0F, 11.0F, outer)
                        .texOffs(92, 114).addBox(-3.5F, -20.0F, -15.5F, 7.0F, 3.0F, 11.0F, outer)
                        .texOffs(0, 89).addBox(-7.5F, -12.0F, -23.5F, 15.0F, 12.0F, 27.0F, outer),
                PartPose.ZERO);

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(60, 24).addBox(-3.5F, -7.0F, -15.0F, 7.0F, 8.0F, 19.0F)
                        .texOffs(21, 0).addBox(-3.5F, -21.0F, -15.0F, 7.0F, 14.0F, 7.0F)
                        .texOffs(50, 0).addBox(-2.5F, -21.0F, -21.0F, 5.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, -3.0F, -19.5F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(45, 0).addBox(-0.5F, 0.5F, -1.0F, 3.0F, 1.0F, 2.0F),
                PartPose.offset(3.0F, -21.0F, -9.5F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(67, 0).addBox(-2.5F, 0.5F, -1.0F, 3.0F, 1.0F, 2.0F),
                PartPose.offset(-3.0F, -21.0F, -9.5F));
        head.addOrReplaceChild("reins",
                CubeListBuilder.create()
                        .texOffs(98, 42).addBox(3.51F, -18.0F, -17.0F, 0.0F, 7.0F, 15.0F)
                        .texOffs(84, 57).addBox(-3.5F, -18.0F, -2.0F, 7.0F, 7.0F, 0.0F)
                        .texOffs(98, 42).addBox(-3.51F, -18.0F, -17.0F, 0.0F, 7.0F, 15.0F),
                PartPose.ZERO);
        head.addOrReplaceChild("bridle",
                CubeListBuilder.create()
                        .texOffs(60, 87).addBox(-3.5F, -7.0F, -15.0F, 7.0F, 8.0F, 19.0F, outer)
                        .texOffs(21, 64).addBox(-3.5F, -21.0F, -15.0F, 7.0F, 14.0F, 7.0F, outer)
                        .texOffs(50, 64).addBox(-2.5F, -21.0F, -21.0F, 5.0F, 5.0F, 6.0F, outer)
                        .texOffs(74, 70).addBox(2.5F, -19.0F, -18.0F, 1.0F, 2.0F, 2.0F)
                        .texOffs(74, 70).mirror().addBox(-3.5F, -19.0F, -18.0F, 1.0F, 2.0F, 2.0F),
                PartPose.ZERO);

        addLeg(root, "left_front_leg", 0, 0, 4.9F, -10.5F);
        addLeg(root, "right_front_leg", 0, 26, -4.9F, -10.5F);
        addLeg(root, "left_hind_leg", 58, 16, 4.9F, 9.5F);
        addLeg(root, "right_hind_leg", 94, 16, -4.9F, 9.5F);

        return LayerDefinition.create(mesh, 128, 128);
    }

    private static void addLeg(PartDefinition root, String name, int u, int v, float x, float z) {
        root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 21.0F, 5.0F), PartPose.offset(x, 1.0F, z));
    }

    @Override
    public void setupAnim(CamelEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);
        float pitch = Mth.clamp(headPitch, -25.0F, 45.0F);
        if (entity.getDashCooldown() > 0) {
            // The head goes down with the dash and slowly comes up again.
            float left = entity.getDashCooldown() - (ageInTicks - entity.tickCount);
            pitch = Mth.clamp(pitch + 45.0F * left / CamelEntity.DASH_COOLDOWN, -25.0F, 70.0F);
        }
        this.head.yRot = Mth.clamp(netHeadYaw, -30.0F, 30.0F) * Mth.DEG_TO_RAD;
        this.head.xRot = pitch * Mth.DEG_TO_RAD;
        this.saddle.visible = entity.isSaddled();
        this.bridle.visible = entity.isSaddled();
        this.reins.visible = entity.isSaddled() && entity.isVehicle();
        this.apply("walk", (long) (limbSwing * 100.0F), Math.min(limbSwingAmount * 2.5F, 1.0F));
        this.animate(entity.sitAnimationState, "sit", ageInTicks);
        this.animate(entity.sitPoseAnimationState, "sit_pose", ageInTicks);
        this.animate(entity.sitUpAnimationState, "standup", ageInTicks);
        this.animate(entity.idleAnimationState, "idle", ageInTicks);
        this.animate(entity.dashAnimationState, "dash", ageInTicks);
    }

    private void animate(AnimationState state, String animation, float ageInTicks) {
        state.updateTime(ageInTicks, 1.0F);
        state.ifStarted(started -> this.apply(animation, started.getAccumulatedTime(), 1.0F));
    }

    private void apply(String animation, long time, float strength) {
        ANIMATIONS.get(animation).apply(name -> this.getAnyDescendantWithName(name).orElse(null), time, strength);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        poseStack.pushPose();
        if (this.young) {
            poseStack.scale(0.45F, 0.45F, 0.45F);
            poseStack.translate(0.0D, 1.834375D, 0.0D);
        }
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        poseStack.popPose();
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
