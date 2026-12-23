package fr.frostbreker.onetwenty.client.model;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * 1.19 BoatModel extended with chest_bottom, chest_lid, and chest_lock (128x128 texture).
 */
public class ModChestBoatModel extends BoatModel {
    private final ImmutableList<ModelPart> partsWithChest;

    public ModChestBoatModel(ModelPart root) {
        super(root);
        ImmutableList.Builder<ModelPart> builder = ImmutableList.builder();
        builder.addAll(super.parts());
        builder.add(root.getChild("chest_bottom"));
        builder.add(root.getChild("chest_lid"));
        builder.add(root.getChild("chest_lock"));
        this.partsWithChest = builder.build();
    }

    @Override
    public ImmutableList<ModelPart> parts() {
        return this.partsWithChest;
    }

    public static LayerDefinition createChestBoatLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Standard boat geometry (matches vanilla BoatModel.createBodyModel)
        root.addOrReplaceChild("bottom",
                CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -9.0F, -3.0F, 28.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 3.0F, 1.0F, (float) Math.PI / 2F, 0.0F, 0.0F));
        root.addOrReplaceChild("back",
                CubeListBuilder.create().texOffs(0, 19).addBox(-13.0F, -7.0F, -1.0F, 18.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(-15.0F, 4.0F, 4.0F, 0.0F, (float) Math.PI * 1.5F, 0.0F));
        root.addOrReplaceChild("front",
                CubeListBuilder.create().texOffs(0, 27).addBox(-8.0F, -7.0F, -1.0F, 16.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(15.0F, 4.0F, 0.0F, 0.0F, (float) Math.PI / 2F, 0.0F));
        root.addOrReplaceChild("right",
                CubeListBuilder.create().texOffs(0, 35).addBox(-14.0F, -7.0F, -1.0F, 28.0F, 6.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 4.0F, -9.0F, 0.0F, (float) Math.PI, 0.0F));
        root.addOrReplaceChild("left",
                CubeListBuilder.create().texOffs(0, 43).addBox(-14.0F, -7.0F, -1.0F, 28.0F, 6.0F, 2.0F),
                PartPose.offset(0.0F, 4.0F, 9.0F));
        root.addOrReplaceChild("left_paddle",
                CubeListBuilder.create().texOffs(62, 0).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F)
                        .addBox(-1.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F),
                PartPose.offsetAndRotation(3.0F, -5.0F, 9.0F, 0.0F, 0.0F, 0.19634955F));
        root.addOrReplaceChild("right_paddle",
                CubeListBuilder.create().texOffs(62, 20).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F)
                        .addBox(0.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F),
                PartPose.offsetAndRotation(3.0F, -5.0F, -9.0F, 0.0F, (float) Math.PI, 0.19634955F));
        root.addOrReplaceChild("water_patch",
                CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -9.0F, -3.0F, 28.0F, 16.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, -3.0F, 1.0F, (float) Math.PI / 2F, 0.0F, 0.0F));

        // 1.19 Chest parts
        root.addOrReplaceChild("chest_bottom",
                CubeListBuilder.create().texOffs(0, 76).addBox(0.0F, 0.0F, 0.0F, 12.0F, 8.0F, 12.0F),
                PartPose.offsetAndRotation(-2.0F, -5.0F, -6.0F, 0.0F, (float) -Math.PI / 2F, 0.0F));
        root.addOrReplaceChild("chest_lid",
                CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 12.0F, 4.0F, 12.0F),
                PartPose.offsetAndRotation(-2.0F, -9.0F, -6.0F, 0.0F, (float) -Math.PI / 2F, 0.0F));
        root.addOrReplaceChild("chest_lock",
                CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 1.0F),
                PartPose.offsetAndRotation(-1.0F, -6.0F, -1.0F, 0.0F, (float) -Math.PI / 2F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }
}
