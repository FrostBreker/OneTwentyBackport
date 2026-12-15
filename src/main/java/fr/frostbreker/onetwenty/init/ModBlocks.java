package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockButton120;
import fr.frostbreker.onetwenty.block.BlockCalibratedSculkSensor;
import fr.frostbreker.onetwenty.block.BlockCherryLeaves;
import fr.frostbreker.onetwenty.block.BlockCherrySapling;
import fr.frostbreker.onetwenty.block.BlockChiseledBookshelf;
import fr.frostbreker.onetwenty.block.BlockDecoratedPot;
import fr.frostbreker.onetwenty.block.BlockDoor120;
import fr.frostbreker.onetwenty.block.BlockFence120;
import fr.frostbreker.onetwenty.block.BlockFenceGate120;
import fr.frostbreker.onetwenty.block.BlockHangingSign120;
import fr.frostbreker.onetwenty.block.BlockPillar120;
import fr.frostbreker.onetwenty.block.BlockPlant120;
import fr.frostbreker.onetwenty.block.BlockPressurePlate120;
import fr.frostbreker.onetwenty.block.BlockSlab120;
import fr.frostbreker.onetwenty.block.BlockSmithingTable;
import fr.frostbreker.onetwenty.block.BlockSnifferEgg;
import fr.frostbreker.onetwenty.block.BlockStairs120;
import fr.frostbreker.onetwenty.block.BlockSuspicious;
import fr.frostbreker.onetwenty.block.BlockTrapdoor120;
import fr.frostbreker.onetwenty.block.BlockWood120;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModBlocks {
    public static final List<Block> ALL_BLOCKS = new ArrayList<>();
    public static final List<Block> DOOR_BLOCKS = new ArrayList<>();

    public static final Block CHERRY_LOG = add(new BlockPillar120("cherry_log"));
    public static final Block STRIPPED_CHERRY_LOG = add(new BlockPillar120("stripped_cherry_log"));
    public static final Block CHERRY_WOOD = add(new BlockPillar120("cherry_wood"));
    public static final Block STRIPPED_CHERRY_WOOD = add(new BlockPillar120("stripped_cherry_wood"));
    public static final Block CHERRY_PLANKS = add(new BlockWood120("cherry_planks", Material.WOOD, SoundType.WOOD, 2.0F, 3.0F));
    public static final Block CHERRY_STAIRS = add(new BlockStairs120("cherry_stairs", CHERRY_PLANKS.getDefaultState()));
    public static final Block CHERRY_SLAB = add(new BlockSlab120("cherry_slab"));
    public static final Block CHERRY_DOOR = addDoor(new BlockDoor120("cherry_door", () -> ModItems.CHERRY_DOOR_ITEM));
    public static final Block CHERRY_FENCE = add(new BlockFence120("cherry_fence"));
    public static final Block CHERRY_FENCE_GATE = add(new BlockFenceGate120("cherry_fence_gate"));
    public static final Block CHERRY_TRAPDOOR = add(new BlockTrapdoor120("cherry_trapdoor"));
    public static final Block CHERRY_PRESSURE_PLATE = add(new BlockPressurePlate120("cherry_pressure_plate"));
    public static final Block CHERRY_BUTTON = add(new BlockButton120("cherry_button"));
    public static final Block CHERRY_LEAVES = add(new BlockCherryLeaves());
    public static final Block CHERRY_SAPLING = add(new BlockCherrySapling());
    public static final Block PINK_PETALS = add(new BlockPlant120("pink_petals", true));

    public static final Block BAMBOO_BLOCK = add(new BlockPillar120("bamboo_block"));
    public static final Block STRIPPED_BAMBOO_BLOCK = add(new BlockPillar120("stripped_bamboo_block"));
    public static final Block BAMBOO_PLANKS = add(new BlockWood120("bamboo_planks", Material.WOOD, SoundType.WOOD, 2.0F, 3.0F));
    public static final Block BAMBOO_MOSAIC = add(new BlockWood120("bamboo_mosaic", Material.WOOD, SoundType.WOOD, 2.0F, 3.0F));
    public static final Block BAMBOO_STAIRS = add(new BlockStairs120("bamboo_stairs", BAMBOO_PLANKS.getDefaultState()));
    public static final Block BAMBOO_SLAB = add(new BlockSlab120("bamboo_slab"));
    public static final Block BAMBOO_MOSAIC_STAIRS = add(new BlockStairs120("bamboo_mosaic_stairs", BAMBOO_MOSAIC.getDefaultState()));
    public static final Block BAMBOO_MOSAIC_SLAB = add(new BlockSlab120("bamboo_mosaic_slab"));
    public static final Block BAMBOO_DOOR = addDoor(new BlockDoor120("bamboo_door", () -> ModItems.BAMBOO_DOOR_ITEM));
    public static final Block BAMBOO_FENCE = add(new BlockFence120("bamboo_fence"));
    public static final Block BAMBOO_FENCE_GATE = add(new BlockFenceGate120("bamboo_fence_gate"));
    public static final Block BAMBOO_TRAPDOOR = add(new BlockTrapdoor120("bamboo_trapdoor"));
    public static final Block BAMBOO_PRESSURE_PLATE = add(new BlockPressurePlate120("bamboo_pressure_plate"));
    public static final Block BAMBOO_BUTTON = add(new BlockButton120("bamboo_button"));

    public static final Block SUSPICIOUS_SAND = add(new BlockSuspicious("suspicious_sand", SoundType.SAND, Blocks.SAND));
    public static final Block SUSPICIOUS_GRAVEL = add(new BlockSuspicious("suspicious_gravel", SoundType.GROUND, Blocks.GRAVEL));
    public static final Block DECORATED_POT = add(new BlockDecoratedPot());
    public static final Block CHISELED_BOOKSHELF = add(new BlockChiseledBookshelf());
    public static final Block SNIFFER_EGG = add(new BlockSnifferEgg());
    public static final Block TORCHFLOWER = add(new BlockPlant120("torchflower"));
    public static final Block PITCHER_PLANT = add(new BlockPlant120("pitcher_plant"));
    public static final Block PIGLIN_HEAD = add(new BlockWood120("piglin_head", Material.CIRCUITS, SoundType.STONE, 1.0F, 1.0F));
    public static final Block SMITHING_TABLE = add(new BlockSmithingTable());
    public static final Block CALIBRATED_SCULK_SENSOR = add(new BlockCalibratedSculkSensor());

    // All 11 Hanging Signs (vanilla + cherry + bamboo + cross-mod crimson/warped/mangrove)
    public static final Block OAK_HANGING_SIGN = add(new BlockHangingSign120("oak_hanging_sign"));
    public static final Block SPRUCE_HANGING_SIGN = add(new BlockHangingSign120("spruce_hanging_sign"));
    public static final Block BIRCH_HANGING_SIGN = add(new BlockHangingSign120("birch_hanging_sign"));
    public static final Block JUNGLE_HANGING_SIGN = add(new BlockHangingSign120("jungle_hanging_sign"));
    public static final Block ACACIA_HANGING_SIGN = add(new BlockHangingSign120("acacia_hanging_sign"));
    public static final Block DARK_OAK_HANGING_SIGN = add(new BlockHangingSign120("dark_oak_hanging_sign"));
    public static final Block MANGROVE_HANGING_SIGN = add(new BlockHangingSign120("mangrove_hanging_sign"));
    public static final Block CRIMSON_HANGING_SIGN = add(new BlockHangingSign120("crimson_hanging_sign"));
    public static final Block WARPED_HANGING_SIGN = add(new BlockHangingSign120("warped_hanging_sign"));
    public static final Block CHERRY_HANGING_SIGN = add(new BlockHangingSign120("cherry_hanging_sign"));
    public static final Block BAMBOO_HANGING_SIGN = add(new BlockHangingSign120("bamboo_hanging_sign"));

    private ModBlocks() {}
    private static Block add(Block b) { ALL_BLOCKS.add(b); return b; }
    private static Block addDoor(Block b) { DOOR_BLOCKS.add(b); return b; }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(ALL_BLOCKS.toArray(new Block[0]));
        event.getRegistry().registerAll(DOOR_BLOCKS.toArray(new Block[0]));
    }

    @SubscribeEvent
    public static void registerItemBlocks(RegistryEvent.Register<Item> event) {
        for (Block b : ALL_BLOCKS) {
            ItemBlock ib = new ItemBlock(b);
            ib.setRegistryName(b.getRegistryName());
            event.getRegistry().register(ib);
        }
    }
}
