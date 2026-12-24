package fr.frostbreker.onetwenty.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.Vec3d;

import java.util.Arrays;

/** How the game since 1.13 chooses between the forms of a block that stands, hangs or is fixed to a wall. */
final class Placement {
    private Placement() {
    }

    /** The six directions, first the block that was clicked, then from where the player looks to behind their back. */
    static EnumFacing[] lookingOrder(EntityPlayer player, EnumFacing side) {
        Vec3d look = player.getLookVec();
        EnumFacing[] order = EnumFacing.values().clone();
        Arrays.sort(order, (a, b) -> Double.compare(along(look, b), along(look, a)));
        EnumFacing clicked = side.getOpposite();
        System.arraycopy(order, 0, order, 1, Arrays.asList(order).indexOf(clicked));
        order[0] = clicked;
        return order;
    }

    private static double along(Vec3d look, EnumFacing side) {
        return look.x * side.getXOffset() + look.y * side.getYOffset() + look.z * side.getZOffset();
    }
}
