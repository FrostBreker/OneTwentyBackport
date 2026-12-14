package fr.frostbreker.onetwenty.client.renderer;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwenty.trim.ArmorTrim;
import fr.frostbreker.onetwenty.trim.TrimMaterial;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Optional;

@OnlyIn(Dist.CLIENT)
public class ArmorTrimLayer<T extends LivingEntity, M extends BipedModel<T>, A extends BipedModel<T>> extends LayerRenderer<T, M> {
    private final A innerModel;
    private final A outerModel;

    public ArmorTrimLayer(IEntityRenderer<T, M> parent, A innerModel, A outerModel) {
        super(parent);
        this.innerModel = innerModel;
        this.outerModel = outerModel;
    }

    @Override
    public void render(MatrixStack poseStack, IRenderTypeBuffer bufferSource, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        this.renderArmorTrimPiece(poseStack, bufferSource, entity, EquipmentSlotType.CHEST, packedLight, this.outerModel);
        this.renderArmorTrimPiece(poseStack, bufferSource, entity, EquipmentSlotType.LEGS, packedLight, this.innerModel);
        this.renderArmorTrimPiece(poseStack, bufferSource, entity, EquipmentSlotType.FEET, packedLight, this.outerModel);
        this.renderArmorTrimPiece(poseStack, bufferSource, entity, EquipmentSlotType.HEAD, packedLight, this.outerModel);
    }

    private void renderArmorTrimPiece(MatrixStack poseStack, IRenderTypeBuffer bufferSource, T entity,
                                      EquipmentSlotType slot, int packedLight, A model) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (!(stack.getItem() instanceof ArmorItem) || ((ArmorItem) stack.getItem()).getSlot() != slot) {
            return;
        }
        ArmorItem armorItem = (ArmorItem) stack.getItem();
        Optional<ArmorTrim> optionalTrim = ArmorTrim.getTrim(stack);
        if (!optionalTrim.isPresent()) {
            return;
        }

        ArmorTrim trim = optionalTrim.get();
        boolean isLeggings = slot == EquipmentSlotType.LEGS;
        this.getParentModel().copyPropertiesTo(model);
        setPartVisibility(model, slot);

        ResourceLocation texture = trim.pattern().getArmorTexture(isLeggings);
        TrimMaterial material = trim.material();
        IVertexBuilder consumer = ItemRenderer.getArmorFoilBuffer(
                bufferSource, RenderType.armorCutoutNoCull(texture), false, stack.hasFoil());

        model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY,
                material.r(), material.g(), material.b(), 1.0F);
    }

    private void setPartVisibility(A model, EquipmentSlotType slot) {
        model.setAllVisible(false);
        switch (slot) {
            case HEAD:
                model.head.visible = true;
                model.hat.visible = true;
                break;
            case CHEST:
                model.body.visible = true;
                model.rightArm.visible = true;
                model.leftArm.visible = true;
                break;
            case LEGS:
                model.body.visible = true;
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
                break;
            case FEET:
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
                break;
            default:
                break;
        }
    }
}
