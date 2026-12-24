package fr.frostbreker.onetwenty.screen;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.client.gui.screen.inventory.ContainerScreen;
import net.minecraft.client.gui.screen.inventory.InventoryScreen;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

import javax.annotation.Nullable;

public class ModSmithingScreen extends ContainerScreen<ModSmithingMenu> {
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
        String hint = this.getHint(mouseX, mouseY);
        if (hint != null) {
            this.renderTooltip(poseStack, this.font.split(new net.minecraft.util.text.TranslationTextComponent(hint), 115), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(MatrixStack poseStack, float partialTick, int mouseX, int mouseY) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(SMITHING_LOCATION);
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
    public void tick() {
        super.tick();
        this.ticks++;
    }

    /** What the empty slot, or the crossed arrow, under the mouse asks for. */
    @Nullable
    private String getHint(int mouseX, int mouseY) {
        ItemStack template = this.menu.getSlot(ModSmithingMenu.TEMPLATE_SLOT).getItem();
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem() && this.inventory.getCarried().isEmpty()) {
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
    private void drawIcons(MatrixStack poseStack, int index, String[] icons, float partialTick) {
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
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }

    private void drawIcon(MatrixStack poseStack, Slot slot, String icon, float alpha) {
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, alpha);
        this.minecraft.getTextureManager().bind(new ResourceLocation(OneTwentyMod.MOD_ID, "textures/item/empty_" + icon + ".png"));
        blit(poseStack, this.leftPos + slot.x, this.topPos + slot.y, 0.0F, 0.0F, 16, 16, 16, 16);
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
                this.armorStandPreview.setItemSlot(EquipmentSlotType.OFFHAND, stack.copy());
            }
        }
    }
}
