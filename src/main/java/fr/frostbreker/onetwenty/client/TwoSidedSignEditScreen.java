package fr.frostbreker.onetwenty.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.network.ModNetwork;
import fr.frostbreker.onetwenty.sign.Signs;
import fr.frostbreker.onetwenty.sign.TwoSidedSign;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.client.gui.DialogTexts;
import net.minecraft.client.gui.fonts.TextInputUtil;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.tileentity.SignTileEntityRenderer;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

/** Types the text of one side of a sign, and draws the sign as large as the game does since 1.20. */
public class TwoSidedSignEditScreen extends Screen {
    private static final int KEY_UP = 265;
    private static final int KEY_DOWN = 264;
    private static final int KEY_ENTER = 257;
    private static final int KEY_PAD_ENTER = 335;
    private static final int FULL_LIGHT = 15728880;

    private final SignTileEntity sign;
    private final TwoSidedSign sides;
    private final boolean front;
    private final boolean hanging;
    private final String[] lines = new String[Signs.LINES];
    private SignTileEntityRenderer.SignModel model;
    private TextInputUtil field;
    private int frame;
    private int line;

    public TwoSidedSignEditScreen(SignTileEntity sign, boolean front) {
        super(new TranslationTextComponent(Signs.isHanging(sign.getBlockState()) ? "hanging_sign.edit" : "sign.edit"));
        this.sign = sign;
        this.sides = (TwoSidedSign) sign;
        this.front = front;
        this.hanging = Signs.isHanging(sign.getBlockState());
        for (int i = 0; i < this.lines.length; i++) {
            this.lines[i] = this.sides.onetwenty$getLine(front, i).getString();
        }
    }

    @Override
    protected void init() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(true);
        this.addButton(new Button(this.width / 2 - 100, this.height / 4 + 144, 200, 20, DialogTexts.GUI_DONE, button -> this.onClose()));
        this.model = new SignTileEntityRenderer.SignModel();
        this.field = new TextInputUtil(() -> this.lines[this.line], this::setLine, TextInputUtil.createClipboardGetter(this.minecraft),
                TextInputUtil.createClipboardSetter(this.minecraft), text -> this.font.width(text) <= Signs.maxWidth(this.sign));
    }

    private void setLine(String text) {
        this.lines[this.line] = text;
        this.sides.onetwenty$setLine(this.front, this.line, new StringTextComponent(text));
    }

    @Override
    public void tick() {
        this.frame++;
        if (this.sign.isRemoved() || this.minecraft.player == null || Signs.isTooFar(this.sign, this.minecraft.player)) {
            this.onClose();
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(null);
    }

    @Override
    public void removed() {
        this.minecraft.keyboardHandler.setSendRepeatsToGui(false);
        if (this.minecraft.getConnection() != null) {
            ModNetwork.sendSignText(this.sign.getBlockPos(), this.front, this.lines);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == KEY_UP || key == KEY_DOWN || key == KEY_ENTER || key == KEY_PAD_ENTER) {
            this.line = this.line + (key == KEY_UP ? -1 : 1) & 3;
            this.field.setCursorToEnd();
            return true;
        }
        return this.field.keyPressed(key) || super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char typed, int modifiers) {
        this.field.charTyped(typed);
        return true;
    }

    @Override
    public void render(MatrixStack poseStack, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(poseStack);
        drawCenteredString(poseStack, this.font, this.title, this.width / 2, 40, 0xFFFFFF);
        BlockState state = this.sign.getBlockState();
        boolean standing = state.getBlock() instanceof StandingSignBlock;
        poseStack.pushPose();
        poseStack.translate(this.width / 2.0D, this.hanging || !standing ? 125.0D : 90.0D, 50.0D);
        poseStack.pushPose();
        if (this.hanging) {
            this.renderHangingSign(poseStack, state);
        } else {
            poseStack.translate(0.0D, 31.0D, 0.0D);
            poseStack.scale(62.500004F, 62.500004F, -62.500004F);
            IRenderTypeBuffer.Impl buffers = this.minecraft.renderBuffers().bufferSource();
            this.model.stick.visible = standing;
            IVertexBuilder consumer = SignTileEntityRenderer.getMaterial(state.getBlock()).buffer(buffers, this.model::renderType);
            this.model.sign.render(poseStack, consumer, FULL_LIGHT, OverlayTexture.NO_OVERLAY);
            this.model.stick.render(poseStack, consumer, FULL_LIGHT, OverlayTexture.NO_OVERLAY);
            buffers.endBatch();
        }
        poseStack.popPose();
        this.renderText(poseStack);
        poseStack.popPose();
        super.render(poseStack, mouseX, mouseY, partialTick);
    }

    private void renderHangingSign(MatrixStack poseStack, BlockState state) {
        String wood = ((AbstractSignBlock) state.getBlock()).type().name();
        String namespace = wood.contains(":") ? wood.substring(0, wood.indexOf(':')) : OneTwentyMod.MOD_ID;
        poseStack.translate(0.0D, -13.0D, 0.0D);
        poseStack.scale(4.5F, 4.5F, 1.0F);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        this.minecraft.getTextureManager().bind(new ResourceLocation(namespace, "textures/gui/hanging_signs/" + wood.substring(wood.indexOf(':') + 1) + ".png"));
        blit(poseStack, -8, -8, 0.0F, 0.0F, 16, 16, 16, 16);
    }

    private void renderText(MatrixStack poseStack) {
        float scale = this.hanging ? 1.0F : 0.9765628F;
        poseStack.translate(0.0D, 0.0D, 4.0D);
        poseStack.scale(scale, scale, scale);
        int color = this.sides.onetwenty$getColor(this.front).getTextColor();
        int height = Signs.lineHeight(this.sign);
        for (int i = 0; i < this.lines.length; i++) {
            String text = this.lines[i];
            int left = -this.font.width(text) / 2;
            int top = (i - 2) * height;
            this.font.draw(poseStack, this.font.isBidirectional() ? this.font.bidirectionalShaping(text) : text, left, top, color);
            if (i == this.line) {
                this.renderCursor(poseStack, text, left, top, height, color);
            }
        }
    }

    private void renderCursor(MatrixStack poseStack, String text, int left, int top, int height, int color) {
        int cursor = Math.min(this.field.getCursorPos(), text.length());
        int selection = Math.min(this.field.getSelectionPos(), text.length());
        int x = left + this.font.width(text.substring(0, cursor));
        if (this.frame / 6 % 2 == 0) {
            if (cursor >= text.length()) {
                this.font.draw(poseStack, "_", x, top, color);
            } else {
                fill(poseStack, x, top - 1, x + 1, top + height, 0xFF000000 | color);
            }
        }
        if (selection != cursor) {
            int end = left + this.font.width(text.substring(0, selection));
            fill(poseStack, Math.min(x, end), top, Math.max(x, end), top + height, 0x800000FF);
        }
    }
}
