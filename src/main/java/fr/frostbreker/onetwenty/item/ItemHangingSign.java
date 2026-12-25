package fr.frostbreker.onetwenty.item;

import fr.frostbreker.onetwenty.block.BlockHangingSign120;
import fr.frostbreker.onetwenty.block.tile.TileEntityHangingSign;
import fr.frostbreker.onetwenty.sign.HangingSigns;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Hangs a sign below a block or between walls, whichever the player looks at more. */
public class ItemHangingSign extends ItemSign120 {
    public ItemHangingSign(Block ceiling, Block wall) {
        super(ceiling, wall);
    }

    @Nullable
    @Override
    protected IBlockState stateFor(EntityPlayer player, World world, BlockPos pos, EnumFacing side) {
        for (EnumFacing looking : Placement.lookingOrder(player, side)) {
            if (looking == EnumFacing.UP) {
                if (this.block.canPlaceBlockAt(world, pos)) {
                    return this.block.getDefaultState().withProperty(BlockHangingSign120.Ceiling.ROTATION, rotation(player, isAttached(player, world, pos)));
                }
            } else if (looking != EnumFacing.DOWN) {
                IBlockState state = this.wallStateFor(player, world, pos, side);
                if (state != null) {
                    return state;
                }
            }
        }
        return null;
    }

    @Nullable
    private IBlockState wallStateFor(EntityPlayer player, World world, BlockPos pos, EnumFacing side) {
        for (EnumFacing looking : Placement.lookingOrder(player, side)) {
            if (looking.getAxis().isHorizontal() && looking.getAxis() != side.getAxis()
                    && ((BlockHangingSign120.Wall) this.wall).canAttach(world, pos, looking.getOpposite())) {
                return this.wall.getDefaultState().withProperty(BlockHangingSign120.Wall.FACING, looking.getOpposite());
            }
        }
        return null;
    }

    /** Both chains go to one point if the block above is small, if the sign above is turned, or if the player sneaks. */
    private static boolean isAttached(EntityPlayer player, World world, BlockPos pos) {
        if (player.isSneaking()) {
            return true;
        }
        IBlockState above = world.getBlockState(pos.up());
        EnumFacing.Axis axis = player.getHorizontalFacing().getAxis();
        if (HangingSigns.isWall(above.getBlock())) {
            return above.getValue(BlockHangingSign120.Wall.FACING).getAxis() != axis;
        }
        if (HangingSigns.isHanging(above.getBlock())) {
            int rotation = above.getValue(BlockHangingSign120.Ceiling.ROTATION);
            return rotation % 4 != 0 || EnumFacing.byHorizontalIndex(rotation / 4).getAxis() != axis;
        }
        return above.getBlockFaceShape(world, pos.up(), EnumFacing.DOWN) != BlockFaceShape.SOLID;
    }

    private static int rotation(EntityPlayer player, boolean attached) {
        return attached ? MathHelper.floor((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5D) & 15
                : player.getHorizontalFacing().getOpposite().getHorizontalIndex() * 4;
    }

    @Override
    protected void onPlaced(EntityPlayer player, World world, BlockPos pos, TileEntitySign sign) {
        if (world.getBlockState(pos).getBlock() == this.block && sign instanceof TileEntityHangingSign) {
            ((TileEntityHangingSign) sign).setAttached(isAttached(player, world, pos));
        }
    }
}
