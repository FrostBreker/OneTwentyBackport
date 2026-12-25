package fr.frostbreker.onetwenty.sign;

import net.minecraft.block.BlockState;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.event.ClickEvent;

import java.util.Arrays;
import java.util.UUID;

/** Questions about the two sides of a sign. */
public final class Signs {
    public static final int LINES = 4;

    private Signs() {
    }

    public static ITextComponent[] emptyLines() {
        ITextComponent[] lines = new ITextComponent[LINES];
        Arrays.fill(lines, StringTextComponent.EMPTY);
        return lines;
    }

    /** @return whether the sign hangs on chains, whichever mod it is from */
    public static boolean isHanging(BlockState state) {
        ResourceLocation id = state.getBlock().getRegistryName();
        return id != null && id.getPath().endsWith("hanging_sign");
    }

    public static boolean isHangingSign(ItemStack stack) {
        return stack.getItem() instanceof BlockItem && isHanging(((BlockItem) stack.getItem()).getBlock().defaultBlockState());
    }

    public static int lineHeight(SignTileEntity sign) {
        return isHanging(sign.getBlockState()) ? 9 : 10;
    }

    public static int maxWidth(SignTileEntity sign) {
        return isHanging(sign.getBlockState()) ? 60 : 90;
    }

    /** @return the direction of the front, in degrees */
    public static float rotation(BlockState state) {
        if (state.hasProperty(StandingSignBlock.ROTATION)) {
            return state.getValue(StandingSignBlock.ROTATION) * 22.5F;
        }
        return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() : 0.0F;
    }

    public static boolean isFacingFront(SignTileEntity sign, PlayerEntity player) {
        BlockState state = sign.getBlockState();
        double x = player.getX() - (sign.getBlockPos().getX() + 0.5D);
        double z = player.getZ() - (sign.getBlockPos().getZ() + 0.5D);
        if (state.getBlock() instanceof WallSignBlock) {
            // The board of a wall sign hangs at the edge of its block.
            x += state.getValue(WallSignBlock.FACING).getStepX() * 0.4375D;
            z += state.getValue(WallSignBlock.FACING).getStepZ() * 0.4375D;
        }
        float angle = (float) (MathHelper.atan2(z, x) * 180.0D / Math.PI) - 90.0F;
        return MathHelper.degreesDifferenceAbs(rotation(state), angle) <= 90.0F;
    }

    public static boolean hasText(SignTileEntity sign, boolean front) {
        for (int i = 0; i < LINES; i++) {
            if (!((TwoSidedSign) sign).onetwenty$getLine(front, i).getString().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Only plain text can be typed again. */
    public static boolean isEditable(SignTileEntity sign, boolean front) {
        for (int i = 0; i < LINES; i++) {
            ITextComponent line = ((TwoSidedSign) sign).onetwenty$getLine(front, i);
            if (!(line instanceof StringTextComponent)) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasCommand(SignTileEntity sign, boolean front) {
        for (int i = 0; i < LINES; i++) {
            ClickEvent click = ((TwoSidedSign) sign).onetwenty$getLine(front, i).getStyle().getClickEvent();
            if (click != null && click.getAction() == ClickEvent.Action.RUN_COMMAND) {
                return true;
            }
        }
        return false;
    }

    public static void runCommands(SignTileEntity sign, boolean front, ServerPlayerEntity player) {
        for (int i = 0; i < LINES; i++) {
            ClickEvent click = ((TwoSidedSign) sign).onetwenty$getLine(front, i).getStyle().getClickEvent();
            if (click != null && click.getAction() == ClickEvent.Action.RUN_COMMAND) {
                player.getServer().getCommands().performCommand(sign.createCommandSourceStack(player), click.getValue());
            }
        }
    }

    public static boolean isTooFar(SignTileEntity sign, PlayerEntity player) {
        return player.distanceToSqr(Vector3d.atCenterOf(sign.getBlockPos())) > 64.0D;
    }

    /** @return whether somebody else types on the sign and is still near it */
    public static boolean isEditedByOther(SignTileEntity sign, PlayerEntity player) {
        UUID editor = ((TwoSidedSign) sign).onetwenty$getEditor();
        if (editor == null || editor.equals(player.getUUID())) {
            return false;
        }
        PlayerEntity other = player.level.getPlayerByUUID(editor);
        return other != null && !isTooFar(sign, other);
    }

    /** Below a hanging sign, or at the end of one on a wall, there is place for another one. */
    public static boolean isPlaceForNextSign(BlockState state, net.minecraft.util.Direction side) {
        if (!isHanging(state)) {
            return false;
        }
        return state.hasProperty(StandingSignBlock.ROTATION) ? side == net.minecraft.util.Direction.DOWN
                : state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && side.getAxis() != state.getValue(BlockStateProperties.HORIZONTAL_FACING).getAxis();
    }
}
