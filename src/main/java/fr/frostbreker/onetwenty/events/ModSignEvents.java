package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SignItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModSignEvents {
    private static final String WAXED_KEY = "onetwenty_waxed";

    @SubscribeEvent
    public static void onRightClickSign(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getEntity();

        if (player.isShiftKeyDown()) {
            return;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SignBlockEntity signBlockEntity)) {
            return;
        }

        ItemStack heldItem = event.getItemStack();
        boolean isWaxed = signBlockEntity.getPersistentData().getBoolean(WAXED_KEY);

        // Waxing a sign with Honeycomb
        if (heldItem.is(Items.HONEYCOMB)) {
            if (!isWaxed) {
                if (!level.isClientSide) {
                    signBlockEntity.getPersistentData().putBoolean(WAXED_KEY, true);
                    signBlockEntity.setEditable(false);
                    signBlockEntity.setChanged();
                    if (!player.getAbilities().instabuild) {
                        heldItem.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
                    if (level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.WAX_ON,
                                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                                8, 0.3D, 0.3D, 0.3D, 0.05D);
                    }
                }
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            }
            return;
        }

        // Block editing, dyeing, or glowing on waxed signs
        if (isWaxed) {
            if (heldItem.getItem() instanceof DyeItem || heldItem.is(Items.GLOW_INK_SAC) || heldItem.is(Items.INK_SAC)) {
                if (!level.isClientSide) {
                    level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.6F, 1.2F);
                }
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
            }
            return;
        }

        // Allow vanilla dye / ink / glow ink / placing another sign to pass through normally
        if (heldItem.getItem() instanceof DyeItem
                || heldItem.is(Items.GLOW_INK_SAC)
                || heldItem.is(Items.INK_SAC)
                || heldItem.getItem() instanceof SignItem) {
            return;
        }

        // Re-open sign edit screen (1.20 sign editing mechanic)
        if (heldItem.isEmpty()) {
            if (!level.isClientSide) {
                signBlockEntity.setEditable(true);
                signBlockEntity.setAllowedPlayerEditor(player.getUUID());
                player.openTextEdit(signBlockEntity);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        }
    }
}
