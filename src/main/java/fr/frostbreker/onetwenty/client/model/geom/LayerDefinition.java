package fr.frostbreker.onetwenty.client.model.geom;

public final class LayerDefinition {
    private final MeshDefinition mesh;
    private final int texWidth;
    private final int texHeight;

    private LayerDefinition(MeshDefinition mesh, int texWidth, int texHeight) {
        this.mesh = mesh;
        this.texWidth = texWidth;
        this.texHeight = texHeight;
    }

    public static LayerDefinition create(MeshDefinition mesh, int texWidth, int texHeight) {
        return new LayerDefinition(mesh, texWidth, texHeight);
    }

    public ModelPart bakeRoot() {
        return this.mesh.getRoot().bake(this.texWidth, this.texHeight);
    }
}
