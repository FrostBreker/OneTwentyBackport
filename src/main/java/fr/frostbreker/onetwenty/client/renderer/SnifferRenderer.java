package fr.frostbreker.onetwenty.client.renderer;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.client.model.SnifferModel;
import fr.frostbreker.onetwenty.client.model.geom.ModelLayerLocation;
import fr.frostbreker.onetwenty.entity.custom.SnifferEntity;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class SnifferRenderer extends MobRenderer<SnifferEntity, SnifferModel> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(OneTwentyMod.MOD_ID, "textures/entity/sniffer/sniffer.png");

    public SnifferRenderer(EntityRendererManager manager) {
        super(manager, new SnifferModel(ModelLayerLocation.bake(SnifferModel.LAYER_LOCATION)), 1.1F);
    }

    @Override
    public ResourceLocation getTextureLocation(SnifferEntity entity) {
        return TEXTURE;
    }
}
