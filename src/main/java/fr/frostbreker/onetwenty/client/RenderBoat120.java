package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.EntityBoat120;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBoat;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Draws the cherry boat and the bamboo raft, with the chest of the forms that have one. */
@SideOnly(Side.CLIENT)
public class RenderBoat120 extends RenderBoat {
    private static final ResourceLocation CHERRY = texture("boat/cherry");
    private static final ResourceLocation BAMBOO = texture("boat/bamboo");
    private static final ResourceLocation CHERRY_CHEST = texture("chest_boat/cherry");
    private static final ResourceLocation BAMBOO_CHEST = texture("chest_boat/bamboo");

    public RenderBoat120(RenderManager manager, boolean chest) {
        super(manager);
        this.modelBoat = new Model(chest);
    }

    private static ResourceLocation texture(String name) {
        return OneTwentyMod.id("textures/entity/" + name + ".png");
    }

    private static boolean isRaft(Entity boat) {
        return boat instanceof EntityBoat120 && ((EntityBoat120) boat).isRaft();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityBoat boat) {
        return isRaft(boat) ? BAMBOO : CHERRY;
    }

    /** The hull uses the texture of the boat without a chest. The chest is in the lower half of the other texture, 128x128 pixels large. */
    private static final class Model extends ModelBoat {
        private final ModelRenderer logs;
        private final ModelRenderer[] raftPaddles = new ModelRenderer[2];
        private final ModelRenderer[] boatPaddles;
        private final ModelRenderer[] boatChest;
        private final ModelRenderer[] raftChest;

        Model(boolean chest) {
            this.boatPaddles = this.paddles;
            this.logs = this.part(0, 0, 64).addBox(-14.0F, -11.0F, -4.0F, 28, 20, 4).addBox(-14.0F, -9.0F, -8.0F, 28, 16, 4);
            this.logs.setRotationPoint(0.0F, -2.0F, 1.0F);
            this.logs.rotateAngleX = 1.5708F;
            for (int side = 0; side < 2; side++) {
                this.raftPaddles[side] = this.part(side * 40, 24, 64).addBox(-1.0F, 0.0F, -5.0F, 2, 2, 18).addBox(side == 0 ? -1.001F : 0.001F, -3.0F, 8.0F, 1, 6, 7);
                this.raftPaddles[side].setRotationPoint(3.0F, -4.0F, side == 0 ? 9.0F : -9.0F);
                this.raftPaddles[side].rotateAngleZ = (float) Math.PI / 16.0F;
            }
            this.boatChest = chest ? this.chest(0.0F) : new ModelRenderer[0];
            this.raftChest = chest ? this.chest(-5.0F) : new ModelRenderer[0];
        }

        private ModelRenderer part(int u, int v, int textureHeight) {
            return new ModelRenderer(this, u, v).setTextureSize(128, textureHeight);
        }

        private ModelRenderer[] chest(float y) {
            ModelRenderer[] parts = {
                    this.part(0, 76, 128).addBox(0.0F, 0.0F, 0.0F, 12, 8, 12),
                    this.part(0, 59, 128).addBox(0.0F, 0.0F, 0.0F, 12, 4, 12),
                    this.part(0, 59, 128).addBox(0.0F, 0.0F, 0.0F, 2, 4, 1)};
            parts[0].setRotationPoint(-2.0F, y - 5.0F, -6.0F);
            parts[1].setRotationPoint(-2.0F, y - 9.0F, -6.0F);
            parts[2].setRotationPoint(-1.0F, y - 6.0F, -1.0F);
            for (ModelRenderer part : parts) {
                part.rotateAngleY = (float) -Math.PI / 2.0F;
            }
            return parts;
        }

        @Override
        public void render(Entity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, float scale) {
            boolean raft = isRaft(entity);
            this.paddles = raft ? this.raftPaddles : this.boatPaddles;
            if (raft) {
                GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
                this.logs.render(scale);
                this.renderPaddle((EntityBoat) entity, 0, scale, limbSwing);
                this.renderPaddle((EntityBoat) entity, 1, scale, limbSwing);
            } else {
                super.render(entity, limbSwing, limbSwingAmount, age, yaw, pitch, scale);
            }
            if (this.boatChest.length > 0) {
                Minecraft.getMinecraft().getTextureManager().bindTexture(raft ? BAMBOO_CHEST : CHERRY_CHEST);
            }
            for (ModelRenderer part : raft ? this.raftChest : this.boatChest) {
                part.render(scale);
            }
        }

        /** Water shows between the logs of a raft. */
        @Override
        public void renderMultipass(Entity entity, float limbSwing, float limbSwingAmount, float age, float yaw, float pitch, float scale) {
            if (!isRaft(entity)) {
                super.renderMultipass(entity, limbSwing, limbSwingAmount, age, yaw, pitch, scale);
            }
        }
    }
}
