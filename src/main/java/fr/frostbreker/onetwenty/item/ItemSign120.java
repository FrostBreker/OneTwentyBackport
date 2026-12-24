package fr.frostbreker.onetwenty.item;

import fr.frostbreker.onetwenty.sign.SignNetwork;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** Places a sign on the ground or on a wall and opens its text. */
public class ItemSign120 extends ItemBlock {
    protected final Block wall;

    public ItemSign120(Block standing, Block wall) {
        super(standing);
        this.wall = wall;
        this.setMaxStackSize(16);
    }

    /** @return the sign for this place, or null if it does not hold there */
    @Nullable
    protected IBlockState stateFor(EntityPlayer player, World world, BlockPos pos, EnumFacing side) {
        if (side == EnumFacing.UP) {
            int rotation = MathHelper.floor((player.rotationYaw + 180.0F) * 16.0F / 360.0F + 0.5D) & 15;
            return this.block.getDefaultState().withProperty(BlockStandingSign.ROTATION, rotation);
        }
        return side == EnumFacing.DOWN || !world.getBlockState(pos.offset(side.getOpposite())).getMaterial().isSolid() ? null
                : this.wall.getDefaultState().withProperty(BlockWallSign.FACING, side);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
        ItemStack stack = player.getHeldItem(hand);
        BlockPos target = world.getBlockState(pos).getBlock().isReplaceable(world, pos) ? pos : pos.offset(side);
        EnumFacing face = target == pos ? EnumFacing.UP : side;
        if (stack.isEmpty() || !player.canPlayerEdit(target, side, stack) || !world.getBlockState(target).getBlock().isReplaceable(world, target)) {
            return EnumActionResult.FAIL;
        }
        IBlockState state = this.stateFor(player, world, target, face);
        if (state == null || !world.mayPlace(state.getBlock(), target, false, side, player)) {
            return EnumActionResult.FAIL;
        }
        if (!world.setBlockState(target, state, 11)) {
            return EnumActionResult.FAIL;
        }
        world.playSound(player, target, state.getBlock().getSoundType(state, world, target, player).getPlaceSound(), SoundCategory.BLOCKS, 1.0F, 0.8F);
        TileEntity tile = world.getTileEntity(target);
        if (tile instanceof TileEntitySign) {
            this.onPlaced(player, world, target, (TileEntitySign) tile);
            if (!world.isRemote && !setTileEntityNBT(world, player, target, stack)) {
                SignNetwork.openEditor((EntityPlayerMP) player, (TileEntitySign) tile, true);
            }
        }
        if (player instanceof EntityPlayerMP) {
            CriteriaTriggers.PLACED_BLOCK.trigger((EntityPlayerMP) player, target, stack);
        }
        stack.shrink(1);
        return EnumActionResult.SUCCESS;
    }

    protected void onPlaced(EntityPlayer player, World world, BlockPos pos, TileEntitySign sign) {
    }

    /** The item decides itself where the sign holds. */
    @SideOnly(Side.CLIENT)
    @Override
    public boolean canPlaceBlockOnSide(World world, BlockPos pos, EnumFacing side, EntityPlayer player, ItemStack stack) {
        return true;
    }
}
