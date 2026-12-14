package fr.frostbreker.onetwenty.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Exact official Minecraft 1.20 Sniffer model (192x192): body, mossy outer shell,
 * head, left/right ears, nose, lower beak, and all 6 legs!
 */
public class ModelSniffer extends ModelBase {
    private final ModelRenderer bone;
    private final ModelRenderer head;
    private final ModelRenderer leftFrontLeg, leftMidLeg, leftHindLeg;
    private final ModelRenderer rightFrontLeg, rightMidLeg, rightHindLeg;

    public ModelSniffer() {
        this.textureWidth = 192;
        this.textureHeight = 192;

        this.bone = new ModelRenderer(this);
        this.bone.setRotationPoint(0.0F, 5.0F, 0.0F);

        ModelRenderer body = new ModelRenderer(this);
        body.setTextureOffset(62, 68).addBox(-12.5F, -14.0F, -20.0F, 25, 29, 40, 0.0F);
        body.setTextureOffset(62, 0).addBox(-12.5F, -14.0F, -20.0F, 25, 24, 40, 0.5F);
        body.setTextureOffset(87, 68).addBox(-12.5F, 12.0F, -20.0F, 25, 0, 40, 0.0F);
        this.bone.addChild(body);

        this.head = new ModelRenderer(this);
        this.head.setRotationPoint(0.0F, 6.5F, -19.48F);
        this.head.setTextureOffset(8, 15).addBox(-6.5F, -7.5F, -11.5F, 13, 18, 11, 0.0F);
        this.head.setTextureOffset(8, 4).addBox(-6.5F, 7.5F, -11.5F, 13, 0, 11, 0.0F);

        ModelRenderer leftEar = new ModelRenderer(this, 2, 0);
        leftEar.setRotationPoint(6.51F, -7.5F, -4.51F);
        leftEar.addBox(0.0F, 0.0F, -3.0F, 1, 19, 7, 0.0F);
        this.head.addChild(leftEar);

        ModelRenderer rightEar = new ModelRenderer(this, 48, 0);
        rightEar.setRotationPoint(-6.51F, -7.5F, -4.51F);
        rightEar.addBox(-1.0F, 0.0F, -3.0F, 1, 19, 7, 0.0F);
        this.head.addChild(rightEar);

        ModelRenderer nose = new ModelRenderer(this, 10, 45);
        nose.setRotationPoint(0.0F, -4.5F, -11.5F);
        nose.addBox(-6.5F, -2.0F, -9.0F, 13, 2, 9, 0.0F);
        this.head.addChild(nose);

        ModelRenderer lowerBeak = new ModelRenderer(this, 10, 57);
        lowerBeak.setRotationPoint(0.0F, 2.5F, -12.5F);
        lowerBeak.addBox(-6.5F, -7.0F, -8.0F, 13, 12, 9, 0.0F);
        this.head.addChild(lowerBeak);
        body.addChild(this.head);

        this.rightFrontLeg = new ModelRenderer(this, 32, 87);
        this.rightFrontLeg.setRotationPoint(-7.5F, 10.0F, -15.0F);
        this.rightFrontLeg.addBox(-3.5F, -1.0F, -4.0F, 7, 10, 8, 0.0F);
        this.bone.addChild(this.rightFrontLeg);

        this.rightMidLeg = new ModelRenderer(this, 32, 105);
        this.rightMidLeg.setRotationPoint(-7.5F, 10.0F, 0.0F);
        this.rightMidLeg.addBox(-3.5F, -1.0F, -4.0F, 7, 10, 8, 0.0F);
        this.bone.addChild(this.rightMidLeg);

        this.rightHindLeg = new ModelRenderer(this, 32, 123);
        this.rightHindLeg.setRotationPoint(-7.5F, 10.0F, 15.0F);
        this.rightHindLeg.addBox(-3.5F, -1.0F, -4.0F, 7, 10, 8, 0.0F);
        this.bone.addChild(this.rightHindLeg);

        this.leftFrontLeg = new ModelRenderer(this, 0, 87);
        this.leftFrontLeg.setRotationPoint(7.5F, 10.0F, -15.0F);
        this.leftFrontLeg.addBox(-3.5F, -1.0F, -4.0F, 7, 10, 8, 0.0F);
        this.bone.addChild(this.leftFrontLeg);

        this.leftMidLeg = new ModelRenderer(this, 0, 105);
        this.leftMidLeg.setRotationPoint(7.5F, 10.0F, 0.0F);
        this.leftMidLeg.addBox(-3.5F, -1.0F, -4.0F, 7, 10, 8, 0.0F);
        this.bone.addChild(this.leftMidLeg);

        this.leftHindLeg = new ModelRenderer(this, 0, 123);
        this.leftHindLeg.setRotationPoint(7.5F, 10.0F, 15.0F);
        this.leftHindLeg.addBox(-3.5F, -1.0F, -4.0F, 7, 10, 8, 0.0F);
        this.bone.addChild(this.leftHindLeg);
    }

    @Override
    public void render(Entity e, float ls, float lsa, float age, float yaw, float pitch, float scale) {
        this.head.rotateAngleY = yaw * ((float) Math.PI / 180.0F);
        this.head.rotateAngleX = pitch * ((float) Math.PI / 180.0F);
        float s = MathHelper.cos(ls * 0.6662F) * 1.0F * lsa;
        this.leftFrontLeg.rotateAngleX = s;
        this.rightFrontLeg.rotateAngleX = -s;
        this.leftMidLeg.rotateAngleX = -s;
        this.rightMidLeg.rotateAngleX = s;
        this.leftHindLeg.rotateAngleX = s;
        this.rightHindLeg.rotateAngleX = -s;
        this.bone.render(scale);
    }
}
