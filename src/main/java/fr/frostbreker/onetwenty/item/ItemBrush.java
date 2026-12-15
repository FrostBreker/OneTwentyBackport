package fr.frostbreker.onetwenty.item;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntitySuspicious;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

/**
 * 1.20 brush: hold use on a block; every 10 ticks it brushes. A suspicious block needs 10 strokes and the brush
 * only loses durability when one is finished.
 */
public class ItemBrush extends Item {
    private static final int USE_DURATION = 200;

    public ItemBrush() {
        this.setRegistryName(OneTwentyMod.id("brush"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".brush");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setMaxStackSize(1);
        this.setMaxDamage(64);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        player.setActiveHand(hand);
        return EnumActionResult.SUCCESS;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public void onUsingTick(ItemStack stack, EntityLivingBase entity, int count) {
        if (count < 0 || !(entity instanceof EntityPlayer)) {
            entity.stopActiveHand();
            return;
        }
        EntityPlayer player = (EntityPlayer) entity;
        World world = player.world;
        RayTraceResult hit = this.rayTrace(world, player, false);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            player.stopActiveHand();
            return;
        }
        int used = USE_DURATION - count + 1;
        if (used % 10 != 5) return;
        BlockPos pos = hit.getBlockPos();
        IBlockState state = world.getBlockState(pos);
        if (world.isRemote) {
            for (int i = 0; i < 3; i++) {
                world.spawnParticle(EnumParticleTypes.BLOCK_DUST, hit.hitVec.x, hit.hitVec.y, hit.hitVec.z,
                        (world.rand.nextDouble() - 0.5D) * 0.1D, 0.05D, (world.rand.nextDouble() - 0.5D) * 0.1D,
                        net.minecraft.block.Block.getStateId(state));
            }
            return;
        }
        world.playSound(null, pos, state.getBlock().getSoundType(state, world, pos, player).getHitSound(), SoundCategory.BLOCKS, 0.6F, 1.0F);
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntitySuspicious) {
            boolean done = ((TileEntitySuspicious) te).brush(world.getTotalWorldTime(), player, hit.sideHit);
            if (done) {
                world.playSound(null, pos, SoundEvents.BLOCK_SAND_BREAK, SoundCategory.BLOCKS, 1.0F, 1.0F);
                stack.damageItem(1, player);
            }
        }
    }
}
