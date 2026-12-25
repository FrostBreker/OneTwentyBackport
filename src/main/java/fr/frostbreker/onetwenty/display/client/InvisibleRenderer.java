package fr.frostbreker.onetwenty.display.client;

import fr.frostbreker.onetwenty.display.InteractionEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.AtlasTexture;
import net.minecraft.util.ResourceLocation;

/** Draws nothing. */
public class InvisibleRenderer extends EntityRenderer<InteractionEntity> {
    public InvisibleRenderer(EntityRendererManager manager) {
        super(manager);
    }

    @Override
    public ResourceLocation getTextureLocation(InteractionEntity entity) {
        return AtlasTexture.LOCATION_BLOCKS;
    }
}
