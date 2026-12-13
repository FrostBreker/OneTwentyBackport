package fr.frostbreker.onetwenty.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.client.model.SnifferModel;
import fr.frostbreker.onetwenty.entity.custom.SnifferEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SnifferRenderer extends MobRenderer<SnifferEntity, SnifferModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/sniffer/sniffer.png");

    public SnifferRenderer(EntityRendererProvider.Context context) {
        super(context, new SnifferModel(context.bakeLayer(SnifferModel.LAYER_LOCATION)), 1.1F);
    }

    @Override
    protected void scale(SnifferEntity entity, PoseStack poseStack, float partialTick) {
        if (entity.isBaby()) {
            poseStack.scale(0.45F, 0.45F, 0.45F);
        }
        super.scale(entity, poseStack, partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(SnifferEntity entity) {
        return TEXTURE;
    }
}
