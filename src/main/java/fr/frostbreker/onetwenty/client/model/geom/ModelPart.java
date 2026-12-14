package fr.frostbreker.onetwenty.client.model.geom;

import net.minecraft.client.renderer.model.ModelRenderer;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/** A {@link ModelRenderer} that remembers its children by name, like the 1.17+ ModelPart. */
public class ModelPart extends ModelRenderer {
    private final Map<String, ModelPart> children = new LinkedHashMap<>();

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

    public void loadPose(PartPose pose) {
        this.setPos(pose.x, pose.y, pose.z);
        this.xRot = pose.xRot;
        this.yRot = pose.yRot;
        this.zRot = pose.zRot;
    }
}
