package fr.frostbreker.onetwenty.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityVex;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;

/** The vex since 1.19.3: a small body with a big head and two thin wings. */
public class ModelSmallVex extends ModelBase {
    private static final float DEGREE = (float) Math.PI / 180.0F;
    private static final float PIXEL = 0.0625F;
    private final AnimatedPart root;
    private final AnimatedPart head;
    private final AnimatedPart body;
    private final AnimatedPart rightArm;
    private final AnimatedPart leftArm;
    private final AnimatedPart rightWing;
    private final AnimatedPart leftWing;

    public ModelSmallVex() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        this.root = new AnimatedPart(this).child("root", 0.0F, -2.5F, 0.0F);
        this.head = this.root.child("head", 0.0F, 20.0F, 0.0F).cube(0, 0, -2.5F, -5.0F, -2.5F, 5, 5, 5);
        this.body = this.root.child("body", 0.0F, 20.0F, 0.0F).cube(0, 10, -1.5F, 0.0F, -1.0F, 3, 4, 2).cube(0, 16, -1.5F, 1.0F, -1.0F, 3, 5, 2, -0.2F);
        this.rightArm = this.body.child("right_arm", -1.75F, 0.25F, 0.0F).cube(23, 0, -1.25F, -0.5F, -1.0F, 2, 4, 2, -0.1F);
        this.leftArm = this.body.child("left_arm", 1.75F, 0.25F, 0.0F).cube(23, 6, -0.75F, -0.5F, -1.0F, 2, 4, 2, -0.1F);
        this.rightWing = this.body.child("right_wing", -0.5F, 1.0F, 1.0F).cube(16, 14, 0.0F, 0.0F, 0.0F, 0, 5, 8);
        this.leftWing = this.body.child("left_wing", 0.5F, 1.0F, 1.0F);
        this.leftWing.mirror = true;
        this.leftWing.cube(16, 14, 0.0F, 0.0F, 0.0F, 0, 5, 8);
    }

    @Override
    public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale) {
        this.setRotationAngles(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
        this.root.render(scale);
    }

    @Override
    public void setRotationAngles(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
        EntityVex vex = (EntityVex) entity;
        this.head.rotateAngleY = headYaw * DEGREE;
        this.head.rotateAngleX = headPitch * DEGREE;
        float sway = MathHelper.cos(age * 5.5F * DEGREE) * 0.1F;
        boolean charging = vex.isCharging();
        boolean bothEmpty = vex.getHeldItemMainhand().isEmpty() && vex.getHeldItemOffhand().isEmpty();
        this.body.rotateAngleX = charging ? 0.0F : 9.0F * DEGREE;
        pose(this.rightArm, 1.0F, sway, charging && (bothEmpty || !vex.getHeldItemMainhand().isEmpty()), bothEmpty);
        pose(this.leftArm, -1.0F, sway, charging && (bothEmpty || !vex.getHeldItemOffhand().isEmpty()), bothEmpty);
        float beat = (63.0F + MathHelper.cos(age * 45.836624F * DEGREE) * 16.2F) * DEGREE;
        pose(this.leftWing, 27.0F * DEGREE, beat, -27.0F * DEGREE);
        pose(this.rightWing, 27.0F * DEGREE, -beat, 27.0F * DEGREE);
    }

    /** An arm hangs beside the body, or points ahead during a charge: raised with a weapon, lower without. */
    private static void pose(AnimatedPart arm, float side, float sway, boolean charging, boolean empty) {
        if (charging) {
            pose(arm, (empty ? -70.0F : 210.0F) * DEGREE, side * 15.0F * DEGREE, side * (-27.0F * DEGREE - sway));
        } else {
            pose(arm, 0.0F, 0.0F, side * (36.0F * DEGREE + sway));
        }
    }

    private static void pose(AnimatedPart part, float x, float y, float z) {
        part.rotateAngleX = x;
        part.rotateAngleY = y;
        part.rotateAngleZ = z;
    }

    /** Moves to the end of an arm, for the item in it. */
    public void moveToHand(EnumHandSide side) {
        this.root.postRender(PIXEL);
        this.body.postRender(PIXEL);
        (side == EnumHandSide.RIGHT ? this.rightArm : this.leftArm).postRender(PIXEL);
        GlStateManager.scale(0.55F, 0.55F, 0.55F);
        GlStateManager.translate(side == EnumHandSide.RIGHT ? 0.046875F : -0.046875F, -0.15625F, 0.078125F);
    }
}
