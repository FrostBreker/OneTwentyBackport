package fr.frostbreker.onetwenty.client.model.geom;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.model.ModelRenderer;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/** A {@link ModelRenderer} that remembers its children by name, like the 1.17+ ModelPart. */
public class ModelPart extends ModelRenderer {
    public float xScale = 1.0F;
    public float yScale = 1.0F;
    public float zScale = 1.0F;
    private final Map<String, ModelPart> children = new LinkedHashMap<>();
    private PartPose initialPose = PartPose.ZERO;

    public ModelPart(int texWidth, int texHeight) {
        super(texWidth, texHeight, 0, 0);
    }

    public void addChild(String name, ModelPart child) {
        this.children.put(name, child);
        this.addChild(child);
    }

    public ModelPart getChild(String name) {
        ModelPart child = this.children.get(name);
        if (child == null) {
            throw new NoSuchElementException("Can't find part " + name);
        }
        return child;
    }

    public void setAllVisible(boolean visible) {
        this.visible = visible;
        for (ModelPart child : this.children.values()) {
            child.setAllVisible(visible);
        }
    }

    /** Finds a part among the children, their children and so on. */
    @Nullable
    public ModelPart findDescendant(String name) {
        ModelPart found = this.children.get(name);
        if (found == null) {
            for (ModelPart child : this.children.values()) {
                found = child.findDescendant(name);
                if (found != null) {
                    break;
                }
            }
        }
        return found;
    }

    /** Puts this part and its children back to the place that the layer gave them. */
    public void resetPose() {
        this.loadPose(this.initialPose);
        this.xScale = 1.0F;
        this.yScale = 1.0F;
        this.zScale = 1.0F;
        for (ModelPart child : this.children.values()) {
            child.resetPose();
        }
    }

    @Override
    public void translateAndRotate(MatrixStack stack) {
        super.translateAndRotate(stack);
        if (this.xScale != 1.0F || this.yScale != 1.0F || this.zScale != 1.0F) {
            stack.scale(this.xScale, this.yScale, this.zScale);
        }
    }

    void setInitialPose(PartPose pose) {
        this.initialPose = pose;
        this.loadPose(pose);
    }

    public void loadPose(PartPose pose) {
        this.setPos(pose.x, pose.y, pose.z);
        this.xRot = pose.xRot;
        this.yRot = pose.yRot;
        this.zRot = pose.zRot;
    }
}
