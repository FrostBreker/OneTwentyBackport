package fr.frostbreker.onetwenty.gui;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

/** The empty slots show what they accept, and an armor stand shows the result. */
public class GuiSmithing extends GuiContainer {
    private static final ResourceLocation BACKGROUND = new ResourceLocation(OneTwentyMod.MOD_ID, "textures/gui/container/new_smithing.png");
    private static final String[] TEMPLATES = {"slot_smithing_template_armor_trim", "slot_smithing_template_netherite_upgrade"};
    private static final String[] ARMOR = {"armor_slot_helmet", "armor_slot_chestplate", "armor_slot_leggings", "armor_slot_boots"};
    private static final String[] MATERIALS = {"slot_ingot", "slot_redstone_dust", "slot_lapis_lazuli", "slot_quartz", "slot_diamond", "slot_emerald", "slot_amethyst_shard"};
    private static final String[] EQUIPMENT = {"armor_slot_helmet", "slot_sword", "armor_slot_chestplate", "slot_pickaxe", "armor_slot_leggings", "slot_axe", "armor_slot_boots", "slot_hoe", "slot_shovel"};
    private static final String[] INGOT = {"slot_ingot"};
    private static final String[] NOTHING = {};
    private static final int ICON_TICKS = 30;

    private final ContainerSmithing container;
    private final InventoryPlayer inventory;
    private EntityArmorStand stand;
    private int ticks;

    public GuiSmithing(ContainerSmithing container, InventoryPlayer inventory) {
        super(container);
        this.container = container;
        this.inventory = inventory;
    }

    @Override
    public void initGui() {
        super.initGui();
        this.stand = new EntityArmorStand(this.mc.world);
        NBTTagCompound tag = new NBTTagCompound();
        this.stand.writeEntityToNBT(tag);
        tag.setBoolean("NoBasePlate", true);
        tag.setBoolean("ShowArms", true);
        this.stand.readEntityFromNBT(tag);
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        this.ticks++;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
        String hint = this.getHint(mouseX, mouseY);
        if (hint != null) {
            this.drawHoveringText(this.fontRenderer.listFormattedStringToWidth(I18n.format(hint), 115), mouseX, mouseY);
        }
    }

    private String getHint(int mouseX, int mouseY) {
        ItemStack template = this.container.getSlot(ContainerSmithing.TEMPLATE_SLOT).getStack();
        Slot slot = this.getSlotUnderMouse();
        if (slot != null && !slot.getHasStack() && this.inventory.getItemStack().isEmpty()) {
            if (slot.slotNumber == ContainerSmithing.TEMPLATE_SLOT) {
                return "container.onetwenty.upgrade.missing_template_tooltip";
            }
            if (!template.isEmpty() && (slot.slotNumber == ContainerSmithing.BASE_SLOT || slot.slotNumber == ContainerSmithing.ADDITION_SLOT)) {
                return "item.onetwenty.smithing_template." + (isNetherite(template) ? "netherite_upgrade" : "armor_trim")
                        + (slot.slotNumber == ContainerSmithing.BASE_SLOT ? ".base_slot_description" : ".additions_slot_description");
            }
        }
        return this.container.hasInvalidInput() && this.isPointInRegion(65, 46, 28, 21, mouseX, mouseY) ? "container.onetwenty.upgrade.error_tooltip" : null;
    }

    private static boolean isNetherite(ItemStack template) {
        return template.getItem() == ModItems.NETHERITE_UPGRADE_TEMPLATE;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString(I18n.format("container.onetwenty.upgrade"), 44, 15, 0x404040);
        this.fontRenderer.drawString(this.inventory.getDisplayName().getUnformattedText(), 8, this.ySize - 94, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(BACKGROUND);
        this.drawTexturedModalRect(this.guiLeft, this.guiTop, 0, 0, this.xSize, this.ySize);
        if (this.container.hasInvalidInput()) {
            this.drawTexturedModalRect(this.guiLeft + 65, this.guiTop + 46, this.xSize, 0, 28, 21);
        }
        ItemStack template = this.container.getSlot(ContainerSmithing.TEMPLATE_SLOT).getStack();
        this.drawIcons(ContainerSmithing.TEMPLATE_SLOT, TEMPLATES, partialTicks);
        this.drawIcons(ContainerSmithing.BASE_SLOT, template.isEmpty() ? NOTHING : isNetherite(template) ? EQUIPMENT : ARMOR, partialTicks);
        this.drawIcons(ContainerSmithing.ADDITION_SLOT, template.isEmpty() ? NOTHING : isNetherite(template) ? INGOT : MATERIALS, partialTicks);
        this.drawStand();
    }

    /** One icon after the other, each fades into the next. */
    private void drawIcons(int index, String[] icons, float partialTicks) {
        Slot slot = this.container.getSlot(index);
        if (icons.length == 0 || slot.getHasStack()) {
            return;
        }
        int current = this.ticks / ICON_TICKS;
        float alpha = icons.length == 1 || this.ticks < ICON_TICKS ? 1.0F : Math.min(this.ticks % ICON_TICKS + partialTicks, 4.0F) / 4.0F;
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        if (alpha < 1.0F) {
            this.drawIcon(slot, icons[(current - 1) % icons.length], 1.0F - alpha);
        }
        this.drawIcon(slot, icons[current % icons.length], alpha);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
    }

    private void drawIcon(Slot slot, String icon, float alpha) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, alpha);
        this.mc.getTextureManager().bindTexture(new ResourceLocation(OneTwentyMod.MOD_ID, "textures/item/empty_" + icon + ".png"));
        Gui.drawModalRectWithCustomSizedTexture(this.guiLeft + slot.xPos, this.guiTop + slot.yPos, 0.0F, 0.0F, 16, 16, 16.0F, 16.0F);
    }

    private void drawStand() {
        ItemStack result = this.container.getSlot(ContainerSmithing.RESULT_SLOT).getStack();
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            this.stand.setItemStackToSlot(slot, ItemStack.EMPTY);
        }
        if (!result.isEmpty()) {
            this.stand.setItemStackToSlot(result.getItem() instanceof ItemArmor ? ((ItemArmor) result.getItem()).armorType : EntityEquipmentSlot.OFFHAND, result.copy());
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GuiInventory.drawEntityOnScreen(this.guiLeft + 141, this.guiTop + 75, 25, -40.0F, -20.0F, this.stand);
    }
}
