package fr.frostbreker.onetwenty.client;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class LayerArmorTrim implements LayerRenderer<EntityLivingBase> {
    private static final Map<String, Integer> MATERIAL_COLORS = new HashMap<>();
    static {
        MATERIAL_COLORS.put("iron", 0xECECEC);
        MATERIAL_COLORS.put("gold", 0xDEB12D);
        MATERIAL_COLORS.put("diamond", 0x6EECD2);
        MATERIAL_COLORS.put("emerald", 0x11A036);
        MATERIAL_COLORS.put("quartz", 0xE3D4C4);
        MATERIAL_COLORS.put("redstone", 0x971607);
        MATERIAL_COLORS.put("lapis", 0x21497B);
        MATERIAL_COLORS.put("copper", 0xB4684D);
        MATERIAL_COLORS.put("amethyst", 0x9A5CC6);
        MATERIAL_COLORS.put("netherite", 0x625859);
    }

    private final RenderLivingBase<?> renderer;
    private final ModelBiped modelLeggings = new ModelBiped(0.52F);
    private final ModelBiped modelArmor = new ModelBiped(1.02F);

    public LayerArmorTrim(RenderLivingBase<?> renderer) {
        this.renderer = renderer;
    }

    @Override
    public void doRenderLayer(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
                              float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        renderTrimSlot(entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, scale, EntityEquipmentSlot.HEAD);
        renderTrimSlot(entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, scale, EntityEquipmentSlot.CHEST);
        renderTrimSlot(entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, scale, EntityEquipmentSlot.LEGS);
        renderTrimSlot(entity, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, scale, EntityEquipmentSlot.FEET);
    }

    private void renderTrimSlot(EntityLivingBase entity, float limbSwing, float limbSwingAmount,
                                float partialTicks, float ageInTicks, float netHeadYaw, float headPitch,
                                float scale, EntityEquipmentSlot slot) {
        ItemStack stack = entity.getItemStackFromSlot(slot);
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemArmor)) return;
        if (!stack.hasTagCompound() || !stack.getTagCompound().hasKey("Trim")) return;

        NBTTagCompound trim = stack.getTagCompound().getCompoundTag("Trim");
        String patternStr = trim.getString("pattern");
        if (patternStr.isEmpty()) return;

        ResourceLocation patternId = new ResourceLocation(patternStr);
        boolean isLeggings = (slot == EntityEquipmentSlot.LEGS);
        ResourceLocation tex = new ResourceLocation(
                patternId.getNamespace(),
                "textures/trims/models/armor/" + patternId.getPath() + (isLeggings ? "_leggings.png" : ".png")
        );

        String matKey = trim.hasKey("material") ? trim.getString("material").toLowerCase(Locale.ROOT) : "iron";
        int rgb = MATERIAL_COLORS.getOrDefault(matKey, 0xECECEC);
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;

        ModelBiped model = isLeggings ? this.modelLeggings : this.modelArmor;
        model.setModelAttributes(this.renderer.getMainModel());
        model.setLivingAnimations(entity, limbSwing, limbSwingAmount, partialTicks);
        setModelSlotVisible(model, slot);

        this.renderer.bindTexture(tex);
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        GlStateManager.enablePolygonOffset();
        GlStateManager.doPolygonOffset(-1.0F, -1.0F);
        GlStateManager.color(r, g, b, 1.0F);

        model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disablePolygonOffset();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private static void setModelSlotVisible(ModelBiped model, EntityEquipmentSlot slot) {
        model.setVisible(false);
        switch (slot) {
            case HEAD:
                model.bipedHead.showModel = true;
                model.bipedHeadwear.showModel = true;
                break;
            case CHEST:
                model.bipedBody.showModel = true;
                model.bipedRightArm.showModel = true;
                model.bipedLeftArm.showModel = true;
                break;
            case LEGS:
                model.bipedBody.showModel = true;
                model.bipedRightLeg.showModel = true;
                model.bipedLeftLeg.showModel = true;
                break;
            case FEET:
                model.bipedRightLeg.showModel = true;
                model.bipedLeftLeg.showModel = true;
                break;
            default:
                break;
        }
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}
