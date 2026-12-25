package fr.frostbreker.onetwenty.client.renderer;

import fr.frostbreker.onetwenty.client.model.SmallVexModel;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Vex;

public class SmallVexRenderer extends MobRenderer<Vex, SmallVexModel> {
    private static final ResourceLocation CALM = new ResourceLocation(Reference.MODID, "textures/entity/illager/vex.png");
    private static final ResourceLocation CHARGING = new ResourceLocation(Reference.MODID, "textures/entity/illager/vex_charging.png");

    public SmallVexRenderer(EntityRendererProvider.Context context) {
        super(context, new SmallVexModel(context.bakeLayer(SmallVexModel.LAYER)), 0.3F);
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    protected int getBlockLightLevel(Vex vex, BlockPos pos) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(Vex vex) {
        return vex.isCharging() ? CHARGING : CALM;
    }
}
