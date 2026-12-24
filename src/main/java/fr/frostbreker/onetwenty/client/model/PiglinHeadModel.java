package fr.frostbreker.onetwenty.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwenty.mixin.SkullTileEntityRendererAccessor;
import fr.frostbreker.onetwenty.objects.blocks.custom.PiglinHeadBlock;
import net.minecraft.client.renderer.entity.model.GenericHeadModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class PiglinHeadModel extends GenericHeadModel {
    private final ModelRenderer piglin;
    private final ModelRenderer leftEar;
    private final ModelRenderer rightEar;

    public PiglinHeadModel() {
        // The parent class has a head of another size, which is never drawn.
        super(0, 0, 64, 64);
        this.piglin = new ModelRenderer(this);
        this.piglin.texOffs(0, 0).addBox(-5.0F, -8.0F, -4.0F, 10.0F, 8.0F, 8.0F);
        this.piglin.texOffs(31, 1).addBox(-2.0F, -4.0F, -5.0F, 4.0F, 4.0F, 1.0F);
        this.piglin.texOffs(2, 4).addBox(2.0F, -2.0F, -5.0F, 1.0F, 2.0F, 1.0F);
        this.piglin.texOffs(2, 0).addBox(-3.0F, -2.0F, -5.0F, 1.0F, 2.0F, 1.0F);
        this.leftEar = new ModelRenderer(this, 51, 6);
        this.leftEar.setPos(4.5F, -6.0F, 0.0F);
        this.leftEar.addBox(0.0F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F);
        this.rightEar = new ModelRenderer(this, 39, 6);
        this.rightEar.setPos(-4.5F, -6.0F, 0.0F);
        this.rightEar.addBox(-1.0F, 0.0F, -2.0F, 1.0F, 5.0F, 4.0F);
        this.piglin.addChild(this.leftEar);
        this.piglin.addChild(this.rightEar);
    }

    /** Makes the game draw the head placed, worn and in the inventory. */
    public static void register() {
        SkullTileEntityRendererAccessor.onetwenty$getModels().put(PiglinHeadBlock.TYPE, new PiglinHeadModel());
        SkullTileEntityRendererAccessor.onetwenty$getSkins().put(PiglinHeadBlock.TYPE, new ResourceLocation("textures/entity/piglin/piglin.png"));
    }

    @Override
    public void setupAnim(float animation, float yRot, float xRot) {
        this.piglin.yRot = yRot * ((float) Math.PI / 180.0F);
        this.piglin.xRot = xRot * ((float) Math.PI / 180.0F);
        this.leftEar.zRot = -(MathHelper.cos(animation * (float) Math.PI * 0.24F) + 2.5F) * 0.2F;
        this.rightEar.zRot = (MathHelper.cos(animation * (float) Math.PI * 0.2F) + 2.5F) * 0.2F;
    }

    @Override
    public void renderToBuffer(MatrixStack poseStack, IVertexBuilder buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        this.piglin.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
    }
}
