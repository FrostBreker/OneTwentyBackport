package fr.frostbreker.onetwenty.client.model.geom;

import java.util.LinkedHashMap;
import java.util.Map;

public final class PartDefinition {
    private final CubeListBuilder cubes;
    private final PartPose pose;
    private final Map<String, PartDefinition> children = new LinkedHashMap<>();

    PartDefinition(CubeListBuilder cubes, PartPose pose) {
        this.cubes = cubes;
        this.pose = pose;
    }

    public PartDefinition addOrReplaceChild(String name, CubeListBuilder cubes, PartPose pose) {
        PartDefinition child = new PartDefinition(cubes, pose);
        this.children.put(name, child);
        return child;
    }

    public PartDefinition getChild(String name) {
        return this.children.get(name);
    }

    ModelPart bake(int texWidth, int texHeight) {
        ModelPart part = new ModelPart(texWidth, texHeight);
        for (CubeListBuilder.Cube cube : this.cubes.cubes) {
            part.texOffs(cube.u, cube.v);
            part.mirror = cube.mirror;
            part.addBox(cube.x, cube.y, cube.z, cube.w, cube.h, cube.d,
                    cube.deformation.growX, cube.deformation.growY, cube.deformation.growZ);
        }
        part.mirror = false;
        part.setInitialPose(this.pose);
        for (Map.Entry<String, PartDefinition> entry : this.children.entrySet()) {
            part.addChild(entry.getKey(), entry.getValue().bake(texWidth, texHeight));
        }
        return part;
    }
}
