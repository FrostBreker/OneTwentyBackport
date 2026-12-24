package fr.frostbreker.onetwenty.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwenty.sign.Signs;
import fr.frostbreker.onetwenty.sign.TwoSidedSign;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.entity.Entity;
import net.minecraft.item.DyeColor;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.util.IReorderingProcessor;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.Color;

import java.util.List;

/** Writes the four lines of one side of a sign, glowing ones with an outline. */
public final class SignText {
    private static final int FULL_LIGHT = 15728880;
    private static final int BLACK_OUTLINE = 0xF0EBCC;

    private SignText() {
    }

    public static void render(SignTileEntity sign, boolean front, MatrixStack poseStack, IRenderTypeBuffer buffers, int light) {
        TwoSidedSign sides = (TwoSidedSign) sign;
        FontRenderer font = Minecraft.getInstance().font;
        boolean glowing = sides.onetwenty$isGlowing(front);
        DyeColor dye = sides.onetwenty$getColor(front);
        int dark = glowing && dye == DyeColor.BLACK ? BLACK_OUTLINE : darken(dye.getTextColor());
        int lineHeight = Signs.lineHeight(sign);
        for (int i = 0; i < Signs.LINES; i++) {
            List<IReorderingProcessor> parts = font.split(sides.onetwenty$getLine(front, i), Signs.maxWidth(sign));
            if (parts.isEmpty()) {
                continue;
            }
            IReorderingProcessor line = parts.get(0);
            float x = -font.width(line) / 2;
            float y = i * lineHeight - 2 * lineHeight;
            if (glowing && isOutlineVisible(sign, dye)) {
                IReorderingProcessor outline = consumer -> line.accept((index, style, codePoint) -> consumer.accept(index, style.withColor(Color.fromRgb(dark)), codePoint));
                for (int side = 0; side < 9; side++) {
                    if (side != 4) {
                        font.drawInBatch(outline, x + side % 3 - 1, y + side / 3 - 1, dark, false, poseStack.last().pose(), buffers, false, 0, FULL_LIGHT);
                    }
                }
                // The text stands a little in front of its outline.
                poseStack.pushPose();
                poseStack.translate(0.0D, 0.0D, 0.4D);
                font.drawInBatch(line, x, y, dye.getTextColor(), false, poseStack.last().pose(), buffers, false, 0, FULL_LIGHT);
                poseStack.popPose();
            } else {
                font.drawInBatch(line, x, y, glowing ? dye.getTextColor() : dark, false, poseStack.last().pose(), buffers, false, 0, glowing ? FULL_LIGHT : light);
            }
        }
    }

    private static int darken(int color) {
        return (int) ((color >> 16 & 255) * 0.4D) << 16 | (int) ((color >> 8 & 255) * 0.4D) << 8 | (int) ((color & 255) * 0.4D);
    }

    private static boolean isOutlineVisible(SignTileEntity sign, DyeColor dye) {
        Entity camera = Minecraft.getInstance().getCameraEntity();
        return dye == DyeColor.BLACK || camera != null && camera.distanceToSqr(Vector3d.atCenterOf(sign.getBlockPos())) < 256.0D;
    }
}
