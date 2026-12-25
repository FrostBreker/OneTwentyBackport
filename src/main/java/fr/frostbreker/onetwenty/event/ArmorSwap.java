package fr.frostbreker.onetwenty.event;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemElytra;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumActionResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Using an armor piece or an elytra swaps it with the one that the player wears. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ArmorSwap {
    private ArmorSwap() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onUse(PlayerInteractEvent.RightClickItem event) {
        EntityPlayer player = event.getEntityPlayer();
        ItemStack held = event.getItemStack();
        if (!(held.getItem() instanceof ItemArmor || held.getItem() instanceof ItemElytra) || player.getCooldownTracker().hasCooldown(held.getItem())) {
            return;
        }
        EntityEquipmentSlot slot = EntityLiving.getSlotForItemStack(held);
        ItemStack worn = player.getItemStackFromSlot(slot);
        if (worn.isEmpty() || EnchantmentHelper.hasBindingCurse(worn) || ItemStack.areItemStacksEqual(held, worn)) {
            return;
        }
        StatBase used = StatList.getObjectUseStats(held.getItem());
        if (!event.getWorld().isRemote && used != null) {
            player.addStat(used);
        }
        ItemStack taken = worn.copy();
        player.setItemStackToSlot(slot, held.copy());
        player.setHeldItem(event.getHand(), taken);
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
    }
}
