package fr.frostbreker.onetwenty.item;

import fr.frostbreker.onetwenty.block.BlockPiglinHead;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Places the head on the ground or on a wall. It can be worn. */
public class ItemPiglinHead extends ItemBlock {
    private final Block wall;

    public ItemPiglinHead(Block floor, Block wall) {
        super(floor);
        this.wall = wall;
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, IBlockState state) {
        return super.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ, this.stateFor(player, world, pos, side));
    }

    private IBlockState stateFor(EntityPlayer player, World world, BlockPos pos, EnumFacing side) {
        for (EnumFacing looking : Placement.lookingOrder(player, side)) {
            if (looking == EnumFacing.DOWN) {
                break;
            }
            if (looking != EnumFacing.UP) {
                for (EnumFacing toWall : Placement.lookingOrder(player, side)) {
                    BlockPos behind = pos.offset(toWall);
                    if (toWall.getAxis().isHorizontal() && !world.getBlockState(behind).getBlock().isReplaceable(world, behind)) {
                        return this.wall.getDefaultState().withProperty(BlockPiglinHead.Wall.FACING, toWall.getOpposite());
                    }
                }
            }
        }
        return this.block.getDefaultState().withProperty(BlockPiglinHead.Floor.ROTATION, MathHelper.floor(player.rotationYaw * 16.0F / 360.0F + 0.5D) & 15);
    }

    @Override
    public boolean isValidArmor(ItemStack stack, EntityEquipmentSlot slot, Entity entity) {
        return slot == EntityEquipmentSlot.HEAD;
    }

    @Nullable
    @Override
    public EntityEquipmentSlot getEquipmentSlot(ItemStack stack) {
        return EntityEquipmentSlot.HEAD;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.UNCOMMON;
    }
}
