package fr.frostbreker.onetwenty.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwenty.client.model.geom.ModelPart;
import fr.frostbreker.onetwenty.entity.AnimationState;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.entity.Entity;

import java.util.Map;

/** A model that plays keyframe animations. */
public abstract class AnimatedModel<T extends Entity> extends EntityModel<T> {
    protected final ModelPart root;
    private final Map<String, EntityAnimation> animations;

    protected AnimatedModel(ModelPart root, Map<String, EntityAnimation> animations) {
        this.root = root;
        this.animations = animations;
    }

    protected void animate(AnimationState state, String animation, float ageInTicks) {
        state.updateTime(ageInTicks);
        if (state.isStarted()) {
            this.animate(animation, state.getAccumulatedTime(), 1.0F);
        }
    }

    protected void animate(String animation, long time, float strength) {
        this.animations.get(animation).apply(this.root::findDescendant, time, strength);
    }

    @Override
    public void renderToBuffer(MatrixStack stack, IVertexBuilder buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        this.root.render(stack, buffer, light, overlay, red, green, blue, alpha);
    }
}
