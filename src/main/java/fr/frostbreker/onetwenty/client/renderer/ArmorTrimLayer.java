package fr.frostbreker.onetwenty.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.frostbreker.onetwenty.trim.ArmorTrim;
import fr.frostbreker.onetwenty.trim.TrimMaterial;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public class ArmorTrimLayer<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private final A innerModel;
    private final A outerModel;

    public ArmorTrimLayer(RenderLayerParent<T, M> parent, A innerModel, A outerModel) {
        super(parent);
        this.innerModel = innerModel;
        this.outerModel = outerModel;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        this.renderArmorTrimPiece(poseStack, bufferSource, entity, EquipmentSlot.CHEST, packedLight, this.outerModel);
        this.renderArmorTrimPiece(poseStack, bufferSource, entity, EquipmentSlot.LEGS, packedLight, this.innerModel);
        this.renderArmorTrimPiece(poseStack, bufferSource, entity, EquipmentSlot.FEET, packedLight, this.outerModel);
        this.renderArmorTrimPiece(poseStack, bufferSource, entity, EquipmentSlot.HEAD, packedLight, this.outerModel);
    }

    private void renderArmorTrimPiece(PoseStack poseStack, MultiBufferSource bufferSource, T entity,
                                      EquipmentSlot slot, int packedLight, A model) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (!(stack.getItem() instanceof ArmorItem armorItem) || armorItem.getEquipmentSlot() != slot) {
            return;
        }
        Optional<ArmorTrim> optionalTrim = ArmorTrim.getTrim(stack);
        if (optionalTrim.isEmpty()) {
            return;
        }

        ArmorTrim trim = optionalTrim.get();
        boolean isLeggings = slot == EquipmentSlot.LEGS;
        this.getParentModel().copyPropertiesTo(model);
        setPartVisibility(model, slot);

        ResourceLocation texture = trim.pattern().getArmorTexture(isLeggings);
        TrimMaterial material = trim.material();
        VertexConsumer consumer = ItemRenderer.getArmorFoilBuffer(
                bufferSource, RenderType.armorCutoutNoCull(texture), false, stack.hasFoil());

        model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                material.r(), material.g(), material.b(), 1.0F);
    }

    private void setPartVisibility(A model, EquipmentSlot slot) {
        model.setAllVisible(false);
        switch (slot) {
            case HEAD -> {
                model.head.visible = true;
                model.hat.visible = true;
            }
            case CHEST -> {
                model.body.visible = true;
                model.rightArm.visible = true;
                model.leftArm.visible = true;
            }
            case LEGS -> {
                model.body.visible = true;
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            }
            case FEET -> {
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            }
            default -> {
            }
        }
    }
}
