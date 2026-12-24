package fr.frostbreker.onetwenty.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwenty.sign.Signs;
import fr.frostbreker.onetwenty.sign.TwoSidedSign;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Writes the four lines of one side of a sign, glowing ones with an outline. */
public final class SignText {
    private static final int FULL_LIGHT = 15728880;
    private static final int BLACK_OUTLINE = 0xF0EBCC;

    private SignText() {
    }

    public static void render(SignBlockEntity sign, boolean front, PoseStack poseStack, MultiBufferSource buffers, int light) {
        TwoSidedSign sides = (TwoSidedSign) sign;
        Font font = Minecraft.getInstance().font;
        boolean glowing = sides.onetwenty$isGlowing(front);
        DyeColor dye = sides.onetwenty$getColor(front);
        int dark = glowing && dye == DyeColor.BLACK ? BLACK_OUTLINE : darken(dye.getTextColor());
        int lineHeight = Signs.lineHeight(sign);
        for (int i = 0; i < Signs.LINES; i++) {
            List<FormattedCharSequence> parts = font.split(sides.onetwenty$getLine(front, i), Signs.maxWidth(sign));
            if (parts.isEmpty()) {
                continue;
            }
            FormattedCharSequence line = parts.get(0);
            float x = -font.width(line) / 2;
            float y = i * lineHeight - 2 * lineHeight;
            if (glowing && isOutlineVisible(sign, dye)) {
                font.drawInBatch8xOutline(line, x, y, dye.getTextColor(), dark, poseStack.last().pose(), buffers, FULL_LIGHT);
            } else {
                font.drawInBatch(line, x, y, glowing ? dye.getTextColor() : dark, false, poseStack.last().pose(), buffers, false, 0, glowing ? FULL_LIGHT : light);
            }
        }
    }

    private static int darken(int color) {
        return (int) ((color >> 16 & 255) * 0.4D) << 16 | (int) ((color >> 8 & 255) * 0.4D) << 8 | (int) ((color & 255) * 0.4D);
    }

    private static boolean isOutlineVisible(SignBlockEntity sign, DyeColor dye) {
        Entity camera = Minecraft.getInstance().getCameraEntity();
        return dye == DyeColor.BLACK || camera != null && camera.distanceToSqr(Vec3.atCenterOf(sign.getBlockPos())) < 256.0D;
    }
}
