package fr.frostbreker.onetwenty.client.renderer;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.client.model.CamelModel;
import fr.frostbreker.onetwenty.client.model.geom.ModelLayerLocation;
import fr.frostbreker.onetwenty.entity.custom.CamelEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class CamelRenderer extends MobRenderer<CamelEntity, CamelModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/camel/camel.png");

    public CamelRenderer(EntityRendererManager manager) {
        super(manager, new CamelModel(ModelLayerLocation.bake(CamelModel.LAYER_LOCATION)), 0.7F);
    }

    @Override
    public ResourceLocation getTextureLocation(CamelEntity entity) {
        return TEXTURE;
    }
}
