package fr.frostbreker.onetwenty.client.sign;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockHangingSign120;
import fr.frostbreker.onetwenty.sign.SignNetwork;
import fr.frostbreker.onetwenty.sign.SignSides;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

import java.io.IOException;

/** Types the text of one side of a sign, and draws the sign as large as the game does since 1.20. */
@SideOnly(Side.CLIENT)
public class GuiEditSign120 extends GuiScreen {
    private static final ResourceLocation OAK = new ResourceLocation("textures/entity/sign.png");
    private final TileEntitySign sign;
    private final SignSides sides;
    private final boolean front;
    private final boolean hanging;
    private final String[] lines = new String[4];
    private final ModelSign model = new ModelSign();
    private int frame;
    private int line;
    private int cursor;

    public GuiEditSign120(TileEntitySign sign, SignSides sides, boolean front) {
        this.sign = sign;
        this.sides = sides;
        this.front = front;
        this.hanging = sign.getBlockType() instanceof BlockHangingSign120;
        ITextComponent[] text = sides.getText(front);
        for (int i = 0; i < this.lines.length; i++) {
            this.lines[i] = text[i] == null ? "" : text[i].getUnformattedText();
        }
        this.cursor = this.lines[0].length();
    }

    @Override
    public void initGui() {
        this.buttonList.clear();
        Keyboard.enableRepeatEvents(true);
        this.addButton(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 144, I18n.format("gui.done")));
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (this.mc.getConnection() != null) {
            SignNetwork.sendText(this.sign.getPos(), this.front, this.lines);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void updateScreen() {
        this.frame++;
        if (this.sign.isInvalid() || this.mc.player.getDistanceSq(this.sign.getPos()) > 64.0D) {
            this.mc.displayGuiScreen(null);
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        this.mc.displayGuiScreen(null);
    }

    @Override
    protected void keyTyped(char typed, int key) throws IOException {
        String text = this.lines[this.line];
        if (key == Keyboard.KEY_ESCAPE) {
            this.mc.displayGuiScreen(null);
        } else if (key == Keyboard.KEY_UP) {
            this.select(this.line - 1);
        } else if (key == Keyboard.KEY_DOWN || key == Keyboard.KEY_RETURN || key == Keyboard.KEY_NUMPADENTER) {
            this.select(this.line + 1);
        } else if (key == Keyboard.KEY_LEFT) {
            this.cursor = Math.max(0, this.cursor - 1);
        } else if (key == Keyboard.KEY_RIGHT) {
            this.cursor = Math.min(text.length(), this.cursor + 1);
        } else if (key == Keyboard.KEY_HOME) {
            this.cursor = 0;
        } else if (key == Keyboard.KEY_END) {
            this.cursor = text.length();
        } else if (key == Keyboard.KEY_BACK) {
            if (this.cursor > 0) {
                this.setLine(text.substring(0, this.cursor - 1) + text.substring(this.cursor), this.cursor - 1);
            }
        } else if (key == Keyboard.KEY_DELETE) {
            if (this.cursor < text.length()) {
                this.setLine(text.substring(0, this.cursor) + text.substring(this.cursor + 1), this.cursor);
            }
        } else if (isKeyComboCtrlC(key)) {
            setClipboardString(text);
        } else if (isKeyComboCtrlX(key)) {
            setClipboardString(text);
            this.setLine("", 0);
        } else {
            this.insert(isKeyComboCtrlV(key) ? getClipboardString() : String.valueOf(typed));
        }
    }

    private void select(int line) {
        this.line = line & 3;
        this.cursor = this.lines[this.line].length();
    }

    private void insert(String added) {
        String allowed = ChatAllowedCharacters.filterAllowedCharacters(added);
        String text = this.lines[this.line];
        String result = text.substring(0, this.cursor) + allowed + text.substring(this.cursor);
        if (!allowed.isEmpty() && this.fontRenderer.getStringWidth(result) <= (this.hanging ? 60 : 90)) {
            this.setLine(result, this.cursor + allowed.length());
        }
    }

    private void setLine(String text, int cursor) {
        this.lines[this.line] = text;
        this.cursor = cursor;
        this.sides.getText(this.front)[this.line] = new TextComponentString(text);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRenderer, I18n.format(this.hanging ? "hanging_sign.edit" : "sign.edit"), this.width / 2, 40, 0xFFFFFF);
        Block block = this.sign.getBlockType();
        boolean standing = block instanceof BlockStandingSign;
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.width / 2.0F, this.hanging || !standing ? 125.0F : 90.0F, 50.0F);
        GlStateManager.pushMatrix();
        if (this.hanging) {
            GlStateManager.translate(0.0F, -13.0F, 0.0F);
            GlStateManager.scale(4.5F, 4.5F, 1.0F);
            this.mc.getTextureManager().bindTexture(OneTwentyMod.id("textures/gui/hanging_signs/" + ((BlockHangingSign120) block).getWood() + ".png"));
            GlStateManager.enableBlend();
            drawModalRectWithCustomSizedTexture(-8, -8, 0.0F, 0.0F, 16, 16, 16.0F, 16.0F);
        } else {
            GlStateManager.translate(0.0F, 31.0F, 0.0F);
            GlStateManager.scale(62.500004F, 62.500004F, -62.500004F);
            ResourceLocation texture = SignRenderer120.texture(block);
            this.mc.getTextureManager().bindTexture(texture == null ? OAK : texture);
            GlStateManager.enableDepth();
            GlStateManager.disableCull();
            this.model.signStick.showModel = standing;
            this.model.renderSign();
            GlStateManager.enableCull();
        }
        GlStateManager.popMatrix();
        this.drawText();
        GlStateManager.popMatrix();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawText() {
        float scale = this.hanging ? 1.0F : 0.9765628F;
        GlStateManager.translate(0.0F, 0.0F, 4.0F);
        GlStateManager.scale(scale, scale, scale);
        int color = SignRenderer120.textColor(this.sides.getColor(this.front));
        int lineHeight = this.hanging ? 9 : 10;
        for (int i = 0; i < this.lines.length; i++) {
            String text = this.lines[i];
            int left = -this.fontRenderer.getStringWidth(text) / 2;
            int top = i * lineHeight - 2 * lineHeight;
            this.fontRenderer.drawString(text, left, top, color);
            if (i == this.line && this.frame / 6 % 2 == 0) {
                int x = left + this.fontRenderer.getStringWidth(text.substring(0, this.cursor));
                if (this.cursor >= text.length()) {
                    this.fontRenderer.drawString("_", x, top, color);
                } else {
                    drawRect(x, top - 1, x + 1, top + lineHeight, 0xFF000000 | color);
                }
            }
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
