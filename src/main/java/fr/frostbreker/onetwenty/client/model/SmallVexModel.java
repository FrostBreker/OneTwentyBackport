package fr.frostbreker.onetwenty.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.monster.Vex;

/** The vex since 1.19.3: a small body with a big head and two thin wings. */
public class SmallVexModel extends HierarchicalModel<Vex> implements ArmedModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(Reference.MODID, "vex"), "main");
    private static final float DEGREE = (float) Math.PI / 180.0F;
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightWing;
    private final ModelPart leftWing;

    public SmallVexModel(ModelPart part) {
        super(RenderType::entityTranslucent);
        this.root = part.getChild("root");
        this.head = this.root.getChild("head");
        this.body = this.root.getChild("body");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightWing = this.body.getChild("right_wing");
        this.leftWing = this.body.getChild("left_wing");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot().addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, -2.5F, 0.0F));
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -5.0F, -2.5F, 5.0F, 5.0F, 5.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 10).addBox(-1.5F, 0.0F, -1.0F, 3.0F, 4.0F, 2.0F)
                .texOffs(0, 16).addBox(-1.5F, 1.0F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, 20.0F, 0.0F));
        CubeDeformation thin = new CubeDeformation(-0.1F);
        body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(23, 0).addBox(-1.25F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F, thin), PartPose.offset(-1.75F, 0.25F, 0.0F));
        body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(23, 6).addBox(-0.75F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F, thin), PartPose.offset(1.75F, 0.25F, 0.0F));
        body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(16, 14).addBox(0.0F, 0.0F, 0.0F, 0.0F, 5.0F, 8.0F), PartPose.offset(-0.5F, 1.0F, 1.0F));
        body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(16, 14).mirror().addBox(0.0F, 0.0F, 0.0F, 0.0F, 5.0F, 8.0F), PartPose.offset(0.5F, 1.0F, 1.0F));
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(Vex vex, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        this.head.yRot = headYaw * DEGREE;
        this.head.xRot = headPitch * DEGREE;
        float sway = Mth.cos(age * 5.5F * DEGREE) * 0.1F;
        boolean charging = vex.isCharging();
        boolean bothEmpty = vex.getMainHandItem().isEmpty() && vex.getOffhandItem().isEmpty();
        this.body.xRot = charging ? 0.0F : 9.0F * DEGREE;
        pose(this.rightArm, 1.0F, sway, charging && (bothEmpty || !vex.getMainHandItem().isEmpty()), bothEmpty);
        pose(this.leftArm, -1.0F, sway, charging && (bothEmpty || !vex.getOffhandItem().isEmpty()), bothEmpty);
        float beat = (63.0F + Mth.cos(age * 45.836624F * DEGREE) * 16.2F) * DEGREE;
        pose(this.leftWing, 27.0F * DEGREE, beat, -27.0F * DEGREE);
        pose(this.rightWing, 27.0F * DEGREE, -beat, 27.0F * DEGREE);
    }

    /** An arm hangs beside the body, or points ahead during a charge: raised with a weapon, lower without. */
    private static void pose(ModelPart arm, float side, float sway, boolean charging, boolean empty) {
        if (charging) {
            pose(arm, (empty ? -70.0F : 210.0F) * DEGREE, side * 15.0F * DEGREE, side * (-27.0F * DEGREE - sway));
        } else {
            pose(arm, 0.0F, 0.0F, side * (36.0F * DEGREE + sway));
        }
    }

    private static void pose(ModelPart part, float x, float y, float z) {
        part.xRot = x;
        part.yRot = y;
        part.zRot = z;
    }

    @Override
    public void translateToHand(HumanoidArm side, PoseStack pose) {
        this.root.translateAndRotate(pose);
        this.body.translateAndRotate(pose);
        (side == HumanoidArm.RIGHT ? this.rightArm : this.leftArm).translateAndRotate(pose);
        pose.scale(0.55F, 0.55F, 0.55F);
        pose.translate(side == HumanoidArm.RIGHT ? 0.046875D : -0.046875D, -0.15625D, 0.078125D);
    }
}
