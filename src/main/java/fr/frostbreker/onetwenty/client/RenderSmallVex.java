package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.client.model.ModelSmallVex;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.entity.monster.EntityVex;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;

/** The vex with the model of 1.19.3. */
public class RenderSmallVex extends RenderLiving<EntityVex> {
    private static final ResourceLocation CALM = OneTwentyMod.id("textures/entity/illager/vex.png");
    private static final ResourceLocation CHARGING = OneTwentyMod.id("textures/entity/illager/vex_charging.png");

    public RenderSmallVex(RenderManager manager) {
        super(manager, new ModelSmallVex(), 0.3F);
        this.addLayer(new LayerHeldItem(this) {
            @Override
            protected void translateToHand(EnumHandSide side) {
                ((ModelSmallVex) RenderSmallVex.this.getMainModel()).moveToHand(side);
            }
        });
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityVex vex) {
        return vex.isCharging() ? CHARGING : CALM;
    }
}
