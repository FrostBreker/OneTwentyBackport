package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.screen.ModSmithingMenu;
import fr.frostbreker.onetwenty.trim.ArmorTrim;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkHooks;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModSmithingEvents {
    private static final Component SMITHING_TITLE = new TranslatableComponent("container.upgrade");

    @SubscribeEvent
    public static void onRightClickSmithingTable(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getWorld();
        BlockPos pos = event.getPos();
        if (event.getEntity().isShiftKeyDown() && !event.getItemStack().isEmpty()) {
            return;
        }
        if (level.getBlockState(pos).is(Blocks.SMITHING_TABLE)) {
            if (!level.isClientSide && event.getEntity() instanceof ServerPlayer serverPlayer) {
                serverPlayer.awardStat(net.minecraft.stats.Stats.INTERACT_WITH_SMITHING_TABLE);
                NetworkHooks.openGui(serverPlayer,
                        new SimpleMenuProvider(
                                (id, inv, player) -> new ModSmithingMenu(id, inv, ContainerLevelAccess.create(level, pos)),
                                SMITHING_TITLE
                        ),
                        pos);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ArmorTrim.appendUpgradeHoverText(event.getItemStack(), event.getToolTip());
    }
}
