package fr.frostbreker.onetwenty.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.frostbreker.onetwenty.entity.AnimationState;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.world.entity.Entity;

import java.util.LinkedHashMap;
import java.util.Map;

/** A model that plays keyframe animations. The parts of 1.18.2 have no scale, so this model draws the scaled parts itself. */
public abstract class AnimatedModel<T extends Entity> extends HierarchicalModel<T> {
    protected final ModelPart root;
    private final Map<String, Part> parts = new LinkedHashMap<>();
    private final Map<String, EntityAnimation> animations;

    protected AnimatedModel(ModelPart root, Map<String, EntityAnimation> animations) {
        this.root = root;
        this.animations = animations;
    }

    /** Remembers the place of a part. The parent must be there first; without a parent the part belongs to the root. */
    protected ModelPart part(String parent, String name) {
        Part above = parent == null ? null : this.parts.get(parent);
        ModelPart part = (above == null ? this.root : above.part).getChild(name);
        this.parts.put(name, new Part(part, above));
        return part;
    }

    protected void resetPose() {
        for (Part part : this.parts.values()) {
            part.reset();
        }
    }

    protected void animate(AnimationState state, String animation, float ageInTicks) {
        state.updateTime(ageInTicks);
        if (state.isStarted()) {
            this.animate(animation, state.getAccumulatedTime(), 1.0F);
        }
    }

    protected void animate(String animation, long time, float strength) {
        this.animations.get(animation).apply(this.parts::get, time, strength);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        for (Part part : this.parts.values()) {
            if (part.isScaled()) {
                part.wasVisible = part.part.visible;
                part.part.visible = false;
            }
        }
        this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
        for (Part part : this.parts.values()) {
            if (part.isScaled() && part.wasVisible) {
                poseStack.pushPose();
                this.root.translateAndRotate(poseStack);
                part.place(poseStack);
                PartPose pose = part.part.storePose();
                part.part.loadPose(PartPose.ZERO);
                part.part.visible = true;
                part.part.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
                part.part.visible = false;
                part.part.loadPose(pose);
                poseStack.popPose();
            }
        }
        for (Part part : this.parts.values()) {
            if (part.isScaled()) {
                part.part.visible = part.wasVisible;
            }
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    /** A part with its first pose and its scale. */
    static final class Part {
        final ModelPart part;
        private final Part parent;
        private final PartPose initialPose;
        float xScale = 1.0F;
        float yScale = 1.0F;
        float zScale = 1.0F;
        private boolean wasVisible;

        private Part(ModelPart part, Part parent) {
            this.part = part;
            this.parent = parent;
            this.initialPose = part.storePose();
        }

        private void reset() {
            this.part.loadPose(this.initialPose);
            this.xScale = 1.0F;
            this.yScale = 1.0F;
            this.zScale = 1.0F;
        }

        private boolean isScaled() {
            return this.xScale != 1.0F || this.yScale != 1.0F || this.zScale != 1.0F;
        }

        private void place(PoseStack poseStack) {
            if (this.parent != null) {
                this.parent.place(poseStack);
            }
            this.part.translateAndRotate(poseStack);
            poseStack.scale(this.xScale, this.yScale, this.zScale);
        }
    }
}
