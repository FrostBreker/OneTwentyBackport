package fr.frostbreker.onetwenty.event;

import fr.frostbreker.frostbackport.gameevent.WildGameEvents;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockPiglinHead;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModSounds;
import fr.frostbreker.onetwenty.sculk.WildUpdateSculk;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityNote;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;

/** A head on a note block makes it play the sound of its mob. The game itself stays silent when something is above the block. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class NoteBlockHeads {
    private NoteBlockHeads() {
    }

    /** The sound of the head above, null when there is none. The head of a player has no sound. */
    @Nullable
    private static SoundEvent soundAbove(World world, BlockPos pos) {
        if (world.getBlockState(pos.up()).getBlock() instanceof BlockPiglinHead.Floor) {
            return ModSounds.NOTE_BLOCK_IMITATE_PIGLIN;
        }
        TileEntity tile = world.getBlockState(pos.up()).getBlock() == Blocks.SKULL && world.getBlockState(pos.up()).getValue(net.minecraft.block.BlockSkull.FACING) == EnumFacing.UP
                ? world.getTileEntity(pos.up()) : null;
        if (!(tile instanceof TileEntitySkull)) {
            return null;
        }
        switch (((TileEntitySkull) tile).getSkullType()) {
            case 0:
                return ModSounds.NOTE_BLOCK_IMITATE_SKELETON;
            case 1:
                return ModSounds.NOTE_BLOCK_IMITATE_WITHER_SKELETON;
            case 2:
                return ModSounds.NOTE_BLOCK_IMITATE_ZOMBIE;
            case 4:
                return ModSounds.NOTE_BLOCK_IMITATE_CREEPER;
            case 5:
                return ModSounds.NOTE_BLOCK_IMITATE_ENDER_DRAGON;
            default:
                return null;
        }
    }

    private static void play(World world, BlockPos pos, @Nullable EntityPlayer player) {
        SoundEvent sound = world instanceof WorldServer && world.getBlockState(pos).getBlock() == Blocks.NOTEBLOCK ? soundAbove(world, pos) : null;
        if (sound != null) {
            world.playSound(null, pos, sound, SoundCategory.RECORDS, 3.0F, 1.0F);
            WildUpdateSculk.post((WorldServer) world, WildGameEvents.NOTE_BLOCK_PLAY, pos, player, world.getBlockState(pos));
        }
    }

    /** Runs before the blocks around hear of the change, so the note block still remembers its old signal. */
    @SubscribeEvent
    public static void onNotify(BlockEvent.NeighborNotifyEvent event) {
        World world = event.getWorld();
        for (EnumFacing side : event.getNotifiedSides()) {
            BlockPos pos = event.getPos().offset(side);
            if (!world.isRemote && world.isBlockLoaded(pos) && world.getBlockState(pos).getBlock() == Blocks.NOTEBLOCK) {
                TileEntity tile = world.getTileEntity(pos);
                if (tile instanceof TileEntityNote && !((TileEntityNote) tile).previousRedstoneState && world.isBlockPowered(pos)) {
                    play(world, pos, null);
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onHit(PlayerInteractEvent.LeftClickBlock event) {
        if (!event.getEntityPlayer().isCreative()) {
            play(event.getWorld(), event.getPos(), event.getEntityPlayer());
        }
    }

    /** A head goes on top of the block. Anything else changes the note, which a head plays too. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onUse(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().getBlockState(event.getPos()).getBlock() != Blocks.NOTEBLOCK) {
            return;
        }
        EntityPlayer player = event.getEntityPlayer();
        if (event.getFace() == EnumFacing.UP && isHead(event.getItemStack())) {
            event.setUseBlock(Event.Result.DENY);
        } else if (!player.isSneaking() || player.getHeldItemMainhand().isEmpty() && player.getHeldItemOffhand().isEmpty()) {
            play(event.getWorld(), event.getPos(), player);
        }
    }

    private static boolean isHead(ItemStack stack) {
        return stack.getItem() == Items.SKULL || !stack.isEmpty() && stack.getItem() == Item.getItemFromBlock(ModBlocks.PIGLIN_HEAD);
    }
}
