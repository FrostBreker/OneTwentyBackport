package fr.frostbreker.onetwenty.event;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityParrot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.EnumActionResult;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Arrays;
import java.util.Set;

/** Flower pots, fuel, and the animals that eat the seeds of 1.20. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class PlantEvents {
    private PlantEvents() {
    }

    /** Chickens and parrots like the seeds that a sniffer finds. */
    public static void feedBirds() {
        addSeeds(EntityChicken.class, "field_184761_bD");
        addSeeds(EntityParrot.class, "field_192016_bJ");
    }

    private static <T> void addSeeds(Class<T> animal, String field) {
        Set<Item> food = ObfuscationReflectionHelper.getPrivateValue(animal, null, field);
        food.addAll(Arrays.asList(ModItems.TORCHFLOWER_SEEDS, ModItems.PITCHER_POD));
    }

    @SubscribeEvent
    public static void onUsePot(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        IBlockState state = world.getBlockState(event.getPos());
        if (state.getBlock() != Blocks.FLOWER_POT) {
            return;
        }
        ItemStack stack = event.getItemStack();
        Block potted = stack.getItem() == Item.getItemFromBlock(ModBlocks.CHERRY_SAPLING) ? ModBlocks.POTTED_CHERRY_SAPLING
                : stack.getItem() == Item.getItemFromBlock(ModBlocks.TORCHFLOWER) ? ModBlocks.POTTED_TORCHFLOWER : null;
        TileEntity tile = world.getTileEntity(event.getPos());
        if (potted == null || !(tile instanceof TileEntityFlowerPot) || ((TileEntityFlowerPot) tile).getFlowerPotItem() != null
                && !((TileEntityFlowerPot) tile).getFlowerItemStack().isEmpty()) {
            return;
        }
        if (!world.isRemote) {
            EntityPlayer player = event.getEntityPlayer();
            world.setBlockState(event.getPos(), potted.getDefaultState(), 3);
            player.addStat(StatList.FLOWER_POTTED);
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
        }
        event.setCancellationResult(EnumActionResult.SUCCESS);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFuel(FurnaceFuelBurnTimeEvent event) {
        Item item = event.getItemStack().getItem();
        if (item.getRegistryName() == null || !item.getRegistryName().getNamespace().equals(OneTwentyMod.MOD_ID)) {
            return;
        }
        Block block = Block.getBlockFromItem(item);
        String name = item.getRegistryName().getPath();
        if (name.contains("crimson") || name.contains("warped")) {
            event.setBurnTime(0);
        } else if (name.endsWith("_hanging_sign")) {
            event.setBurnTime(800);
        } else if (name.endsWith("_boat") || name.endsWith("_raft")) {
            event.setBurnTime(1200);
        } else if (name.endsWith("_sign") || name.endsWith("_door") || block instanceof BlockDoor) {
            event.setBurnTime(200);
        } else if (block instanceof BlockSlab) {
            event.setBurnTime(150);
        } else if (block instanceof BlockButton || block == ModBlocks.CHERRY_SAPLING) {
            event.setBurnTime(100);
        }
    }
}
