package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ActionResultType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SignItem;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModSignEvents {
    private static final String WAXED_KEY = "onetwenty_waxed";

    @SubscribeEvent
    public static void onRightClickSign(PlayerInteractEvent.RightClickBlock event) {
        World level = event.getWorld();
        BlockPos pos = event.getPos();
        PlayerEntity player = event.getPlayer();

        if (player.isShiftKeyDown()) {
            return;
        }

        TileEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SignTileEntity)) {
            return;
        }
        SignTileEntity signBlockEntity = (SignTileEntity) blockEntity;

        ItemStack heldItem = event.getItemStack();
        boolean isWaxed = signBlockEntity.getTileData().getBoolean(WAXED_KEY);

        // Waxing a sign with Honeycomb
        if (heldItem.getItem() == Items.HONEYCOMB) {
            if (!isWaxed) {
                if (!level.isClientSide) {
                    signBlockEntity.getTileData().putBoolean(WAXED_KEY, true);
                    signBlockEntity.setEditable(false);
                    signBlockEntity.setChanged();
                    if (!player.abilities.instabuild) {
                        heldItem.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundCategory.BLOCKS, 1.0F, 1.0F);
                    if (level instanceof ServerWorld) {
                        ServerWorld serverLevel = (ServerWorld) level;
                        serverLevel.sendParticles(ParticleTypes.FALLING_HONEY,
                                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                                8, 0.3D, 0.3D, 0.3D, 0.05D);
                    }
                }
                event.setCanceled(true);
                event.setCancellationResult(ActionResultType.sidedSuccess(level.isClientSide));
            }
            return;
        }

        // Block editing, dyeing, or glowing on waxed signs
        if (isWaxed) {
            if (heldItem.getItem() instanceof DyeItem || heldItem.getItem() == Items.INK_SAC) {
                if (!level.isClientSide) {
                    level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundCategory.BLOCKS, 0.6F, 1.2F);
                }
                event.setCanceled(true);
                event.setCancellationResult(ActionResultType.sidedSuccess(level.isClientSide));
            }
            return;
        }

        // Allow vanilla dye / ink / glow ink / placing another sign to pass through normally
        if (heldItem.getItem() instanceof DyeItem
                || heldItem.getItem() == Items.INK_SAC
                || heldItem.getItem() instanceof SignItem) {
            return;
        }

        // Re-open sign edit screen (1.20 sign editing mechanic)
        if (heldItem.isEmpty()) {
            if (!level.isClientSide) {
                signBlockEntity.setEditable(true);
                signBlockEntity.setAllowedPlayerEditor(player);
                player.openTextEdit(signBlockEntity);
            }
            event.setCanceled(true);
            event.setCancellationResult(ActionResultType.sidedSuccess(level.isClientSide));
        }
    }
}
