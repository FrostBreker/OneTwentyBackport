package fr.frostbreker.onetwenty.events;

import fr.frostbreker.frostbackport.gameevent.WildGameEvents;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSounds;
import fr.frostbreker.onetwenty.network.ModNetwork;
import fr.frostbreker.onetwenty.objects.items.ModHangingSignItem;
import fr.frostbreker.onetwenty.sculk.WildUpdateSculk;
import fr.frostbreker.onetwenty.sign.CavesAndCliffsSign;
import fr.frostbreker.onetwenty.sign.Signs;
import fr.frostbreker.onetwenty.sign.TwoSidedSign;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stats.Stats;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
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
        World level = event.getWorld();
        BlockPos pos = event.getPos();
        PlayerEntity player = event.getPlayer();
        TileEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SignTileEntity) || player.isSecondaryUseActive() && !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty())) {
            return;
        }
        SignTileEntity sign = (SignTileEntity) blockEntity;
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
                Signs.runCommands(sign, front, (ServerPlayerEntity) player);
                level.playSound(null, pos, ModSounds.WAXED_SIGN_INTERACT_FAIL.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            }
            event.setUseBlock(Event.Result.DENY);
            return;
        }
        event.setCancellationResult(level.isClientSide && !isApplicable(stack) ? ActionResultType.CONSUME : ActionResultType.SUCCESS);
        event.setCanceled(true);
        if (level.isClientSide) {
            return;
        }
        ServerPlayerEntity user = (ServerPlayerEntity) player;
        Signs.runCommands(sign, front, user);
        boolean free = player.mayBuild() && !Signs.isEditedByOther(sign, player);
        ItemStack used = stack.copy();
        if (free && apply((ServerWorld) level, sign, sides, front, stack)) {
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            if (!player.isCreative()) {
                stack.shrink(1);
            }
            sign.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
            WildUpdateSculk.post((ServerWorld) level, WildGameEvents.BLOCK_CHANGE, pos, player, state);
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(user, pos, used);
        } else if (free && !command && Signs.isEditable(sign, front)) {
            sides.onetwenty$setEditor(player.getUUID());
            user.connection.send(sign.getUpdatePacket());
            ModNetwork.openSignEditor(user, pos, front);
        }
    }

    private static boolean isApplicable(ItemStack stack) {
        return stack.getItem() instanceof DyeItem || stack.getItem() == Items.HONEYCOMB || stack.getItem() == Items.INK_SAC || CavesAndCliffsSign.isGlowInk(stack);
    }

    /** @return whether the item changed the sign */
    private static boolean apply(ServerWorld level, SignTileEntity sign, TwoSidedSign sides, boolean front, ItemStack stack) {
        BlockPos pos = sign.getBlockPos();
        if (stack.getItem() == Items.HONEYCOMB) {
            sides.onetwenty$setWaxed(true);
            play(level, pos, ModSounds.HONEYCOMB_WAX_ON.get());
            level.sendParticles(CavesAndCliffsSign.waxParticle(), pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 8, 0.3D, 0.3D, 0.3D, 0.05D);
            return true;
        }
        if (!Signs.hasText(sign, front)) {
            return false;
        }
        boolean glow = CavesAndCliffsSign.isGlowInk(stack);
        if (glow || stack.getItem() == Items.INK_SAC) {
            if (sides.onetwenty$isGlowing(front) == glow) {
                return false;
            }
            sides.onetwenty$setGlowing(front, glow);
            play(level, pos, glow ? ModSounds.GLOW_INK_SAC_USE.get() : ModSounds.INK_SAC_USE.get());
            return true;
        }
        DyeColor color = stack.getItem() instanceof DyeItem ? ((DyeItem) stack.getItem()).getDyeColor() : null;
        if (color == null || color == sides.onetwenty$getColor(front)) {
            return false;
        }
        sides.onetwenty$setColor(front, color);
        play(level, pos, ModSounds.DYE_USE.get());
        return true;
    }

    private static void play(World level, BlockPos pos, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }
}
