package fr.frostbreker.onetwenty.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class GuiSmithing extends GuiContainer {
    private static final ResourceLocation ANVIL_BG = new ResourceLocation("minecraft", "textures/gui/container/anvil.png");

    public GuiSmithing(ContainerSmithing container) {
        super(container);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        this.renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRenderer.drawString("Smithing Table", 60, 6, 4210752);
        this.fontRenderer.drawString("Template", 18, 35, 0x606060);
        this.fontRenderer.drawString("Armor", 46, 67, 0x606060);
        this.fontRenderer.drawString("Material", 68, 35, 0x606060);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.mc.getTextureManager().bindTexture(ANVIL_BG);
        this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);
        // Cover anvil text bar & draw 3 clean slot frames
        drawRect(x + 56, y + 18, x + 170, y + 34, 0xFFC6C6C6);
        drawRect(x + 25, y + 46, x + 43, y + 64, 0xFF8B8B8B);
        drawRect(x + 49, y + 46, x + 67, y + 64, 0xFF8B8B8B);
        drawRect(x + 73, y + 46, x + 91, y + 64, 0xFF8B8B8B);
    }
}
