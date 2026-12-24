package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.objects.blocks.DecoratedPotBlockEntity;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Gives the advancements of 1.20 that no trigger of this version can see. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ModAdvancements {
    private ModAdvancements() {
    }

    public static void grant(Player player, String advancement, String criterion) {
        if (!(player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer serverPlayer = (ServerPlayer) player;
        Advancement found = serverPlayer.server.getAdvancements().getAdvancement(new ResourceLocation(OneTwentyMod.MOD_ID, advancement));
        if (found != null) {
            serverPlayer.getAdvancements().award(found, criterion);
        }
    }

    /** @param pattern the path of the pattern, like "rib" */
    public static void trimmed(Player player, String pattern) {
        grant(player, "adventure/trim_with_any_armor_pattern", "trimmed");
        grant(player, "adventure/trim_with_all_exclusive_armor_patterns", pattern);
    }

    /** Careful Restoration: a pot made of four sherds, without any brick. */
    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack stack = event.getCrafting();
        CompoundTag tag = stack.getTagElement("BlockEntityTag");
        if (stack.getItem() == ModBlocks.DECORATED_POT.get().asItem() && tag != null
                && DecoratedPotBlockEntity.loadSherds(tag).stream().noneMatch(sherd -> sherd == Items.BRICK)) {
            grant(event.getEntity(), "adventure/craft_decorated_pot", "pot");
        }
    }

    /** The Power of Books: a comparator reads a chiseled bookshelf, whichever of the two was placed last. */
    @SubscribeEvent
    public static void onPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) {
            return;
        }
        LevelAccessor level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState placed = event.getPlacedBlock();
        boolean reads = false;
        if (placed.getBlock() == Blocks.COMPARATOR) {
            reads = level.getBlockState(pos.relative(placed.getValue(ComparatorBlock.FACING))).getBlock() == ModBlocks.CHISELED_BOOKSHELF.get();
        } else if (placed.getBlock() == ModBlocks.CHISELED_BOOKSHELF.get()) {
            for (Direction side : Direction.Plane.HORIZONTAL) {
                BlockState beside = level.getBlockState(pos.relative(side));
                reads |= beside.getBlock() == Blocks.COMPARATOR && beside.getValue(ComparatorBlock.FACING) == side.getOpposite();
            }
        }
        if (reads) {
            grant((ServerPlayer) event.getEntity(), "adventure/read_power_from_chiseled_bookshelf", "bookshelf");
        }
    }
}
