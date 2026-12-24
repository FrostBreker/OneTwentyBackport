package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.BlockButton120;
import fr.frostbreker.onetwenty.block.BlockCherryLeaves;
import fr.frostbreker.onetwenty.block.BlockCherrySapling;
import fr.frostbreker.onetwenty.block.BlockChiseledBookshelf;
import fr.frostbreker.onetwenty.block.BlockDecoratedPot;
import fr.frostbreker.onetwenty.block.BlockDoor120;
import fr.frostbreker.onetwenty.block.BlockFence120;
import fr.frostbreker.onetwenty.block.BlockFenceGate120;
import fr.frostbreker.onetwenty.block.BlockHangingSign120;
import fr.frostbreker.onetwenty.block.BlockPiglinHead;
import fr.frostbreker.onetwenty.block.BlockPillar120;
import fr.frostbreker.onetwenty.block.BlockPinkPetals;
import fr.frostbreker.onetwenty.block.BlockPitcherCrop;
import fr.frostbreker.onetwenty.block.BlockPitcherPlant;
import fr.frostbreker.onetwenty.block.BlockPlant120;
import fr.frostbreker.onetwenty.block.BlockPotted120;
import fr.frostbreker.onetwenty.block.BlockPressurePlate120;
import fr.frostbreker.onetwenty.block.BlockSign120;
import fr.frostbreker.onetwenty.block.BlockSlab120;
import fr.frostbreker.onetwenty.block.BlockSmithingTable;
import fr.frostbreker.onetwenty.block.BlockSnifferEgg;
import fr.frostbreker.onetwenty.block.BlockStairs120;
import fr.frostbreker.onetwenty.block.BlockSuspicious;
import fr.frostbreker.onetwenty.block.BlockTorchflowerCrop;
import fr.frostbreker.onetwenty.block.BlockTrapdoor120;
import fr.frostbreker.onetwenty.block.BlockWood120;
import fr.frostbreker.onetwenty.item.ItemHangingSign;
import fr.frostbreker.onetwenty.item.ItemPiglinHead;
import fr.frostbreker.onetwenty.item.ItemSign120;
import fr.frostbreker.onetwenty.sculk.BlockCalibratedSculkSensor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemSlab;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModBlocks {
    public static final List<Block> ALL_BLOCKS = new ArrayList<>();
    public static final List<Block> DOOR_BLOCKS = new ArrayList<>();
    /** Blocks without an item of their own. */
    private static final List<Block> WITHOUT_ITEM = new ArrayList<>();

    public static final Block CHERRY_LOG = add(new BlockPillar120("cherry_log"));
    public static final Block STRIPPED_CHERRY_LOG = add(new BlockPillar120("stripped_cherry_log"));
    public static final Block CHERRY_WOOD = add(new BlockPillar120("cherry_wood"));
    public static final Block STRIPPED_CHERRY_WOOD = add(new BlockPillar120("stripped_cherry_wood"));
    public static final Block CHERRY_PLANKS = add(new BlockWood120("cherry_planks", Material.WOOD, ModSoundTypes.wood("cherry_planks"), 2.0F, 5.0F));
    public static final Block CHERRY_STAIRS = add(new BlockStairs120("cherry_stairs", CHERRY_PLANKS.getDefaultState()));
    public static final BlockSlab120 CHERRY_SLAB = add(new BlockSlab120.Half("cherry_slab"));
    public static final BlockSlab120 CHERRY_DOUBLE_SLAB = addWithoutItem(new BlockSlab120.Double("cherry_double_slab", CHERRY_SLAB));
    public static final Block CHERRY_DOOR = addDoor(new BlockDoor120("cherry_door", () -> ModItems.CHERRY_DOOR_ITEM));
    public static final Block CHERRY_FENCE = add(new BlockFence120("cherry_fence"));
    public static final Block CHERRY_FENCE_GATE = add(new BlockFenceGate120("cherry_fence_gate"));
    public static final Block CHERRY_TRAPDOOR = add(new BlockTrapdoor120("cherry_trapdoor"));
    public static final Block CHERRY_PRESSURE_PLATE = add(new BlockPressurePlate120("cherry_pressure_plate"));
    public static final Block CHERRY_BUTTON = add(new BlockButton120("cherry_button"));
    public static final Block CHERRY_LEAVES = add(new BlockCherryLeaves());
    public static final Block CHERRY_SAPLING = add(new BlockCherrySapling());
    public static final BlockPinkPetals PINK_PETALS = add(new BlockPinkPetals());

    public static final Block BAMBOO_BLOCK = add(new BlockPillar120("bamboo_block"));
    public static final Block STRIPPED_BAMBOO_BLOCK = add(new BlockPillar120("stripped_bamboo_block"));
    public static final Block BAMBOO_PLANKS = add(new BlockWood120("bamboo_planks", Material.WOOD, ModSoundTypes.wood("bamboo_planks"), 2.0F, 5.0F));
    public static final Block BAMBOO_MOSAIC = add(new BlockWood120("bamboo_mosaic", Material.WOOD, ModSoundTypes.wood("bamboo_mosaic"), 2.0F, 5.0F));
    public static final Block BAMBOO_STAIRS = add(new BlockStairs120("bamboo_stairs", BAMBOO_PLANKS.getDefaultState()));
    public static final BlockSlab120 BAMBOO_SLAB = add(new BlockSlab120.Half("bamboo_slab"));
    public static final BlockSlab120 BAMBOO_DOUBLE_SLAB = addWithoutItem(new BlockSlab120.Double("bamboo_double_slab", BAMBOO_SLAB));
    public static final Block BAMBOO_MOSAIC_STAIRS = add(new BlockStairs120("bamboo_mosaic_stairs", BAMBOO_MOSAIC.getDefaultState()));
    public static final BlockSlab120 BAMBOO_MOSAIC_SLAB = add(new BlockSlab120.Half("bamboo_mosaic_slab"));
    public static final BlockSlab120 BAMBOO_MOSAIC_DOUBLE_SLAB = addWithoutItem(new BlockSlab120.Double("bamboo_mosaic_double_slab", BAMBOO_MOSAIC_SLAB));
    public static final Block BAMBOO_DOOR = addDoor(new BlockDoor120("bamboo_door", () -> ModItems.BAMBOO_DOOR_ITEM));
    public static final Block BAMBOO_FENCE = add(new BlockFence120("bamboo_fence"));
    public static final Block BAMBOO_FENCE_GATE = add(new BlockFenceGate120("bamboo_fence_gate"));
    public static final Block BAMBOO_TRAPDOOR = add(new BlockTrapdoor120("bamboo_trapdoor"));
    public static final Block BAMBOO_PRESSURE_PLATE = add(new BlockPressurePlate120("bamboo_pressure_plate"));
    public static final Block BAMBOO_BUTTON = add(new BlockButton120("bamboo_button"));

    public static final Block SUSPICIOUS_SAND = add(new BlockSuspicious("suspicious_sand", ModSoundTypes.SUSPICIOUS_SAND, Blocks.SAND));
    public static final Block SUSPICIOUS_GRAVEL = add(new BlockSuspicious("suspicious_gravel", ModSoundTypes.SUSPICIOUS_GRAVEL, Blocks.GRAVEL));
    public static final Block DECORATED_POT = add(new BlockDecoratedPot());
    public static final Block CHISELED_BOOKSHELF = add(new BlockChiseledBookshelf());
    public static final Block SNIFFER_EGG = add(new BlockSnifferEgg());
    public static final Block TORCHFLOWER = add(new BlockPlant120("torchflower"));
    public static final Block TORCHFLOWER_CROP = addWithoutItem(new BlockTorchflowerCrop());
    public static final Block PITCHER_PLANT = add(new BlockPitcherPlant());
    public static final Block PITCHER_CROP = addWithoutItem(new BlockPitcherCrop());
    public static final Block POTTED_CHERRY_SAPLING = addWithoutItem(new BlockPotted120(CHERRY_SAPLING));
    public static final Block POTTED_TORCHFLOWER = addWithoutItem(new BlockPotted120(TORCHFLOWER));
    public static final Block PIGLIN_HEAD = add(new BlockPiglinHead.Floor());
    public static final Block PIGLIN_WALL_HEAD = addWithoutItem(new BlockPiglinHead.Wall(PIGLIN_HEAD));
    public static final Block SMITHING_TABLE = add(new BlockSmithingTable());
    public static final Block CALIBRATED_SCULK_SENSOR = add(new BlockCalibratedSculkSensor());

    public static final Block CHERRY_SIGN = add(new BlockSign120.Standing("cherry"));
    public static final Block CHERRY_WALL_SIGN = addWithoutItem(new BlockSign120.Wall("cherry", CHERRY_SIGN));
    public static final Block BAMBOO_SIGN = add(new BlockSign120.Standing("bamboo"));
    public static final Block BAMBOO_WALL_SIGN = addWithoutItem(new BlockSign120.Wall("bamboo", BAMBOO_SIGN));

    // Mangrove, crimson and warped wood come from other mods.
    public static final Block OAK_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("oak"));
    public static final Block OAK_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("oak", OAK_HANGING_SIGN));
    public static final Block SPRUCE_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("spruce"));
    public static final Block SPRUCE_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("spruce", SPRUCE_HANGING_SIGN));
    public static final Block BIRCH_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("birch"));
    public static final Block BIRCH_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("birch", BIRCH_HANGING_SIGN));
    public static final Block JUNGLE_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("jungle"));
    public static final Block JUNGLE_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("jungle", JUNGLE_HANGING_SIGN));
    public static final Block ACACIA_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("acacia"));
    public static final Block ACACIA_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("acacia", ACACIA_HANGING_SIGN));
    public static final Block DARK_OAK_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("dark_oak"));
    public static final Block DARK_OAK_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("dark_oak", DARK_OAK_HANGING_SIGN));
    public static final Block MANGROVE_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("mangrove"));
    public static final Block MANGROVE_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("mangrove", MANGROVE_HANGING_SIGN));
    public static final Block CRIMSON_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("crimson"));
    public static final Block CRIMSON_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("crimson", CRIMSON_HANGING_SIGN));
    public static final Block WARPED_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("warped"));
    public static final Block WARPED_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("warped", WARPED_HANGING_SIGN));
    public static final Block CHERRY_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("cherry"));
    public static final Block CHERRY_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("cherry", CHERRY_HANGING_SIGN));
    public static final Block BAMBOO_HANGING_SIGN = add(new BlockHangingSign120.Ceiling("bamboo"));
    public static final Block BAMBOO_WALL_HANGING_SIGN = addWithoutItem(new BlockHangingSign120.Wall("bamboo", BAMBOO_HANGING_SIGN));

    private ModBlocks() {}
    private static <T extends Block> T add(T b) { ALL_BLOCKS.add(b); return b; }

    private static <T extends Block> T addWithoutItem(T b) {
        WITHOUT_ITEM.add(b);
        return b;
    }

    private static ItemBlock itemOf(Block block) {
        if (block instanceof BlockPinkPetals) {
            return new BlockPinkPetals.Item((BlockPinkPetals) block);
        }
        if (block == PIGLIN_HEAD) {
            return new ItemPiglinHead(block, PIGLIN_WALL_HEAD);
        }
        String name = block.getRegistryName().getPath();
        for (Block other : WITHOUT_ITEM) {
            String otherName = other.getRegistryName().getPath();
            if (block instanceof BlockSign120.Standing && otherName.equals(name.replace("_sign", "_wall_sign"))) {
                return new ItemSign120(block, other);
            }
            if (block instanceof BlockHangingSign120 && otherName.equals(name.replace("_hanging", "_wall_hanging"))) {
                return new ItemHangingSign(block, other);
            }
            if (block instanceof BlockSlab120 && otherName.equals(name.replace("_slab", "_double_slab"))) {
                return new ItemSlab(block, (BlockSlab120) block, (BlockSlab120) other);
            }
        }
        return new ItemBlock(block);
    }

    private static Block addDoor(Block b) { DOOR_BLOCKS.add(b); return b; }

    /** How the blocks burn. Call it once they are registered. */
    public static void initFire() {
        for (Block block : ALL_BLOCKS) {
            String name = block.getRegistryName().getPath();
            if (block instanceof BlockBush) {
                if (block != CHERRY_SAPLING) {
                    Blocks.FIRE.setFireInfo(block, 60, 100);
                }
            } else if (block instanceof BlockPillar120) {
                Blocks.FIRE.setFireInfo(block, 5, 5);
            } else if (block == CHERRY_LEAVES) {
                Blocks.FIRE.setFireInfo(block, 30, 60);
            } else if (block == CHISELED_BOOKSHELF) {
                Blocks.FIRE.setFireInfo(block, 30, 20);
            } else if (block instanceof BlockSlab120 || block instanceof BlockStairs120 || block instanceof BlockFence120 || block instanceof BlockFenceGate120
                    || name.endsWith("_planks") || name.equals("bamboo_mosaic")) {
                Blocks.FIRE.setFireInfo(block, 5, 20);
            }
        }
        for (Block block : WITHOUT_ITEM) {
            if (block instanceof BlockBush) {
                Blocks.FIRE.setFireInfo(block, 60, 100);
            } else if (block instanceof BlockSlab120) {
                Blocks.FIRE.setFireInfo(block, 5, 20);
            }
        }
    }

    /** @return all blocks of the mod */
    public static List<Block> all() {
        List<Block> blocks = new ArrayList<>(ALL_BLOCKS);
        blocks.addAll(DOOR_BLOCKS);
        blocks.addAll(WITHOUT_ITEM);
        return blocks;
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(ALL_BLOCKS.toArray(new Block[0]));
        event.getRegistry().registerAll(DOOR_BLOCKS.toArray(new Block[0]));
        event.getRegistry().registerAll(WITHOUT_ITEM.toArray(new Block[0]));
    }

    @SubscribeEvent
    public static void registerItemBlocks(RegistryEvent.Register<Item> event) {
        for (Block b : ALL_BLOCKS) {
            ItemBlock ib = itemOf(b);
            ib.setRegistryName(b.getRegistryName());
            event.getRegistry().register(ib);
        }
    }
}
