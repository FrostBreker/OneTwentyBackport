package fr.frostbreker.onetwenty.client.model;

import fr.frostbreker.onetwenty.entity.EntityCamel;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/** The camel, with its saddle, its bridle and the reins that its rider holds. */
public class ModelCamel extends AnimatedModel {
    private static final float OUTER = 0.1F;
    private final AnimatedPart head;
    private final AnimatedPart saddle;
    private final AnimatedPart bridle;
    private final AnimatedPart reins;

    public ModelCamel() {
        super("camel", 128, 0.45F, 1.834375F);
        AnimatedPart body = this.root.child("body", 0.0F, 4.0F, 9.5F).cube(0, 25, -7.5F, -12.0F, -23.5F, 15, 12, 27);
        body.child("hump", 0.0F, -12.0F, -10.0F).cube(74, 0, -4.5F, -5.0F, -5.5F, 9, 5, 11);
        body.child("tail", 0.0F, -9.0F, 3.5F).cube(122, 0, -1.5F, 0.0F, 0.0F, 3, 14, 0);
        this.saddle = body.child("saddle", 0.0F, 0.0F, 0.0F)
                .cube(74, 64, -4.5F, -17.0F, -15.5F, 9, 5, 11, OUTER)
                .cube(92, 114, -3.5F, -20.0F, -15.5F, 7, 3, 11, OUTER)
                .cube(0, 89, -7.5F, -12.0F, -23.5F, 15, 12, 27, OUTER);
        this.head = body.child("head", 0.0F, -3.0F, -19.5F)
                .cube(60, 24, -3.5F, -7.0F, -15.0F, 7, 8, 19)
                .cube(21, 0, -3.5F, -21.0F, -15.0F, 7, 14, 7)
                .cube(50, 0, -2.5F, -21.0F, -21.0F, 5, 5, 6);
        this.head.child("left_ear", 3.0F, -21.0F, -9.5F).cube(45, 0, -0.5F, 0.5F, -1.0F, 3, 1, 2);
        this.head.child("right_ear", -3.0F, -21.0F, -9.5F).cube(67, 0, -2.5F, 0.5F, -1.0F, 3, 1, 2);
        this.reins = this.head.child("reins", 0.0F, 0.0F, 0.0F)
                .cube(98, 42, 3.51F, -18.0F, -17.0F, 0, 7, 15)
                .cube(84, 57, -3.5F, -18.0F, -2.0F, 7, 7, 0)
                .cube(98, 42, -3.51F, -18.0F, -17.0F, 0, 7, 15);
        this.bridle = this.head.child("bridle", 0.0F, 0.0F, 0.0F)
                .cube(60, 87, -3.5F, -7.0F, -15.0F, 7, 8, 19, OUTER)
                .cube(21, 64, -3.5F, -21.0F, -15.0F, 7, 14, 7, OUTER)
                .cube(50, 64, -2.5F, -21.0F, -21.0F, 5, 5, 6, OUTER)
                .cube(74, 70, 2.5F, -19.0F, -18.0F, 1, 2, 2);
        this.bridle.mirror = true;
        this.bridle.cube(74, 70, -3.5F, -19.0F, -18.0F, 1, 2, 2);
        this.addLeg("left_front_leg", 0, 0, 4.9F, -10.5F);
        this.addLeg("right_front_leg", 0, 26, -4.9F, -10.5F);
        this.addLeg("left_hind_leg", 58, 16, 4.9F, 9.5F);
        this.addLeg("right_hind_leg", 94, 16, -4.9F, 9.5F);
    }

    private void addLeg(String name, int u, int v, float x, float z) {
        this.root.child(name, x, 1.0F, z).cube(u, v, -2.5F, 2.0F, -2.5F, 5, 21, 5);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch, float scale, Entity entity) {
        EntityCamel camel = (EntityCamel) entity;
        this.root.resetPose();
        float pitch = MathHelper.clamp(headPitch, -25.0F, 45.0F);
        if (camel.getDashCooldown() > 0) {
            // The head goes down with the dash and slowly comes up again.
            float left = camel.getDashCooldown() - (ageInTicks - camel.ticksExisted);
            pitch = MathHelper.clamp(pitch + 45.0F * left / EntityCamel.DASH_COOLDOWN, -25.0F, 70.0F);
        }
        this.head.rotateAngleY = (float) Math.toRadians(MathHelper.clamp(headYaw, -30.0F, 30.0F));
        this.head.rotateAngleX = (float) Math.toRadians(pitch);
        this.saddle.showModel = camel.isHorseSaddled();
        this.bridle.showModel = camel.isHorseSaddled();
        this.reins.showModel = camel.isHorseSaddled() && camel.isBeingRidden();
        this.animate("walk", (long) (limbSwing * 100.0F), Math.min(limbSwingAmount * 2.5F, 1.0F));
        this.animate(camel.sitAnimationState, "sit", ageInTicks);
        this.animate(camel.sitPoseAnimationState, "sit_pose", ageInTicks);
        this.animate(camel.sitUpAnimationState, "standup", ageInTicks);
        this.animate(camel.idleAnimationState, "idle", ageInTicks);
        this.animate(camel.dashAnimationState, "dash", ageInTicks);
    }
}
