package fr.frostbreker.onetwenty.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.client.model.CamelModel;
import fr.frostbreker.onetwenty.entity.custom.CamelEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CamelRenderer extends MobRenderer<CamelEntity, CamelModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/camel/camel.png");

    public CamelRenderer(EntityRendererProvider.Context context) {
        super(context, new CamelModel(context.bakeLayer(CamelModel.LAYER_LOCATION)), 0.7F);
    }

    @Override
    protected void scale(CamelEntity entity, PoseStack poseStack, float partialTick) {
        if (entity.isBaby()) {
            poseStack.scale(0.5F, 0.5F, 0.5F);
        }
        super.scale(entity, poseStack, partialTick);
    }

    @Override
    public ResourceLocation getTextureLocation(CamelEntity entity) {
        return TEXTURE;
    }
}
