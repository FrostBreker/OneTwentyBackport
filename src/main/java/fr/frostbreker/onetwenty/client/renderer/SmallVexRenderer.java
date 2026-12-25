package fr.frostbreker.onetwenty.client.renderer;

import fr.frostbreker.onetwenty.client.model.SmallVexModel;
import fr.frostbreker.onetwenty.client.model.geom.ModelLayerLocation;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.HeldItemLayer;
import net.minecraft.entity.monster.VexEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;

public class SmallVexRenderer extends MobRenderer<VexEntity, SmallVexModel> {
    private static final ResourceLocation CALM = new ResourceLocation(Reference.MODID, "textures/entity/illager/vex.png");
    private static final ResourceLocation CHARGING = new ResourceLocation(Reference.MODID, "textures/entity/illager/vex_charging.png");

    public SmallVexRenderer(EntityRendererManager manager) {
        super(manager, new SmallVexModel(ModelLayerLocation.bake(SmallVexModel.LAYER)), 0.3F);
        this.addLayer(new HeldItemLayer<>(this));
    }

    @Override
    protected int getBlockLightLevel(VexEntity vex, BlockPos pos) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(VexEntity vex) {
        return vex.isCharging() ? CHARGING : CALM;
    }
}
