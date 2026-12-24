package fr.frostbreker.onetwenty.client.model;

import fr.frostbreker.onetwenty.entity.AnimationState;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;

import java.util.Map;

/** A model that plays keyframe animations. */
abstract class AnimatedModel extends ModelBase {
    final AnimatedPart root;
    private final Map<String, EntityAnimation> animations;
    private final float babyScale;
    private final float babyOffset;

    AnimatedModel(String entity, int textureSize, float babyScale, float babyOffset) {
        this.textureWidth = textureSize;
        this.textureHeight = textureSize;
        this.root = new AnimatedPart(this);
        this.animations = EntityAnimation.load(entity);
        this.babyScale = babyScale;
        this.babyOffset = babyOffset;
    }

    void animate(AnimationState state, String animation, float ageInTicks) {
        state.updateTime(ageInTicks);
        if (state.isStarted()) {
            this.animate(animation, state.getAccumulatedTime(), 1.0F);
        }
    }

    void animate(String animation, long time, float strength) {
        this.animations.get(animation).apply(this.root::find, time, strength);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, entity);
        GlStateManager.pushMatrix();
        if (this.isChild) {
            GlStateManager.scale(this.babyScale, this.babyScale, this.babyScale);
            GlStateManager.translate(0.0F, this.babyOffset, 0.0F);
        }
        this.root.render(scale);
        GlStateManager.popMatrix();
    }
}
