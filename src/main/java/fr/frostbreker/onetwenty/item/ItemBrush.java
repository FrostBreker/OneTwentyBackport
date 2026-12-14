package fr.frostbreker.onetwenty.item;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockSuspicious;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

public class ItemBrush extends Item {
    public ItemBrush() {
        this.setRegistryName(OneTwentyMod.id("brush"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".brush");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setMaxStackSize(1);
        this.setMaxDamage(64);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        Block block = world.getBlockState(pos).getBlock();
        if (block instanceof BlockSuspicious) {
            if (!world.isRemote) {
                world.setBlockState(pos, block == ModBlocks.SUSPICIOUS_SAND ? Blocks.SAND.getDefaultState() : Blocks.GRAVEL.getDefaultState(), 3);
                ItemStack loot = rollArchaeologyLoot(world.rand);
                world.spawnEntity(new EntityItem(world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, loot));
                world.playSound(null, pos, SoundEvents.BLOCK_SAND_BREAK, SoundCategory.BLOCKS, 1.0F, 1.3F);
                player.getHeldItem(hand).damageItem(1, player);
            }
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.PASS;
    }

    private ItemStack rollArchaeologyLoot(Random r) {
        float f = r.nextFloat();
        if (f < 0.45F) return new ItemStack(ModItems.POTTERY_SHERDS.get(r.nextInt(ModItems.POTTERY_SHERDS.size())));
        if (f < 0.57F) return new ItemStack(ModBlocks.SNIFFER_EGG);
        if (f < 0.67F) return new ItemStack(ModItems.MUSIC_DISC_RELIC);
        if (f < 0.80F) return new ItemStack(ModItems.TRIM_TEMPLATES.get(r.nextInt(ModItems.TRIM_TEMPLATES.size())));
        if (f < 0.90F) return new ItemStack(Items.EMERALD);
        return new ItemStack(Items.DIAMOND);
    }
}
