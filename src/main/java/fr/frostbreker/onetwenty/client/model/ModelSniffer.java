package fr.frostbreker.onetwenty.client.model;

import fr.frostbreker.onetwenty.entity.EntitySniffer;
import net.minecraft.entity.Entity;

/** The sniffer. A snifflet is half as big, with a larger head. */
public class ModelSniffer extends AnimatedModel {
    private final AnimatedPart head;

    public ModelSniffer() {
        super("sniffer", 192, 0.5F, 1.5F);
        AnimatedPart bone = this.root.child("bone", 0.0F, 5.0F, 0.0F);
        AnimatedPart body = bone.child("body", 0.0F, 0.0F, 0.0F)
                .cube(62, 68, -12.5F, -14.0F, -20.0F, 25, 29, 40)
                .cube(62, 0, -12.5F, -14.0F, -20.0F, 25, 24, 40, 0.5F)
                .cube(87, 68, -12.5F, 12.0F, -20.0F, 25, 0, 40);
        String[] rows = {"front", "mid", "hind"};
        for (int row = 0; row < rows.length; row++) {
            bone.child("right_" + rows[row] + "_leg", -7.5F, 10.0F, -15.0F + row * 15.0F).cube(32, 87 + row * 18, -3.5F, -1.0F, -4.0F, 7, 10, 8);
            bone.child("left_" + rows[row] + "_leg", 7.5F, 10.0F, -15.0F + row * 15.0F).cube(0, 87 + row * 18, -3.5F, -1.0F, -4.0F, 7, 10, 8);
        }
        this.head = body.child("head", 0.0F, 6.5F, -19.48F)
                .cube(8, 15, -6.5F, -7.5F, -11.5F, 13, 18, 11)
                .cube(8, 4, -6.5F, 7.5F, -11.5F, 13, 0, 11);
        this.head.child("left_ear", 6.51F, -7.5F, -4.51F).cube(2, 0, 0.0F, 0.0F, -3.0F, 1, 19, 7);
        this.head.child("right_ear", -6.51F, -7.5F, -4.51F).cube(48, 0, -1.0F, 0.0F, -3.0F, 1, 19, 7);
        this.head.child("nose", 0.0F, -4.5F, -11.5F).cube(10, 45, -6.5F, -2.0F, -9.0F, 13, 2, 9);
        this.head.child("lower_beak", 0.0F, 2.5F, -12.5F).cube(10, 57, -6.5F, -7.0F, -8.0F, 13, 12, 9);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float headYaw, float headPitch, float scale, Entity entity) {
        EntitySniffer sniffer = (EntitySniffer) entity;
        this.root.resetPose();
        this.head.rotateAngleY = (float) Math.toRadians(headYaw);
        this.head.rotateAngleX = (float) Math.toRadians(headPitch);
        this.animate(sniffer.isSearching() ? "sniff_search" : "walk", (long) (limbSwing * 450.0F), Math.min(limbSwingAmount * 100.0F, 1.0F));
        this.animate(sniffer.diggingAnimationState, "dig", ageInTicks);
        this.animate(sniffer.sniffingAnimationState, "longsniff", ageInTicks);
        this.animate(sniffer.risingAnimationState, "stand_up", ageInTicks);
        this.animate(sniffer.feelingHappyAnimationState, "happy", ageInTicks);
        this.animate(sniffer.scentingAnimationState, "sniffsniff", ageInTicks);
        if (this.isChild) {
            this.animate("baby_transform", 0L, 1.0F);
        }
    }
}
