package fr.frostbreker.onetwenty.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwenty.client.model.geom.CubeDeformation;
import fr.frostbreker.onetwenty.client.model.geom.CubeListBuilder;
import fr.frostbreker.onetwenty.client.model.geom.LayerDefinition;
import fr.frostbreker.onetwenty.client.model.geom.MeshDefinition;
import fr.frostbreker.onetwenty.client.model.geom.ModelLayerLocation;
import fr.frostbreker.onetwenty.client.model.geom.ModelPart;
import fr.frostbreker.onetwenty.client.model.geom.PartDefinition;
import fr.frostbreker.onetwenty.client.model.geom.PartPose;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.model.IHasArm;
import net.minecraft.entity.monster.VexEntity;
import net.minecraft.util.HandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

/** The vex since 1.19.3: a small body with a big head and two thin wings. */
public class SmallVexModel extends EntityModel<VexEntity> implements IHasArm {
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
    public void renderToBuffer(MatrixStack stack, IVertexBuilder buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(stack, buffer, light, overlay, red, green, blue, alpha);
    }

    @Override
    public void setupAnim(VexEntity vex, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch) {
        this.head.yRot = headYaw * DEGREE;
        this.head.xRot = headPitch * DEGREE;
        float sway = MathHelper.cos(age * 5.5F * DEGREE) * 0.1F;
        boolean charging = vex.isCharging();
        boolean bothEmpty = vex.getMainHandItem().isEmpty() && vex.getOffhandItem().isEmpty();
        this.body.xRot = charging ? 0.0F : 9.0F * DEGREE;
        pose(this.rightArm, 1.0F, sway, charging && (bothEmpty || !vex.getMainHandItem().isEmpty()), bothEmpty);
        pose(this.leftArm, -1.0F, sway, charging && (bothEmpty || !vex.getOffhandItem().isEmpty()), bothEmpty);
        float beat = (63.0F + MathHelper.cos(age * 45.836624F * DEGREE) * 16.2F) * DEGREE;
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
    public void translateToHand(HandSide side, MatrixStack pose) {
        this.root.translateAndRotate(pose);
        this.body.translateAndRotate(pose);
        (side == HandSide.RIGHT ? this.rightArm : this.leftArm).translateAndRotate(pose);
        pose.scale(0.55F, 0.55F, 0.55F);
        pose.translate(side == HandSide.RIGHT ? 0.046875D : -0.046875D, -0.15625D, 0.078125D);
    }
}
