package fr.frostbreker.onetwenty.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.ResourceLocation;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;

public class ModSmithingScreen extends ContainerScreen<ModSmithingMenu> {
    private static final ResourceLocation SMITHING_LOCATION =
            new ResourceLocation(OneTwentyMod.MOD_ID, "textures/gui/container/new_smithing.png");

    private ArmorStandEntity armorStandPreview;

    public ModSmithingScreen(ModSmithingMenu menu, PlayerInventory playerInventory, ITextComponent title) {
        super(menu, playerInventory, title);
        this.titleLabelX = 44;
        this.titleLabelY = 15;
    }

    @Override
    protected void init() {
        super.init();
        if (this.minecraft != null && this.minecraft.level != null) {
            this.armorStandPreview = new ArmorStandEntity(this.minecraft.level, 0.0D, 0.0D, 0.0D);
            CompoundNBT standTag = new CompoundNBT();
            standTag.putBoolean("NoBasePlate", true);
            standTag.putBoolean("ShowArms", true);
            this.armorStandPreview.readAdditionalSaveData(standTag);
            this.armorStandPreview.yBodyRot = 210.0F;
            this.armorStandPreview.xRot = 25.0F;
            this.armorStandPreview.yHeadRot = this.armorStandPreview.yRot;
            this.armorStandPreview.yHeadRotO = this.armorStandPreview.yRot;
        }
    }

    @Override
    public void render(MatrixStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);
        this.renderTooltip(poseStack, mouseX, mouseY);
    }

    @Override
    protected void renderBg(MatrixStack poseStack, float partialTick, int mouseX, int mouseY) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(SMITHING_LOCATION);
        this.blit(poseStack, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);

        if (this.menu.hasInvalidInput()) {
            this.blit(poseStack, this.leftPos + 65, this.topPos + 46, this.imageWidth, 0, 28, 21);
        }

        if (this.armorStandPreview != null) {
            updateArmorStandPreview(this.menu.getResultPreview());
            InventoryScreen.renderEntityInInventory(
                    this.leftPos + 141, this.topPos + 75, 25,
                    -20.0F, 0.0F, this.armorStandPreview
            );
        }
    }

    private void updateArmorStandPreview(ItemStack stack) {
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            this.armorStandPreview.setItemSlot(slot, ItemStack.EMPTY);
        }
        if (!stack.isEmpty()) {
            if (stack.getItem() instanceof ArmorItem) {
                ArmorItem armorItem = (ArmorItem) stack.getItem();
                this.armorStandPreview.setItemSlot(armorItem.getSlot(), stack.copy());
            } else {
                this.armorStandPreview.setItemSlot(EquipmentSlotType.MAINHAND, stack.copy());
            }
        }
    }
}
