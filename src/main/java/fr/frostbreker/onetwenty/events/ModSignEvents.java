package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSounds;
import fr.frostbreker.onetwenty.network.ModNetwork;
import fr.frostbreker.onetwenty.objects.items.ModHangingSignItem;
import fr.frostbreker.onetwenty.sign.Signs;
import fr.frostbreker.onetwenty.sign.TwoSidedSign;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Using a sign: typing again on either side, dyes, ink and wax. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModSignEvents {
    /** Runs before the mods that only know the front. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickSign(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getWorld();
        BlockPos pos = event.getPos();
        Player player = event.getPlayer();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SignBlockEntity) || player.isSecondaryUseActive() && !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty())) {
            return;
        }
        SignBlockEntity sign = (SignBlockEntity) blockEntity;
        TwoSidedSign sides = (TwoSidedSign) sign;
        BlockState state = sign.getBlockState();
        ItemStack stack = event.getItemStack();
        boolean front = Signs.isFacingFront(sign, player);
        boolean command = Signs.hasCommand(sign, front);
        if (stack.getItem() instanceof ModHangingSignItem && !(sides.onetwenty$isWaxed() && command) && Signs.isPlaceForNextSign(state, event.getFace())) {
            event.setUseBlock(Event.Result.DENY);
            return;
        }
        if (sides.onetwenty$isWaxed()) {
            if (!level.isClientSide) {
                Signs.runCommands(sign, front, (ServerPlayer) player);
                level.playSound(null, pos, ModSounds.WAXED_SIGN_INTERACT_FAIL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            }
            event.setUseBlock(Event.Result.DENY);
            return;
        }
        event.setCancellationResult(level.isClientSide && !isApplicable(stack) ? InteractionResult.CONSUME : InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (level.isClientSide) {
            return;
        }
        ServerPlayer user = (ServerPlayer) player;
        Signs.runCommands(sign, front, user);
        boolean free = player.mayBuild() && !Signs.isEditedByOther(sign, player);
        ItemStack used = stack.copy();
        if (free && apply((ServerLevel) level, sign, sides, front, stack)) {
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            sign.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(user, pos, used);
        } else if (free && !command && Signs.isEditable(sign, front)) {
            sides.onetwenty$setEditor(player.getUUID());
            user.connection.send(sign.getUpdatePacket());
            ModNetwork.openSignEditor(user, pos, front);
        }
    }

    private static boolean isApplicable(ItemStack stack) {
        return stack.getItem() instanceof DyeItem || stack.is(Items.HONEYCOMB) || stack.is(Items.INK_SAC) || stack.is(Items.GLOW_INK_SAC);
    }

    /** @return whether the item changed the sign */
    private static boolean apply(ServerLevel level, SignBlockEntity sign, TwoSidedSign sides, boolean front, ItemStack stack) {
        BlockPos pos = sign.getBlockPos();
        if (stack.is(Items.HONEYCOMB)) {
            sides.onetwenty$setWaxed(true);
            level.levelEvent(null, 3003, pos, 0);
            return true;
        }
        if (!Signs.hasText(sign, front)) {
            return false;
        }
        boolean glow = stack.is(Items.GLOW_INK_SAC);
        if (glow || stack.is(Items.INK_SAC)) {
            if (sides.onetwenty$isGlowing(front) == glow) {
                return false;
            }
            sides.onetwenty$setGlowing(front, glow);
            play(level, pos, glow ? SoundEvents.GLOW_INK_SAC_USE : SoundEvents.INK_SAC_USE);
            return true;
        }
        DyeColor color = stack.getItem() instanceof DyeItem ? ((DyeItem) stack.getItem()).getDyeColor() : null;
        if (color == null || color == sides.onetwenty$getColor(front)) {
            return false;
        }
        sides.onetwenty$setColor(front, color);
        play(level, pos, SoundEvents.DYE_USE);
        return true;
    }

    private static void play(Level level, BlockPos pos, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
