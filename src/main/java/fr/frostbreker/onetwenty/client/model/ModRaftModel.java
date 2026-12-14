package fr.frostbreker.onetwenty.client.model;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.entity.model.SegmentedModel;
import fr.frostbreker.onetwenty.client.model.geom.ModelPart;
import net.minecraft.client.renderer.model.ModelRenderer;
import fr.frostbreker.onetwenty.client.model.geom.PartPose;
import fr.frostbreker.onetwenty.client.model.geom.CubeListBuilder;
import fr.frostbreker.onetwenty.client.model.geom.LayerDefinition;
import fr.frostbreker.onetwenty.client.model.geom.MeshDefinition;
import fr.frostbreker.onetwenty.client.model.geom.PartDefinition;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.item.BoatEntity;

public class ModRaftModel extends SegmentedModel<BoatEntity> {
    private final ModelPart leftPaddle;
    private final ModelPart rightPaddle;
    private final ImmutableList<ModelRenderer> parts;

    public ModRaftModel(ModelPart root) {
        this.leftPaddle = root.getChild("left_paddle");
        this.rightPaddle = root.getChild("right_paddle");
        ImmutableList.Builder<ModelRenderer> builder = ImmutableList.builder();
        builder.add(root.getChild("bottom"), this.leftPaddle, this.rightPaddle);
        this.parts = builder.build();
    }

    public static LayerDefinition createBodyModel() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("bottom",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-14.0F, -11.0F, -4.0F, 28.0F, 20.0F, 4.0F)
                        .texOffs(0, 0).addBox(-14.0F, -9.0F, -8.0F, 28.0F, 16.0F, 4.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 1.0F, 1.5708F, 0.0F, 0.0F));

        root.addOrReplaceChild("left_paddle",
                CubeListBuilder.create()
                        .texOffs(0, 24).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F)
                        .addBox(-1.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F),
                PartPose.offsetAndRotation(3.0F, -4.0F, 9.0F, 0.0F, 0.0F, 0.19634955F));

        root.addOrReplaceChild("right_paddle",
                CubeListBuilder.create()
                        .texOffs(40, 24).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F)
                        .addBox(0.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F),
                PartPose.offsetAndRotation(3.0F, -4.0F, -9.0F, 0.0F, (float) Math.PI, 0.19634955F));


        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public void setupAnim(BoatEntity boat, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        animatePaddle(boat, 0, this.leftPaddle, limbSwing);
        animatePaddle(boat, 1, this.rightPaddle, limbSwing);
    }

    private static void animatePaddle(BoatEntity boat, int side, ModelPart paddle, float limbSwing) {
        float time = boat.getRowingTime(side, limbSwing);
        paddle.xRot = (float) MathHelper.clampedLerp((-(float) Math.PI / 3F), -0.2617994F, (MathHelper.sin(-time) + 1.0F) / 2.0F);
        paddle.yRot = (float) MathHelper.clampedLerp((-(float) Math.PI / 4F), ((float) Math.PI / 4F), (MathHelper.sin(-time + 1.0F) + 1.0F) / 2.0F);
        if (side == 1) {
            paddle.yRot = (float) Math.PI - paddle.yRot;
        }
    }

    @Override
    public ImmutableList<ModelRenderer> parts() {
        return this.parts;
    }
}
