package fr.frostbreker.onetwenty.event;

import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModEvents {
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
                world.playSound(null, pos, SoundEvents.BLOCK_WOOD_HIT, SoundCategory.BLOCKS, 1.0F, 1.2F);
                event.getItemStack().damageItem(1, event.getEntityPlayer());
            }
            event.setCanceled(true);
        }
    }

    /**
     * Anvil Armor Trimming supporting all 16 1.20 patterns + external patterns (e.g. Bolt & Flow from 1.21) via ArmorTrimApi!
     */
    @SubscribeEvent
    public static void onAnvilTrim(AnvilUpdateEvent event) {
        ItemStack left = event.getLeft();
        ItemStack right = event.getRight();
        if (!(left.getItem() instanceof ItemArmor) || right.isEmpty()) return;

        for (ArmorTrimApi.TrimPatternEntry entry : ArmorTrimApi.getPatterns()) {
            if (right.getItem() == entry.templateItem().get()) {
                ItemStack out = left.copy();
                NBTTagCompound tag = out.hasTagCompound() ? out.getTagCompound() : new NBTTagCompound();
                NBTTagCompound trim = new NBTTagCompound();
                trim.setString("pattern", entry.id().toString());
                tag.setTag("Trim", trim);
                out.setTagCompound(tag);
                event.setOutput(out);
                event.setCost(1);
                event.setMaterialCost(1);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.hasTagCompound() && stack.getTagCompound().hasKey("Trim")) {
            NBTTagCompound trim = stack.getTagCompound().getCompoundTag("Trim");
            String pattern = trim.getString("pattern");
            String pretty = pattern.contains(":") ? pattern.substring(pattern.indexOf(':') + 1) : pattern;
            if (!pretty.isEmpty()) {
                pretty = Character.toUpperCase(pretty.charAt(0)) + pretty.substring(1);
            }
            event.getToolTip().add(TextFormatting.GRAY + "Upgrade:");
            event.getToolTip().add(TextFormatting.AQUA + " " + pretty + " Armor Trim");
            if (trim.hasKey("material")) {
                String mat = trim.getString("material");
                if (!mat.isEmpty()) {
                    mat = Character.toUpperCase(mat.charAt(0)) + mat.substring(1);
                    event.getToolTip().add(TextFormatting.YELLOW + " " + mat + " Material");
                }
            }
        }
    }
}
