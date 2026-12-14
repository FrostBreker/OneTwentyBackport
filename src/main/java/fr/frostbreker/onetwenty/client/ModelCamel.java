package fr.frostbreker.onetwenty.client;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * Exact official Minecraft 1.20 Camel model (128x128): body, hump, tail, long neck + snout, ears, and 4 tall legs!
 */
public class ModelCamel extends ModelBase {
    private final ModelRenderer body, head, lf, rf, lh, rh;

    public ModelCamel() {
        this.textureWidth = 128;
        this.textureHeight = 128;

        this.body = new ModelRenderer(this, 0, 25);
        this.body.setRotationPoint(0.0F, 4.0F, 0.0F);
        this.body.addBox(-7.5F, -12.0F, -14.0F, 15, 12, 27);

        ModelRenderer hump = new ModelRenderer(this, 74, 0);
        hump.setRotationPoint(0.0F, -12.0F, -1.0F);
        hump.addBox(-4.5F, -5.0F, -5.5F, 9, 5, 11);
        this.body.addChild(hump);

        ModelRenderer tail = new ModelRenderer(this, 122, 0);
        tail.setRotationPoint(0.0F, -9.0F, 13.0F);
        tail.addBox(-1.5F, 0.0F, 0.0F, 3, 14, 0);
        this.body.addChild(tail);

        this.head = new ModelRenderer(this);
        this.head.setRotationPoint(0.0F, -3.0F, -10.0F);
        this.head.setTextureOffset(60, 24).addBox(-3.5F, -7.0F, -15.0F, 7, 8, 19);
        this.head.setTextureOffset(21, 0).addBox(-3.5F, -21.0F, -15.0F, 7, 14, 7);
        this.head.setTextureOffset(50, 0).addBox(-2.5F, -21.0F, -21.0F, 5, 5, 6);

        ModelRenderer leftEar = new ModelRenderer(this, 45, 0);
        leftEar.setRotationPoint(3.0F, -21.0F, -9.5F);
        leftEar.addBox(-0.5F, 0.5F, -1.0F, 3, 1, 2);
        this.head.addChild(leftEar);

        ModelRenderer rightEar = new ModelRenderer(this, 67, 0);
        rightEar.setRotationPoint(-3.0F, -21.0F, -9.5F);
        rightEar.addBox(-2.5F, 0.5F, -1.0F, 3, 1, 2);
        this.head.addChild(rightEar);

        this.lf = new ModelRenderer(this, 0, 0);
        this.lf.setRotationPoint(4.9F, 3.0F, -10.5F);
        this.lf.addBox(-2.5F, 0.0F, -2.5F, 5, 21, 5);

        this.rf = new ModelRenderer(this, 0, 26);
        this.rf.setRotationPoint(-4.9F, 3.0F, -10.5F);
        this.rf.addBox(-2.5F, 0.0F, -2.5F, 5, 21, 5);

        this.lh = new ModelRenderer(this, 58, 16);
        this.lh.setRotationPoint(4.9F, 3.0F, 9.5F);
        this.lh.addBox(-2.5F, 0.0F, -2.5F, 5, 21, 5);

        this.rh = new ModelRenderer(this, 94, 16);
        this.rh.setRotationPoint(-4.9F, 3.0F, 9.5F);
        this.rh.addBox(-2.5F, 0.0F, -2.5F, 5, 21, 5);
    }

    @Override
    public void render(Entity e, float ls, float lsa, float age, float yaw, float pitch, float scale) {
        this.head.rotateAngleY = yaw * ((float) Math.PI / 180.0F);
        this.head.rotateAngleX = pitch * ((float) Math.PI / 180.0F);
        float s = MathHelper.cos(ls * 0.6662F) * 1.1F * lsa;
        this.lf.rotateAngleX = s;
        this.rf.rotateAngleX = -s;
        this.lh.rotateAngleX = -s;
        this.rh.rotateAngleX = s;
        this.body.render(scale);
        this.head.render(scale);
        this.lf.render(scale);
        this.rf.render(scale);
        this.lh.render(scale);
        this.rh.render(scale);
    }
}
