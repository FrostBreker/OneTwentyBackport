package fr.frostbreker.onetwenty.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.custom.SnifferEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import fr.frostbreker.onetwenty.client.model.geom.ModelLayerLocation;
import fr.frostbreker.onetwenty.client.model.geom.ModelPart;
import fr.frostbreker.onetwenty.client.model.geom.PartPose;
import fr.frostbreker.onetwenty.client.model.geom.CubeDeformation;
import fr.frostbreker.onetwenty.client.model.geom.CubeListBuilder;
import fr.frostbreker.onetwenty.client.model.geom.LayerDefinition;
import fr.frostbreker.onetwenty.client.model.geom.MeshDefinition;
import fr.frostbreker.onetwenty.client.model.geom.PartDefinition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class SnifferModel extends EntityModel<SnifferEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "sniffer"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart leftFrontLeg;
    private final ModelPart leftMidLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart rightMidLeg;
    private final ModelPart rightHindLeg;

    public SnifferModel(ModelPart root) {
        this.root = root;
        ModelPart bone = root.getChild("bone");
        ModelPart body = bone.getChild("body");
        this.head = body.getChild("head");
        this.leftFrontLeg = bone.getChild("left_front_leg");
        this.leftMidLeg = bone.getChild("left_mid_leg");
        this.leftHindLeg = bone.getChild("left_hind_leg");
        this.rightFrontLeg = bone.getChild("right_front_leg");
        this.rightMidLeg = bone.getChild("right_mid_leg");
        this.rightHindLeg = bone.getChild("right_hind_leg");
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
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        float swing = MathHelper.cos(limbSwing * 0.6662F) * 0.8F * limbSwingAmount;
        this.leftFrontLeg.xRot = swing;
        this.rightMidLeg.xRot = swing;
        this.leftHindLeg.xRot = swing;
        this.rightFrontLeg.xRot = -swing;
        this.leftMidLeg.xRot = -swing;
        this.rightHindLeg.xRot = -swing;
    }

    @Override
    public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
