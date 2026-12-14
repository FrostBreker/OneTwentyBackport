package fr.frostbreker.onetwenty.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.custom.CamelEntity;
import net.minecraft.client.renderer.entity.model.EntityModel;
import fr.frostbreker.onetwenty.client.model.geom.ModelLayerLocation;
import fr.frostbreker.onetwenty.client.model.geom.ModelPart;
import fr.frostbreker.onetwenty.client.model.geom.PartPose;
import fr.frostbreker.onetwenty.client.model.geom.CubeListBuilder;
import fr.frostbreker.onetwenty.client.model.geom.LayerDefinition;
import fr.frostbreker.onetwenty.client.model.geom.MeshDefinition;
import fr.frostbreker.onetwenty.client.model.geom.PartDefinition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class CamelModel extends EntityModel<CamelEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "camel"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart saddle;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;

    public CamelModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.saddle = root.getChild("body").getChild("saddle");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 25).addBox(-7.5F, -12.0F, -14.0F, 15.0F, 12.0F, 27.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));
        body.addOrReplaceChild("hump",
                CubeListBuilder.create().texOffs(74, 0).addBox(-4.5F, -5.0F, -5.5F, 9.0F, 5.0F, 11.0F),
                PartPose.offset(0.0F, -12.0F, -1.0F));
        body.addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(122, 0).addBox(-1.5F, 0.0F, 0.0F, 3.0F, 14.0F, 0.0F),
                PartPose.offset(0.0F, -9.0F, 13.0F));
        body.addOrReplaceChild("saddle",
                CubeListBuilder.create()
                        .texOffs(74, 64).addBox(-4.5F, -17.0F, -6.0F, 9.0F, 5.0F, 11.0F, new fr.frostbreker.onetwenty.client.model.geom.CubeDeformation(0.1F))
                        .texOffs(92, 114).addBox(-3.5F, -20.0F, -6.0F, 7.0F, 3.0F, 11.0F, new fr.frostbreker.onetwenty.client.model.geom.CubeDeformation(0.1F))
                        .texOffs(0, 89).addBox(-7.5F, -12.0F, -14.0F, 15.0F, 12.0F, 27.0F, new fr.frostbreker.onetwenty.client.model.geom.CubeDeformation(0.1F)),
                PartPose.ZERO);

        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(60, 24).addBox(-3.5F, -7.0F, -15.0F, 7.0F, 8.0F, 19.0F)
                        .texOffs(21, 0).addBox(-3.5F, -21.0F, -15.0F, 7.0F, 14.0F, 7.0F)
                        .texOffs(50, 0).addBox(-2.5F, -21.0F, -21.0F, 5.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, -3.0F, -10.0F));
        head.addOrReplaceChild("left_ear",
                CubeListBuilder.create().texOffs(45, 0).addBox(-0.5F, 0.5F, -1.0F, 3.0F, 1.0F, 2.0F),
                PartPose.offset(3.0F, -21.0F, -9.5F));
        head.addOrReplaceChild("right_ear",
                CubeListBuilder.create().texOffs(67, 0).addBox(-2.5F, 0.5F, -1.0F, 3.0F, 1.0F, 2.0F),
                PartPose.offset(-3.0F, -21.0F, -9.5F));

        root.addOrReplaceChild("left_front_leg",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 21.0F, 5.0F),
                PartPose.offset(4.9F, 3.0F, -10.5F));
        root.addOrReplaceChild("right_front_leg",
                CubeListBuilder.create().texOffs(0, 26).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 21.0F, 5.0F),
                PartPose.offset(-4.9F, 3.0F, -10.5F));
        root.addOrReplaceChild("left_hind_leg",
                CubeListBuilder.create().texOffs(58, 16).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 21.0F, 5.0F),
                PartPose.offset(4.9F, 3.0F, 9.5F));
        root.addOrReplaceChild("right_hind_leg",
                CubeListBuilder.create().texOffs(94, 16).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 21.0F, 5.0F),
                PartPose.offset(-4.9F, 3.0F, 9.5F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(CamelEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.saddle.visible = entity.isSaddled();
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        this.leftFrontLeg.xRot = MathHelper.cos(limbSwing * 0.6662F) * 1.1F * limbSwingAmount;
        this.rightFrontLeg.xRot = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.1F * limbSwingAmount;
        this.leftHindLeg.xRot = MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.1F * limbSwingAmount;
        this.rightHindLeg.xRot = MathHelper.cos(limbSwing * 0.6662F) * 1.1F * limbSwingAmount;
    }

    @Override
    public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
