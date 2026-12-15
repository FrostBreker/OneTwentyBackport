package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.block.BlockHangingSign120;
import fr.frostbreker.onetwenty.block.tile.TileEntityHangingSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiUtilRenderComponents;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

/** Renders only the 4 lines of text on both faces of a 1.12.2 Hanging Sign. */
@SideOnly(Side.CLIENT)
public class TileEntityHangingSignRenderer extends TileEntitySpecialRenderer<TileEntityHangingSign> {
    @Override
    public void render(TileEntityHangingSign te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        if (te.getWorld() == null) return;
        IBlockState state = te.getWorld().getBlockState(te.getPos());
        if (!(state.getBlock() instanceof BlockHangingSign120)) return;

        EnumFacing facing = state.getValue(BlockHangingSign120.FACING);
        float yaw;
        switch (facing) {
            case SOUTH: yaw = 0.0F; break;
            case WEST:  yaw = -90.0F; break;
            case EAST:  yaw = 90.0F; break;
            default:    yaw = 180.0F; break; // NORTH
        }

        FontRenderer font = this.getFontRenderer();
        renderSide(te, font, x, y, z, yaw);
        renderSide(te, font, x, y, z, yaw + 180.0F);
    }

    private static void renderSide(TileEntityHangingSign te, FontRenderer font, double x, double y, double z, float yaw) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x + 0.5F, (float) y + 0.34F, (float) z + 0.5F);
        GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(0.0F, 0.0F, 0.068F);
        GlStateManager.scale(0.0095F, -0.0095F, 0.0095F);
        GlStateManager.glNormal3f(0.0F, 0.0F, -0.010416667F);
        GlStateManager.depthMask(false);

        for (int line = 0; line < te.signText.length; line++) {
            ITextComponent comp = te.signText[line];
            if (comp == null) continue;
            List<ITextComponent> wrapped = GuiUtilRenderComponents.splitText(comp, 90, font, false, true);
            String s = wrapped.isEmpty() ? "" : wrapped.get(0).getFormattedText();
            if (line == te.lineBeingEdited) {
                s = "> " + s + " <";
            }
            font.drawString(s, -font.getStringWidth(s) / 2, line * 10 - te.signText.length * 5, 0);
        }

        GlStateManager.depthMask(true);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }
}
