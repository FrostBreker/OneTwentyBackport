package fr.frostbreker.onetwenty.client.model.geom;

public final class MeshDefinition {
    private final PartDefinition root = new PartDefinition(CubeListBuilder.create(), PartPose.ZERO);

    public PartDefinition getRoot() {
        return this.root;
    }
}
