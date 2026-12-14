package fr.frostbreker.onetwenty.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class ModSmithingScreen extends AbstractContainerScreen<ModSmithingMenu> {
    private static final ResourceLocation SMITHING_LOCATION =
            new ResourceLocation(OneTwentyMod.MOD_ID, "textures/gui/container/new_smithing.png");

    private ArmorStand armorStandPreview;

    public ModSmithingScreen(ModSmithingMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.titleLabelX = 44;
        this.titleLabelY = 15;
    }

    @Override
    protected void init() {
        super.init();
        if (this.minecraft != null && this.minecraft.level != null) {
            this.armorStandPreview = new ArmorStand(this.minecraft.level, 0.0D, 0.0D, 0.0D);
            CompoundTag standTag = new CompoundTag();
            standTag.putBoolean("NoBasePlate", true);
            standTag.putBoolean("ShowArms", true);
            this.armorStandPreview.readAdditionalSaveData(standTag);
            this.armorStandPreview.yBodyRot = 210.0F;
            this.armorStandPreview.setXRot(25.0F);
            this.armorStandPreview.yHeadRot = this.armorStandPreview.getYRot();
            this.armorStandPreview.yHeadRotO = this.armorStandPreview.getYRot();
        }
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);
        this.renderTooltip(poseStack, mouseX, mouseY);
    }

    @Override
    protected void renderBg(PoseStack poseStack, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, SMITHING_LOCATION);
        this.blit(poseStack, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);

        if (this.menu.hasInvalidInput()) {
            this.blit(poseStack, this.leftPos + 65, this.topPos + 46, this.imageWidth, 0, 28, 21);
        }

        if (this.armorStandPreview != null) {
            updateArmorStandPreview(this.menu.getResultPreview());
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    poseStack,
                    this.leftPos + 141, this.topPos + 75, 25,
                    -20.0F, 0.0F, this.armorStandPreview
            );
        }
    }

    private void updateArmorStandPreview(ItemStack stack) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.armorStandPreview.setItemSlot(slot, ItemStack.EMPTY);
        }
        if (!stack.isEmpty()) {
            if (stack.getItem() instanceof ArmorItem armorItem) {
                this.armorStandPreview.setItemSlot(armorItem.getEquipmentSlot(), stack.copy());
            } else {
                this.armorStandPreview.setItemSlot(EquipmentSlot.MAINHAND, stack.copy());
            }
        }
    }
}
