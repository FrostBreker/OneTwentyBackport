package fr.frostbreker.onetwenty.client.sign;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The board, the beam of the sign on a wall, and two ways to draw the chains. */
@SideOnly(Side.CLIENT)
class ModelHangingSign extends ModelBase {
    private final ModelRenderer board;
    private final ModelRenderer beam;
    private final ModelRenderer straightChains;
    private final ModelRenderer joinedChains;

    ModelHangingSign() {
        this.textureWidth = 64;
        this.textureHeight = 32;
        this.board = new ModelRenderer(this, 0, 12).addBox(-7.0F, 0.0F, -1.0F, 14, 10, 2);
        this.beam = new ModelRenderer(this, 0, 0).addBox(-8.0F, -6.0F, -2.0F, 16, 2, 4);
        this.straightChains = new ModelRenderer(this);
        for (int side = -1; side <= 1; side += 2) {
            for (int turn = -1; turn <= 1; turn += 2) {
                ModelRenderer chain = new ModelRenderer(this, turn < 0 ? 0 : 6, 6).addBox(-1.5F, 0.0F, 0.0F, 3, 6, 0);
                chain.setRotationPoint(side * 5.0F, -6.0F, 0.0F);
                chain.rotateAngleY = turn * (float) Math.PI / 4.0F;
                this.straightChains.addChild(chain);
            }
        }
        this.joinedChains = new ModelRenderer(this, 14, 6).addBox(-6.0F, -6.0F, 0.0F, 12, 6, 0);
    }

    void render(boolean wall, boolean attached) {
        this.board.render(0.0625F);
        if (wall) {
            this.beam.render(0.0625F);
        }
        (attached ? this.joinedChains : this.straightChains).render(0.0625F);
    }
}
