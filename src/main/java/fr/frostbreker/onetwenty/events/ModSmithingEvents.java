package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.screen.ModSmithingMenu;
import fr.frostbreker.onetwenty.trim.ArmorTrim;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.IWorldPosCallable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.network.NetworkHooks;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModSmithingEvents {
    private static final ITextComponent SMITHING_TITLE = new TranslationTextComponent("container.upgrade");

    @SubscribeEvent
    public static void onRightClickSmithingTable(PlayerInteractEvent.RightClickBlock event) {
        World level = event.getWorld();
        BlockPos pos = event.getPos();
        if (event.getEntity().isShiftKeyDown() && !event.getItemStack().isEmpty()) {
            return;
        }
        if (level.getBlockState(pos).is(Blocks.SMITHING_TABLE)) {
            if (!level.isClientSide && event.getEntity() instanceof ServerPlayerEntity) {
                ServerPlayerEntity serverPlayer = (ServerPlayerEntity) event.getEntity();
                serverPlayer.awardStat(net.minecraft.stats.Stats.INTERACT_WITH_SMITHING_TABLE);
                NetworkHooks.openGui(serverPlayer,
                        new SimpleNamedContainerProvider(
                                (id, inv, player) -> new ModSmithingMenu(id, inv, IWorldPosCallable.create(level, pos)),
                                SMITHING_TITLE
                        ),
                        pos);
            }
            event.setCanceled(true);
            event.setCancellationResult(ActionResultType.sidedSuccess(level.isClientSide));
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ArmorTrim.appendUpgradeHoverText(event.getItemStack(), event.getToolTip());
    }
}
