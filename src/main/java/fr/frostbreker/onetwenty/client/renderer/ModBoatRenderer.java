package fr.frostbreker.onetwenty.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import org.joml.Quaternionf;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.client.model.ModRaftModel;
import fr.frostbreker.onetwenty.entity.custom.ModBoatEntity;
import fr.frostbreker.onetwenty.entity.custom.ModChestBoatEntity;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;

public class ModBoatRenderer extends BoatRenderer {
    public static final ModelLayerLocation CHERRY_BOAT_LAYER =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "boat/cherry"), "main");
    public static final ModelLayerLocation CHERRY_CHEST_BOAT_LAYER =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "chest_boat/cherry"), "main");
    public static final ModelLayerLocation BAMBOO_RAFT_LAYER =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "boat/bamboo"), "main");
    public static final ModelLayerLocation BAMBOO_CHEST_RAFT_LAYER =
            new ModelLayerLocation(new ResourceLocation(OneTwentyMod.MOD_ID, "chest_boat/bamboo"), "main");

    private final ResourceLocation cherryTexture;
    private final ListModel<Boat> cherryModel;
    private final ResourceLocation bambooTexture;
    private final ModRaftModel bambooModel;

    public ModBoatRenderer(EntityRendererProvider.Context context, boolean hasChest) {
        super(context, hasChest);
        this.cherryTexture = new ResourceLocation(OneTwentyMod.MOD_ID, getTextureLocation(ModBoatEntity.Type.CHERRY, hasChest));
        this.cherryModel = hasChest
                ? new ChestBoatModel(context.bakeLayer(CHERRY_CHEST_BOAT_LAYER))
                : new BoatModel(context.bakeLayer(CHERRY_BOAT_LAYER));
        this.bambooTexture = new ResourceLocation(OneTwentyMod.MOD_ID, getTextureLocation(ModBoatEntity.Type.BAMBOO, hasChest));
        this.bambooModel = new ModRaftModel(context.bakeLayer(hasChest ? BAMBOO_CHEST_RAFT_LAYER : BAMBOO_RAFT_LAYER), hasChest);
    }

    private static String getTextureLocation(ModBoatEntity.Type type, boolean hasChest) {
        return hasChest
                ? "textures/entity/chest_boat/" + type.getName() + ".png"
                : "textures/entity/boat/" + type.getName() + ".png";
    }

    private ModBoatEntity.Type getVariant(Boat boat) {
        if (boat instanceof ModBoatEntity modBoat) {
            return modBoat.getModVariant();
        } else if (boat instanceof ModChestBoatEntity modChestBoat) {
            return modChestBoat.getModVariant();
        }
        return ModBoatEntity.Type.CHERRY;
    }

    @Override
    public Pair<ResourceLocation, ListModel<Boat>> getModelWithLocation(Boat boat) {
        if (getVariant(boat) == ModBoatEntity.Type.BAMBOO) {
            return Pair.of(this.bambooTexture, this.bambooModel);
        }
        return Pair.of(this.cherryTexture, this.cherryModel);
    }

    @Override
    public void render(Boat boat, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource bufferSource, int packedLight) {
        if (getVariant(boat) != ModBoatEntity.Type.BAMBOO) {
            super.render(boat, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
            return;
        }

        // Render authentic Bamboo Raft (using ModRaftModel, no waterPatch cutout)
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.375D, 0.0D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
        float hurtTime = (float) boat.getHurtTime() - partialTicks;
        float damage = boat.getDamage() - partialTicks;
        if (damage < 0.0F) {
            damage = 0.0F;
        }
        if (hurtTime > 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurtTime) * hurtTime * damage / 10.0F * (float) boat.getHurtDir()));
        }
        float bubbleAngle = boat.getBubbleAngle(partialTicks);
        if (!Mth.equal(bubbleAngle, 0.0F)) {
            poseStack.mulPose(new Quaternionf().setAngleAxis(boat.getBubbleAngle(partialTicks) * ((float) Math.PI / 180.0F), 1.0F, 0.0F, 1.0F));
        }

        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        ListModel<Boat> model = this.bambooModel;
        model.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);
        VertexConsumer consumer = bufferSource.getBuffer(model.renderType(this.bambooTexture));
        model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();
    }
}
