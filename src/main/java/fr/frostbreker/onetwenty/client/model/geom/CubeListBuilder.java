package fr.frostbreker.onetwenty.client.model.geom;

import java.util.ArrayList;
import java.util.List;

public final class CubeListBuilder {
    final List<Cube> cubes = new ArrayList<>();
    private int u;
    private int v;
    private boolean mirror;

    public static CubeListBuilder create() {
        return new CubeListBuilder();
    }

    public CubeListBuilder texOffs(int u, int v) {
        this.u = u;
        this.v = v;
        return this;
    }

    public CubeListBuilder mirror() {
        return this.mirror(true);
    }

    public CubeListBuilder mirror(boolean mirror) {
        this.mirror = mirror;
        return this;
    }

    public CubeListBuilder addBox(float x, float y, float z, float w, float h, float d) {
        return this.addBox(x, y, z, w, h, d, CubeDeformation.NONE);
    }

    public CubeListBuilder addBox(float x, float y, float z, float w, float h, float d, CubeDeformation deformation) {
        this.cubes.add(new Cube(this.u, this.v, x, y, z, w, h, d, deformation, this.mirror));
        return this;
    }

    public CubeListBuilder addBox(float x, float y, float z, float w, float h, float d, boolean mirror) {
        this.cubes.add(new Cube(this.u, this.v, x, y, z, w, h, d, CubeDeformation.NONE, mirror));
        return this;
    }

    static final class Cube {
        final int u, v;
        final float x, y, z, w, h, d;
        final CubeDeformation deformation;
        final boolean mirror;

        Cube(int u, int v, float x, float y, float z, float w, float h, float d, CubeDeformation deformation, boolean mirror) {
            this.u = u;
            this.v = v;
            this.x = x;
            this.y = y;
            this.z = z;
            this.w = w;
            this.h = h;
            this.d = d;
            this.deformation = deformation;
            this.mirror = mirror;
        }
    }
}
