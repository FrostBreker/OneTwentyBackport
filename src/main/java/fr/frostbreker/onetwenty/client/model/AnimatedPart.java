package fr.frostbreker.onetwenty.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/** A part of a model that knows its children by name, its first place and its scale, for the keyframe animations. */
class AnimatedPart extends ModelRenderer {
    float scaleX = 1.0F;
    float scaleY = 1.0F;
    float scaleZ = 1.0F;
    private final ModelBase model;
    private final Map<String, AnimatedPart> children = new LinkedHashMap<>();
    private float startX;
    private float startY;
    private float startZ;

    AnimatedPart(ModelBase model) {
        super(model, 0, 0);
        this.model = model;
    }

    AnimatedPart child(String name, float x, float y, float z) {
        AnimatedPart child = new AnimatedPart(this.model);
        child.startX = x;
        child.startY = y;
        child.startZ = z;
        child.setRotationPoint(x, y, z);
        this.children.put(name, child);
        return child;
    }

    /** Adds a cube at this place of the texture. */
    AnimatedPart cube(int u, int v, float x, float y, float z, int width, int height, int depth, float grow) {
        this.setTextureOffset(u, v).addBox(x, y, z, width, height, depth, grow);
        return this;
    }

    AnimatedPart cube(int u, int v, float x, float y, float z, int width, int height, int depth) {
        return this.cube(u, v, x, y, z, width, height, depth, 0.0F);
    }

    /** Finds a part among the children, their children and so on. */
    @Nullable
    AnimatedPart find(String name) {
        AnimatedPart found = this.children.get(name);
        for (AnimatedPart child : this.children.values()) {
            if (found == null) {
                found = child.find(name);
            }
        }
        return found;
    }

    /** Puts this part and its children back to their first place. */
    void resetPose() {
        this.setRotationPoint(this.startX, this.startY, this.startZ);
        this.rotateAngleX = 0.0F;
        this.rotateAngleY = 0.0F;
        this.rotateAngleZ = 0.0F;
        this.scaleX = 1.0F;
        this.scaleY = 1.0F;
        this.scaleZ = 1.0F;
        for (AnimatedPart child : this.children.values()) {
            child.resetPose();
        }
    }

    @Override
    public void render(float scale) {
        if (this.isHidden || !this.showModel) {
            return;
        }
        float x = this.rotationPointX;
        float y = this.rotationPointY;
        float z = this.rotationPointZ;
        float angleX = this.rotateAngleX;
        float angleY = this.rotateAngleY;
        float angleZ = this.rotateAngleZ;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x * scale, y * scale, z * scale);
        GlStateManager.rotate((float) Math.toDegrees(angleZ), 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate((float) Math.toDegrees(angleY), 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((float) Math.toDegrees(angleX), 1.0F, 0.0F, 0.0F);
        if (this.scaleX != 1.0F || this.scaleY != 1.0F || this.scaleZ != 1.0F) {
            GlStateManager.scale(this.scaleX, this.scaleY, this.scaleZ);
        }
        // The place is done: only the cubes are left for the game.
        this.setRotationPoint(0.0F, 0.0F, 0.0F);
        this.rotateAngleX = 0.0F;
        this.rotateAngleY = 0.0F;
        this.rotateAngleZ = 0.0F;
        super.render(scale);
        this.setRotationPoint(x, y, z);
        this.rotateAngleX = angleX;
        this.rotateAngleY = angleY;
        this.rotateAngleZ = angleZ;
        for (AnimatedPart child : this.children.values()) {
            child.render(scale);
        }
        GlStateManager.popMatrix();
    }
}
