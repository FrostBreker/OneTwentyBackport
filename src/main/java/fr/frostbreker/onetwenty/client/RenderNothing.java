package fr.frostbreker.onetwenty.client;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/** Draws nothing. */
public class RenderNothing<T extends Entity> extends Render<T> {
    public RenderNothing(RenderManager manager) {
        super(manager);
    }

    @Override
    protected ResourceLocation getEntityTexture(T entity) {
        return null;
    }

    @Override
    public void doRender(T entity, double x, double y, double z, float yaw, float partialTicks) {
    }
}
