package fr.frostbreker.onetwenty.client.model;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;

public class ModRaftModel extends ListModel<Boat> {
    private final ModelPart leftPaddle;
    private final ModelPart rightPaddle;
    private final ImmutableList<ModelPart> parts;

    public ModRaftModel(ModelPart root, boolean hasChest) {
        this.leftPaddle = root.getChild("left_paddle");
        this.rightPaddle = root.getChild("right_paddle");
        ImmutableList.Builder<ModelPart> builder = ImmutableList.builder();
        builder.add(root.getChild("bottom"), this.leftPaddle, this.rightPaddle);
        if (hasChest) {
            builder.add(root.getChild("chest_bottom"), root.getChild("chest_lid"), root.getChild("chest_lock"));
        }
        this.parts = builder.build();
    }

    public static LayerDefinition createBodyModel(boolean hasChest) {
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

        if (hasChest) {
            root.addOrReplaceChild("chest_bottom",
                    CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, 0.0F, 0.0F, 12.0F, 8.0F, 12.0F),
                    PartPose.offsetAndRotation(-2.0F, -10.1F, -6.0F, 0.0F, (float) (-Math.PI / 2.0D), 0.0F));
            root.addOrReplaceChild("chest_lid",
                    CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 12.0F, 4.0F, 12.0F),
                    PartPose.offsetAndRotation(-2.0F, -14.1F, -6.0F, 0.0F, (float) (-Math.PI / 2.0D), 0.0F));
            root.addOrReplaceChild("chest_lock",
                    CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 1.0F),
                    PartPose.offsetAndRotation(-1.0F, -11.1F, -1.0F, 0.0F, (float) (-Math.PI / 2.0D), 0.0F));
        }

        return LayerDefinition.create(mesh, 128, hasChest ? 128 : 64);
    }

    @Override
    public void setupAnim(Boat boat, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        animatePaddle(boat, 0, this.leftPaddle, limbSwing);
        animatePaddle(boat, 1, this.rightPaddle, limbSwing);
    }

    private static void animatePaddle(Boat boat, int side, ModelPart paddle, float limbSwing) {
        float time = boat.getRowingTime(side, limbSwing);
        paddle.xRot = Mth.clampedLerp((-(float) Math.PI / 3F), -0.2617994F, (Mth.sin(-time) + 1.0F) / 2.0F);
        paddle.yRot = Mth.clampedLerp((-(float) Math.PI / 4F), ((float) Math.PI / 4F), (Mth.sin(-time + 1.0F) + 1.0F) / 2.0F);
        if (side == 1) {
            paddle.yRot = (float) Math.PI - paddle.yRot;
        }
    }

    @Override
    public ImmutableList<ModelPart> parts() {
        return this.parts;
    }
}
