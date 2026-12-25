package fr.frostbreker.onetwenty.sign;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.LiteralContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.UUID;

/** Questions about the two sides of a sign. */
public final class Signs {
    public static final int LINES = 4;

    private Signs() {
    }

    public static Component[] emptyLines() {
        Component[] lines = new Component[LINES];
        Arrays.fill(lines, CommonComponents.EMPTY);
        return lines;
    }

    /** @return whether the sign hangs on chains, whichever mod it is from */
    public static boolean isHanging(BlockState state) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        return id != null && id.getPath().endsWith("hanging_sign");
    }

    public static boolean isHangingSign(ItemStack stack) {
        return stack.getItem() instanceof BlockItem && isHanging(((BlockItem) stack.getItem()).getBlock().defaultBlockState());
    }

    public static int lineHeight(SignBlockEntity sign) {
        return isHanging(sign.getBlockState()) ? 9 : 10;
    }

    public static int maxWidth(SignBlockEntity sign) {
        return isHanging(sign.getBlockState()) ? 60 : 90;
    }

    /** @return the direction of the front, in degrees */
    public static float rotation(BlockState state) {
        if (state.hasProperty(StandingSignBlock.ROTATION)) {
            return state.getValue(StandingSignBlock.ROTATION) * 22.5F;
        }
        return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() : 0.0F;
    }

    public static boolean isFacingFront(SignBlockEntity sign, Player player) {
        BlockState state = sign.getBlockState();
        double x = player.getX() - (sign.getBlockPos().getX() + 0.5D);
        double z = player.getZ() - (sign.getBlockPos().getZ() + 0.5D);
        if (state.getBlock() instanceof WallSignBlock) {
            // The board of a wall sign hangs at the edge of its block.
            x += state.getValue(WallSignBlock.FACING).getStepX() * 0.4375D;
            z += state.getValue(WallSignBlock.FACING).getStepZ() * 0.4375D;
        }
        float angle = (float) (Mth.atan2(z, x) * 180.0D / Math.PI) - 90.0F;
        return Mth.degreesDifferenceAbs(rotation(state), angle) <= 90.0F;
    }

    public static boolean hasText(SignBlockEntity sign, boolean front) {
        for (int i = 0; i < LINES; i++) {
            if (!((TwoSidedSign) sign).onetwenty$getLine(front, i).getString().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /** Only plain text can be typed again. */
    public static boolean isEditable(SignBlockEntity sign, boolean front) {
        for (int i = 0; i < LINES; i++) {
            Component line = ((TwoSidedSign) sign).onetwenty$getLine(front, i);
            if (!(line.getContents() instanceof LiteralContents || line.getContents() == ComponentContents.EMPTY)) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasCommand(SignBlockEntity sign, boolean front) {
        for (int i = 0; i < LINES; i++) {
            ClickEvent click = ((TwoSidedSign) sign).onetwenty$getLine(front, i).getStyle().getClickEvent();
            if (click != null && click.getAction() == ClickEvent.Action.RUN_COMMAND) {
                return true;
            }
        }
        return false;
    }

    public static void runCommands(SignBlockEntity sign, boolean front, ServerPlayer player) {
        for (int i = 0; i < LINES; i++) {
            ClickEvent click = ((TwoSidedSign) sign).onetwenty$getLine(front, i).getStyle().getClickEvent();
            if (click != null && click.getAction() == ClickEvent.Action.RUN_COMMAND) {
                player.getServer().getCommands().performPrefixedCommand(sign.createCommandSourceStack(player), click.getValue());
            }
        }
    }

    public static boolean isTooFar(SignBlockEntity sign, Player player) {
        return player.distanceToSqr(Vec3.atCenterOf(sign.getBlockPos())) > 64.0D;
    }

    /** @return whether somebody else types on the sign and is still near it */
    public static boolean isEditedByOther(SignBlockEntity sign, Player player) {
        UUID editor = ((TwoSidedSign) sign).onetwenty$getEditor();
        if (editor == null || editor.equals(player.getUUID())) {
            return false;
        }
        Player other = player.level.getPlayerByUUID(editor);
        return other != null && !isTooFar(sign, other);
    }

    /** Below a hanging sign, or at the end of one on a wall, there is place for another one. */
    public static boolean isPlaceForNextSign(BlockState state, net.minecraft.core.Direction side) {
        if (!isHanging(state)) {
            return false;
        }
        return state.hasProperty(StandingSignBlock.ROTATION) ? side == net.minecraft.core.Direction.DOWN
                : state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) && side.getAxis() != state.getValue(BlockStateProperties.HORIZONTAL_FACING).getAxis();
    }
}
