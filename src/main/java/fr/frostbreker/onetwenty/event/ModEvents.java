package fr.frostbreker.onetwenty.event;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.gui.ModGuiHandler;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModSounds;
import fr.frostbreker.onetwenty.trim.ArmorTrim;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemAxe;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModEvents {
    private static final ResourceLocation SMITHING_TABLE = new ResourceLocation("netherite", "smithing_table");

    private ModEvents() {}

    @SubscribeEvent
    public static void onAxeStrip(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getItemStack().getItem() instanceof ItemAxe)) return;
        World world = event.getWorld();
        BlockPos pos = event.getPos();
        IBlockState state = world.getBlockState(pos);
        Block b = state.getBlock();
        Block stripped = null;
        if (b == ModBlocks.CHERRY_LOG) stripped = ModBlocks.STRIPPED_CHERRY_LOG;
        else if (b == ModBlocks.CHERRY_WOOD) stripped = ModBlocks.STRIPPED_CHERRY_WOOD;
        else if (b == ModBlocks.BAMBOO_BLOCK) stripped = ModBlocks.STRIPPED_BAMBOO_BLOCK;

        if (stripped != null) {
            if (!world.isRemote) {
                int meta = b.getMetaFromState(state);
                world.setBlockState(pos, stripped.getStateFromMeta(meta), 11);
                world.playSound(null, pos, ModSounds.AXE_STRIP, SoundCategory.BLOCKS, 1.0F, 1.0F);
                event.getItemStack().damageItem(1, event.getEntityPlayer());
            }
            event.setCancellationResult(net.minecraft.util.EnumActionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ArmorTrim trim = ArmorTrim.of(event.getItemStack());
        if (trim != null) {
            String color = trim.material.getTextColor().toString();
            event.getToolTip().add(TextFormatting.GRAY + I18n.format("item.onetwenty.smithing_template.upgrade.name"));
            event.getToolTip().add(" " + color + I18n.format(trim.getPatternTranslationKey()));
            event.getToolTip().add(" " + color + I18n.format(trim.material.getTranslationKey()));
        }
    }

    /** The table of the Nether mod works like the one of 1.20 as well. */
    @SubscribeEvent
    public static void onUseSmithingTable(PlayerInteractEvent.RightClickBlock event) {
        EntityPlayer player = event.getEntityPlayer();
        if (!SMITHING_TABLE.equals(event.getWorld().getBlockState(event.getPos()).getBlock().getRegistryName()) || player.isSneaking() && !event.getItemStack().isEmpty()) {
            return;
        }
        BlockPos pos = event.getPos();
        if (!event.getWorld().isRemote) {
            player.openGui(OneTwentyMod.instance, ModGuiHandler.SMITHING_GUI_ID, event.getWorld(), pos.getX(), pos.getY(), pos.getZ());
        }
        event.setCancellationResult(EnumActionResult.SUCCESS);
        event.setCanceled(true);
    }
}
