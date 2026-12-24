package fr.frostbreker.onetwenty.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class ModSmithingScreen extends AbstractContainerScreen<ModSmithingMenu> {
    private static final ResourceLocation SMITHING_LOCATION =
            new ResourceLocation(OneTwentyMod.MOD_ID, "textures/gui/container/new_smithing.png");

    private static final String[] TEMPLATES = {"slot_smithing_template_armor_trim", "slot_smithing_template_netherite_upgrade"};
    private static final String[] ARMOR = {"armor_slot_helmet", "armor_slot_chestplate", "armor_slot_leggings", "armor_slot_boots"};
    private static final String[] MATERIALS = {"slot_ingot", "slot_redstone_dust", "slot_lapis_lazuli", "slot_quartz", "slot_diamond", "slot_emerald", "slot_amethyst_shard"};
    private static final String[] EQUIPMENT = {"armor_slot_helmet", "slot_sword", "armor_slot_chestplate", "slot_pickaxe", "armor_slot_leggings", "slot_axe", "armor_slot_boots", "slot_hoe", "slot_shovel"};
    private static final String[] INGOT = {"slot_ingot"};
    private static final String[] NOTHING = {};
    private static final int ICON_TICKS = 30;

    private int ticks;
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
        String hint = this.getHint(mouseX, mouseY);
        if (hint != null) {
            this.renderTooltip(poseStack, this.font.split(new net.minecraft.network.chat.TranslatableComponent(hint), 115), mouseX, mouseY);
        }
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

        ItemStack template = this.menu.getSlot(ModSmithingMenu.TEMPLATE_SLOT).getItem();
        this.drawIcons(poseStack, ModSmithingMenu.TEMPLATE_SLOT, TEMPLATES, partialTick);
        this.drawIcons(poseStack, ModSmithingMenu.BASE_SLOT, template.isEmpty() ? NOTHING : isNetherite(template) ? EQUIPMENT : ARMOR, partialTick);
        this.drawIcons(poseStack, ModSmithingMenu.ADDITIONAL_SLOT, template.isEmpty() ? NOTHING : isNetherite(template) ? INGOT : MATERIALS, partialTick);

        if (this.armorStandPreview != null) {
            updateArmorStandPreview(this.menu.getResultPreview());
            InventoryScreen.renderEntityInInventory(
                    this.leftPos + 141, this.topPos + 75, 25,
                    -20.0F, 0.0F, this.armorStandPreview
            );
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        this.ticks++;
    }

    /** What the empty slot, or the crossed arrow, under the mouse asks for. */
    @Nullable
    private String getHint(int mouseX, int mouseY) {
        ItemStack template = this.menu.getSlot(ModSmithingMenu.TEMPLATE_SLOT).getItem();
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem() && this.menu.getCarried().isEmpty()) {
            int slot = this.hoveredSlot.index;
            if (slot == ModSmithingMenu.TEMPLATE_SLOT) {
                return "container.onetwenty.upgrade.missing_template_tooltip";
            }
            if (!template.isEmpty() && (slot == ModSmithingMenu.BASE_SLOT || slot == ModSmithingMenu.ADDITIONAL_SLOT)) {
                return "item.onetwenty.smithing_template." + (isNetherite(template) ? "netherite_upgrade" : "armor_trim")
                        + (slot == ModSmithingMenu.BASE_SLOT ? ".base_slot_description" : ".additions_slot_description");
            }
        }
        return this.menu.hasInvalidInput() && this.isHovering(65, 46, 28, 21, mouseX, mouseY) ? "container.onetwenty.upgrade.error_tooltip" : null;
    }

    private static boolean isNetherite(ItemStack template) {
        return template.getItem() == ModItems.NETHERITE_UPGRADE_SMITHING_TEMPLATE.get();
    }

    /** One icon after the other, each fades into the next. */
    private void drawIcons(PoseStack poseStack, int index, String[] icons, float partialTick) {
        Slot slot = this.menu.getSlot(index);
        if (icons.length == 0 || slot.hasItem()) {
            return;
        }
        int current = this.ticks / ICON_TICKS;
        float alpha = icons.length == 1 || this.ticks < ICON_TICKS ? 1.0F : Math.min(this.ticks % ICON_TICKS + partialTick, 4.0F) / 4.0F;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if (alpha < 1.0F) {
            this.drawIcon(poseStack, slot, icons[(current - 1) % icons.length], 1.0F - alpha);
        }
        this.drawIcon(poseStack, slot, icons[current % icons.length], alpha);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private void drawIcon(PoseStack poseStack, Slot slot, String icon, float alpha) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        RenderSystem.setShaderTexture(0, new ResourceLocation(OneTwentyMod.MOD_ID, "textures/item/empty_" + icon + ".png"));
        blit(poseStack, this.leftPos + slot.x, this.topPos + slot.y, 0.0F, 0.0F, 16, 16, 16, 16);
    }

    private void updateArmorStandPreview(ItemStack stack) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.armorStandPreview.setItemSlot(slot, ItemStack.EMPTY);
        }
        if (!stack.isEmpty()) {
            if (stack.getItem() instanceof ArmorItem armorItem) {
                this.armorStandPreview.setItemSlot(armorItem.getSlot(), stack.copy());
            } else {
                this.armorStandPreview.setItemSlot(EquipmentSlot.OFFHAND, stack.copy());
            }
        }
    }
}
