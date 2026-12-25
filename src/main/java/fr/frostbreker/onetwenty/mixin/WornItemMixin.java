package fr.frostbreker.onetwenty.mixin;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Using an armor piece or an elytra swaps it with the one that the player wears. */
@Mixin({ArmorItem.class, ElytraItem.class})
public abstract class WornItemMixin {
    @Inject(method = "use", at = @At("RETURN"), cancellable = true)
    private void onetwenty$swap(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResultHolder<ItemStack>> callback) {
        if (callback.getReturnValue().getResult() != InteractionResult.FAIL) {
            return;
        }
        ItemStack held = player.getItemInHand(hand);
        EquipmentSlot slot = Mob.getEquipmentSlotForItem(held);
        ItemStack worn = player.getItemBySlot(slot);
        if (held.isEmpty() || worn.isEmpty() || EnchantmentHelper.hasBindingCurse(worn) || ItemStack.matches(held, worn)) {
            return;
        }
        if (!level.isClientSide) {
            player.awardStat(Stats.ITEM_USED.get((Item) (Object) this));
        }
        ItemStack taken = worn.copy();
        player.setItemSlot(slot, held.copy());
        held.setCount(0);
        callback.setReturnValue(InteractionResultHolder.sidedSuccess(taken, level.isClientSide));
    }
}
