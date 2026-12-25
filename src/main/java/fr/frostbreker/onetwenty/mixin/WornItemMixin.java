package fr.frostbreker.onetwenty.mixin;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Using an armor piece or an elytra swaps it with the one that the player wears. */
@Mixin({ArmorItem.class, ElytraItem.class})
public abstract class WornItemMixin {
    @Inject(method = "use", at = @At("RETURN"), cancellable = true)
    private void onetwenty$swap(World level, PlayerEntity player, Hand hand, CallbackInfoReturnable<ActionResult<ItemStack>> callback) {
        if (callback.getReturnValue().getResult() != ActionResultType.FAIL) {
            return;
        }
        ItemStack held = player.getItemInHand(hand);
        EquipmentSlotType slot = MobEntity.getEquipmentSlotForItem(held);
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
        callback.setReturnValue(ActionResult.sidedSuccess(taken, level.isClientSide));
    }
}
