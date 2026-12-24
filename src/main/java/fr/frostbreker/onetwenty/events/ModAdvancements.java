package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.objects.blocks.DecoratedPotBlockEntity;
import net.minecraft.advancements.Advancement;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Gives the advancements of 1.20 that no trigger of this version can see. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ModAdvancements {
    private ModAdvancements() {
    }

    public static void grant(PlayerEntity player, String advancement, String criterion) {
        if (!(player instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
        Advancement found = serverPlayer.server.getAdvancements().getAdvancement(new ResourceLocation(OneTwentyMod.MOD_ID, advancement));
        if (found != null) {
            serverPlayer.getAdvancements().award(found, criterion);
        }
    }

    /** @param pattern the path of the pattern, like "rib" */
    public static void trimmed(PlayerEntity player, String pattern) {
        grant(player, "adventure/trim_with_any_armor_pattern", "trimmed");
        grant(player, "adventure/trim_with_all_exclusive_armor_patterns", pattern);
    }

    /** Careful Restoration: a pot made of four sherds, without any brick. */
    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack stack = event.getCrafting();
        CompoundNBT tag = stack.getTagElement("BlockEntityTag");
        if (stack.getItem() == ModBlocks.DECORATED_POT.get().asItem() && tag != null
                && DecoratedPotBlockEntity.loadSherds(tag).stream().noneMatch(sherd -> sherd == Items.BRICK)) {
            grant(event.getPlayer(), "adventure/craft_decorated_pot", "pot");
        }
    }

    /** The Power of Books: a comparator reads a chiseled bookshelf, whichever of the two was placed last. */
    @SubscribeEvent
    public static void onPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayerEntity)) {
            return;
        }
        IWorld level = event.getWorld();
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
            grant((ServerPlayerEntity) event.getEntity(), "adventure/read_power_from_chiseled_bookshelf", "bookshelf");
        }
    }
}
