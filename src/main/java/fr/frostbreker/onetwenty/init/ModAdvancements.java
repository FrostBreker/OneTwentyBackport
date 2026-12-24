package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntityDecoratedPot;
import net.minecraft.advancements.Advancement;
import net.minecraft.block.BlockRedstoneComparator;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

/** Gives the advancements whose condition the game of this version cannot test. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModAdvancements {
    private ModAdvancements() {
    }

    /** Gives one of the advancements of this mod. */
    public static void grant(EntityPlayer player, String path) {
        grant(player, OneTwentyMod.id(path), null);
    }

    /** Gives one criterion of an advancement, or all of them with {@code null}. */
    public static void grant(EntityPlayer player, ResourceLocation id, String criterion) {
        if (!(player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP server = (EntityPlayerMP) player;
        Advancement advancement = server.getServerWorld().getAdvancementManager().getAdvancement(id);
        if (advancement == null) {
            return;
        }
        if (criterion != null) {
            server.getAdvancements().grantCriterion(advancement, criterion);
            return;
        }
        for (String left : server.getAdvancements().getProgress(advancement).getRemaningCriteria()) {
            server.getAdvancements().grantCriterion(advancement, left);
        }
    }

    /** The player took a trimmed piece of armor from a smithing table. */
    public static void trimmed(EntityPlayer player, String pattern) {
        grant(player, "adventure/trim_with_any_armor_pattern");
        grant(player, OneTwentyMod.id("adventure/trim_with_all_exclusive_armor_patterns"), pattern);
    }

    /** Careful Restoration: a pot made of four sherds, without any brick. */
    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack stack = event.crafting;
        NBTTagCompound tag = stack.getSubCompound("BlockEntityTag");
        if (stack.getItem() == Item.getItemFromBlock(ModBlocks.DECORATED_POT) && tag != null
                && TileEntityDecoratedPot.loadSherds(tag).stream().noneMatch(sherd -> sherd == Items.BRICK)) {
            grant(event.player, "adventure/craft_decorated_pot");
        }
    }

    /** The Power of Books: a comparator reads a chiseled bookshelf, whichever of the two was placed last. */
    @SubscribeEvent
    public static void onPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof EntityPlayerMP)) {
            return;
        }
        World world = event.getWorld();
        BlockPos pos = event.getPos();
        IBlockState placed = event.getPlacedBlock();
        boolean reads = false;
        if (placed.getBlock() instanceof BlockRedstoneComparator) {
            reads = world.getBlockState(pos.offset(placed.getValue(BlockRedstoneComparator.FACING))).getBlock() == ModBlocks.CHISELED_BOOKSHELF;
        } else if (placed.getBlock() == ModBlocks.CHISELED_BOOKSHELF) {
            for (EnumFacing side : EnumFacing.HORIZONTALS) {
                IBlockState beside = world.getBlockState(pos.offset(side));
                reads |= beside.getBlock() instanceof BlockRedstoneComparator && beside.getValue(BlockRedstoneComparator.FACING) == side.getOpposite();
            }
        }
        if (reads) {
            grant((EntityPlayer) event.getEntity(), "adventure/read_power_from_chiseled_bookshelf");
        }
    }
}
