package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.objects.blocks.ModFlammableRotatedPillarBlock;
import fr.frostbreker.onetwenty.objects.blocks.ModWoodTypes;
import fr.frostbreker.onetwenty.objects.blocks.custom.CalibratedSculkSensorBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.CherryLeavesBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.DecoratedPotBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.PiglinHeadBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.PiglinWallHeadBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.PinkPetalsBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.PitcherCropBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.SnifferEggBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.SuspiciousBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.TorchflowerCropBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.chiseledbookshelf.ChiseledBookShelfBlock2;
import fr.frostbreker.onetwenty.objects.blocks.custom.signs.ModCeilingHangingSignBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.signs.ModStandingSignBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.signs.ModWallHangingSignBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.signs.ModWallSignBlock;
import fr.frostbreker.onetwenty.world.tree.CherryTreeGrower;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

import static net.minecraft.world.level.block.Blocks.BAMBOO;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, OneTwentyMod.MOD_ID);

    public static final RegistryObject<Block> CHISELED_BOOKSHELF = registerBlock("chiseled_bookshelf", () -> new ChiseledBookShelfBlock2(
            BlockBehaviour.Properties.of(Material.WOOD).strength(1.5F).sound(ModSoundTypes.CHISELED_BOOKSHELF)), OneTwentyMod.TAB);

    //Bamboo
    public static final RegistryObject<Block> BAMBOO_BLOCK = registerBlock("bamboo_block", () -> new ModFlammableRotatedPillarBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_LOG).sound(ModSoundTypes.BAMBOO_WOOD)), OneTwentyMod.TAB);
    public static final RegistryObject<Block> STRIPPED_BAMBOO_BLOCK = registerBlock("stripped_bamboo_block", () -> new ModFlammableRotatedPillarBlock(
            BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_LOG).sound(ModSoundTypes.BAMBOO_WOOD)), OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_PLANKS = registerBlock("bamboo_planks", () -> new Block(
            BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).sound(ModSoundTypes.BAMBOO_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_SLAB = registerBlock("bamboo_slab", () -> new SlabBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_SLAB).sound(ModSoundTypes.BAMBOO_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_STAIRS = registerBlock("bamboo_stairs", () -> new StairBlock(
            () -> BAMBOO_PLANKS.get().defaultBlockState(),
            BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS).sound(ModSoundTypes.BAMBOO_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_FENCE = registerBlock("bamboo_fence", () -> new FenceBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_FENCE).sound(ModSoundTypes.BAMBOO_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_FENCE_GATE = registerBlock("bamboo_fence_gate", () -> new FenceGateBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_FENCE_GATE).sound(ModSoundTypes.BAMBOO_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);
    public static final RegistryObject<Block> BAMBOO_DOOR = registerBlock("bamboo_door", () -> new DoorBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_DOOR).sound(ModSoundTypes.BAMBOO_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }

    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_TRAPDOOR = registerBlock("bamboo_trapdoor", () -> new TrapDoorBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_TRAPDOOR).sound(ModSoundTypes.BAMBOO_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);


    public static final RegistryObject<Block> BAMBOO_PRESSURE_PLATE = registerBlock("bamboo_pressure_plate", () -> new PressurePlateBlock(
            PressurePlateBlock.Sensitivity.EVERYTHING,
            BlockBehaviour.Properties.of(Material.WOOD, BAMBOO_PLANKS.get().defaultMaterialColor())
                    .noCollission().strength(0.5F).sound(ModSoundTypes.BAMBOO_WOOD)), OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_BUTTON = registerBlock("bamboo_button", () -> new ButtonBlock(
            true,
            BlockBehaviour.Properties.of(Material.DECORATION)
                    .noCollission().strength(0.5F).sound(ModSoundTypes.BAMBOO_WOOD)) {
        @Override
        protected SoundEvent getSound(boolean isOn) {
            return isOn ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
        }
    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_MOSAIC = registerBlock("bamboo_mosaic", () -> new Block(
            BlockBehaviour.Properties.of(Material.WOOD, MaterialColor.COLOR_YELLOW)
                    .strength(2.0F, 3.0F).sound(ModSoundTypes.BAMBOO_WOOD)
                    ), OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_MOSAIC_STAIRS = registerBlock("bamboo_mosaic_stairs", () -> new StairBlock(
            () -> BAMBOO_MOSAIC.get().defaultBlockState(),
            BlockBehaviour.Properties.copy(BAMBOO_MOSAIC.get())), OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_MOSAIC_SLAB = registerBlock("bamboo_mosaic_slab", () -> new SlabBlock(
            BlockBehaviour.Properties.of(Material.WOOD, MaterialColor.COLOR_YELLOW)
                    .strength(2.0F, 3.0F).sound(ModSoundTypes.BAMBOO_WOOD)
                    ), OneTwentyMod.TAB);

    public static final RegistryObject<Block> BAMBOO_SAPLING = registerBlockWithoutBlockItem("bamboo_sapling", () -> new BambooSaplingBlock(
            BlockBehaviour.Properties.of(Material.BAMBOO_SAPLING)
                    .randomTicks().instabreak().noCollission()
                    .strength(1.0F).sound(SoundType.BAMBOO_SAPLING)
                    .offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final RegistryObject<Block> POTTED_BAMBOO = registerBlockWithoutBlockItem("potted_bamboo", () -> new FlowerPotBlock(
            BAMBOO,
            BlockBehaviour.Properties.of(Material.DECORATION).
                    instabreak().
                    noOcclusion()
    ));

    //Cherry

    public static final RegistryObject<Block> CHERRY_LOG = registerBlock("cherry_log", () -> new ModFlammableRotatedPillarBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_LOG).sound(ModSoundTypes.CHERRY_WOOD)), OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_WOOD = registerBlock("cherry_wood", () -> new ModFlammableRotatedPillarBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_WOOD).sound(ModSoundTypes.CHERRY_WOOD)), OneTwentyMod.TAB);
    public static final RegistryObject<Block> STRIPPED_CHERRY_LOG = registerBlock("stripped_cherry_log", () -> new ModFlammableRotatedPillarBlock(
            BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_LOG).sound(ModSoundTypes.CHERRY_WOOD)), OneTwentyMod.TAB);

    public static final RegistryObject<Block> STRIPPED_CHERRY_WOOD = registerBlock("stripped_cherry_wood", () -> new ModFlammableRotatedPillarBlock(
            BlockBehaviour.Properties.copy(Blocks.STRIPPED_OAK_WOOD).sound(ModSoundTypes.CHERRY_WOOD)), OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_LEAVES = registerBlock("cherry_leaves", () -> new CherryLeavesBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_LEAVES).sound(ModSoundTypes.CHERRY_LEAVES)), OneTwentyMod.TAB);

    public static final RegistryObject<Block> PINK_PETALS = registerBlock("pink_petals", () -> new PinkPetalsBlock(
            BlockBehaviour.Properties.of(Material.PLANT)
                    .noCollission()
                    .instabreak()
                    .sound(ModSoundTypes.PINK_PETALS)), OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_PLANKS = registerBlock("cherry_planks", () -> new Block(
            BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).sound(ModSoundTypes.CHERRY_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }

    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_SLAB = registerBlock("cherry_slab", () -> new SlabBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_SLAB).sound(ModSoundTypes.CHERRY_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_STAIRS = registerBlock("cherry_stairs", () -> new StairBlock(
            () -> CHERRY_PLANKS.get().defaultBlockState(),
            BlockBehaviour.Properties.copy(Blocks.OAK_STAIRS).sound(ModSoundTypes.CHERRY_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_FENCE = registerBlock("cherry_fence", () -> new FenceBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_FENCE).sound(ModSoundTypes.CHERRY_WOOD)) {
        @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_FENCE_GATE = registerBlock("cherry_fence_gate", () -> new FenceGateBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_FENCE_GATE).sound(ModSoundTypes.CHERRY_WOOD)) {
       @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);
    public static final RegistryObject<Block> CHERRY_DOOR = registerBlock("cherry_door", () -> new DoorBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_DOOR).sound(ModSoundTypes.CHERRY_WOOD)) {
       @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }

    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_TRAPDOOR = registerBlock("cherry_trapdoor", () -> new TrapDoorBlock(
            BlockBehaviour.Properties.copy(Blocks.OAK_TRAPDOOR).sound(ModSoundTypes.CHERRY_WOOD)) {
       @Override
        public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return true;
        }

        @Override
        public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 5;
        }

        @Override
        public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
            return 20;
        }
    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_PRESSURE_PLATE = registerBlock("cherry_pressure_plate", () -> new PressurePlateBlock(
            PressurePlateBlock.Sensitivity.EVERYTHING,
            BlockBehaviour.Properties.of(Material.WOOD, CHERRY_PLANKS.get().defaultMaterialColor())
                    .noCollission().strength(0.5F).sound(ModSoundTypes.CHERRY_WOOD)
    ), OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_BUTTON = registerBlock("cherry_button", () -> new ButtonBlock(
            true,
            BlockBehaviour.Properties.of(Material.DECORATION)
                    .noCollission().strength(0.5F)
                    .sound(ModSoundTypes.CHERRY_WOOD)) {
        @Override
        protected SoundEvent getSound(boolean isOn) {
            return isOn ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
        }
    }, OneTwentyMod.TAB);

    public static final RegistryObject<Block> CHERRY_SAPLING = registerBlock("cherry_sapling", () -> new SaplingBlock(
            new CherryTreeGrower(),
            BlockBehaviour.Properties.copy(Blocks.OAK_SAPLING)
                    .randomTicks().instabreak().noCollission()
                    .sound(ModSoundTypes.CHERRY_SAPLING)
                    .offsetType(BlockBehaviour.OffsetType.XZ)), OneTwentyMod.TAB);

    public static final RegistryObject<Block> POTTED_CHERRY = registerBlockWithoutBlockItem("potted_cherry", () -> new FlowerPotBlock(
            () -> (FlowerPotBlock) Blocks.FLOWER_POT,
            CHERRY_SAPLING,
            BlockBehaviour.Properties.of(Material.DECORATION)
                    .instabreak()
                    .noOcclusion()
    ));


    //Signs and Hanging Signs

    //Signs
    public static final RegistryObject<Block> BAMBOO_WALL_SIGN = registerBlockWithoutBlockItem("bamboo_wall_sign",
            () -> new ModWallSignBlock(BlockBehaviour.Properties.copy(Blocks.OAK_WALL_SIGN).sound(ModSoundTypes.BAMBOO_WOOD), ModWoodTypes.BAMBOO));

    public static final RegistryObject<Block> BAMBOO_SIGN = registerBlockWithoutBlockItem("bamboo_sign",
            () -> new ModStandingSignBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SIGN).sound(ModSoundTypes.BAMBOO_WOOD), ModWoodTypes.BAMBOO));

    public static final RegistryObject<Block> CHERRY_WALL_SIGN = registerBlockWithoutBlockItem("cherry_wall_sign",
            () -> new ModWallSignBlock(BlockBehaviour.Properties.copy(Blocks.OAK_WALL_SIGN).sound(ModSoundTypes.CHERRY_WOOD), ModWoodTypes.CHERRY));

    public static final RegistryObject<Block> CHERRY_SIGN = registerBlockWithoutBlockItem("cherry_sign",
            () -> new ModStandingSignBlock(BlockBehaviour.Properties.copy(Blocks.OAK_SIGN).sound(ModSoundTypes.CHERRY_WOOD), ModWoodTypes.CHERRY));

    //Hanging Signs (all 11 Minecraft 1.20 wood types)
    public static final RegistryObject<Block> OAK_HANGING_SIGN = registerCeilingHangingSign("oak_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.OAK);
    public static final RegistryObject<Block> OAK_WALL_HANGING_SIGN = registerWallHangingSign("oak_wall_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.OAK);
    public static final RegistryObject<Block> SPRUCE_HANGING_SIGN = registerCeilingHangingSign("spruce_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.SPRUCE);
    public static final RegistryObject<Block> SPRUCE_WALL_HANGING_SIGN = registerWallHangingSign("spruce_wall_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.SPRUCE);
    public static final RegistryObject<Block> BIRCH_HANGING_SIGN = registerCeilingHangingSign("birch_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.BIRCH);
    public static final RegistryObject<Block> BIRCH_WALL_HANGING_SIGN = registerWallHangingSign("birch_wall_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.BIRCH);
    public static final RegistryObject<Block> JUNGLE_HANGING_SIGN = registerCeilingHangingSign("jungle_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.JUNGLE);
    public static final RegistryObject<Block> JUNGLE_WALL_HANGING_SIGN = registerWallHangingSign("jungle_wall_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.JUNGLE);
    public static final RegistryObject<Block> ACACIA_HANGING_SIGN = registerCeilingHangingSign("acacia_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.ACACIA);
    public static final RegistryObject<Block> ACACIA_WALL_HANGING_SIGN = registerWallHangingSign("acacia_wall_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.ACACIA);
    public static final RegistryObject<Block> DARK_OAK_HANGING_SIGN = registerCeilingHangingSign("dark_oak_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.DARK_OAK);
    public static final RegistryObject<Block> DARK_OAK_WALL_HANGING_SIGN = registerWallHangingSign("dark_oak_wall_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.DARK_OAK);
    public static final RegistryObject<Block> MANGROVE_HANGING_SIGN = registerCeilingHangingSign("mangrove_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.MANGROVE);
    public static final RegistryObject<Block> MANGROVE_WALL_HANGING_SIGN = registerWallHangingSign("mangrove_wall_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.MANGROVE);
    public static final RegistryObject<Block> CRIMSON_HANGING_SIGN = registerCeilingHangingSign("crimson_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.CRIMSON);
    public static final RegistryObject<Block> CRIMSON_WALL_HANGING_SIGN = registerWallHangingSign("crimson_wall_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.CRIMSON);
    public static final RegistryObject<Block> WARPED_HANGING_SIGN = registerCeilingHangingSign("warped_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.WARPED);
    public static final RegistryObject<Block> WARPED_WALL_HANGING_SIGN = registerWallHangingSign("warped_wall_hanging_sign", net.minecraft.world.level.block.state.properties.WoodType.WARPED);
    public static final RegistryObject<Block> BAMBOO_HANGING_SIGN = registerCeilingHangingSign("bamboo_hanging_sign", ModWoodTypes.BAMBOO);
    public static final RegistryObject<Block> BAMBOO_WALL_HANGING_SIGN = registerWallHangingSign("bamboo_wall_hanging_sign", ModWoodTypes.BAMBOO);
    public static final RegistryObject<Block> CHERRY_HANGING_SIGN = registerCeilingHangingSign("cherry_hanging_sign", ModWoodTypes.CHERRY);
    public static final RegistryObject<Block> CHERRY_WALL_HANGING_SIGN = registerWallHangingSign("cherry_wall_hanging_sign", ModWoodTypes.CHERRY);

    //Archaeology & 1.20 Blocks
    public static final RegistryObject<Block> SUSPICIOUS_SAND = registerBlock("suspicious_sand", () -> new SuspiciousBlock(
            Blocks.SAND,
            BlockBehaviour.Properties.copy(Blocks.SAND).strength(0.25F).sound(ModSoundTypes.SUSPICIOUS_SAND),
            ModSounds.BRUSH_SAND, ModSounds.BRUSH_SAND_COMPLETED
    ), OneTwentyMod.TAB);

    public static final RegistryObject<Block> SUSPICIOUS_GRAVEL = registerBlock("suspicious_gravel", () -> new SuspiciousBlock(
            Blocks.GRAVEL,
            BlockBehaviour.Properties.copy(Blocks.GRAVEL).strength(0.25F).sound(ModSoundTypes.SUSPICIOUS_GRAVEL),
            ModSounds.BRUSH_GRAVEL, ModSounds.BRUSH_GRAVEL_COMPLETED
    ), OneTwentyMod.TAB);

    public static final RegistryObject<Block> DECORATED_POT = registerBlock("decorated_pot", () -> new DecoratedPotBlock(
            BlockBehaviour.Properties.of(Material.DECORATION)
                    .instabreak()
                    .noOcclusion()
                    .sound(ModSoundTypes.DECORATED_POT)
    ), OneTwentyMod.TAB);

    public static final RegistryObject<Block> CALIBRATED_SCULK_SENSOR = registerBlock("calibrated_sculk_sensor", () -> new CalibratedSculkSensorBlock(
            BlockBehaviour.Properties.copy(Blocks.SCULK_SENSOR)
    ), OneTwentyMod.TAB);

    public static final RegistryObject<Block> PIGLIN_HEAD = registerBlockWithoutBlockItem("piglin_head", () -> new PiglinHeadBlock(
            BlockBehaviour.Properties.of(Material.DECORATION).strength(1.0F).noOcclusion()
    ));

    public static final RegistryObject<Block> PIGLIN_WALL_HEAD = registerBlockWithoutBlockItem("piglin_wall_head", () -> new PiglinWallHeadBlock(
            BlockBehaviour.Properties.of(Material.DECORATION).strength(1.0F).noOcclusion()
    ));

    //Sniffer Egg & Ancient Plants
    public static final RegistryObject<Block> SNIFFER_EGG = registerBlock("sniffer_egg", () -> new SnifferEggBlock(
            BlockBehaviour.Properties.of(Material.EGG)
                    .strength(0.5F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
    ), OneTwentyMod.TAB);

    public static final RegistryObject<Block> TORCHFLOWER = registerBlock("torchflower", () -> new FlowerBlock(
            () -> net.minecraft.world.effect.MobEffects.NIGHT_VISION, 5,
            BlockBehaviour.Properties.copy(Blocks.DANDELION)
    ), OneTwentyMod.TAB);

    public static final RegistryObject<Block> POTTED_TORCHFLOWER = registerBlockWithoutBlockItem("potted_torchflower", () -> new FlowerPotBlock(
            () -> (FlowerPotBlock) Blocks.FLOWER_POT,
            TORCHFLOWER,
            BlockBehaviour.Properties.of(Material.DECORATION).instabreak().noOcclusion()
    ));

    public static final RegistryObject<Block> TORCHFLOWER_CROP = registerBlockWithoutBlockItem("torchflower_crop", () -> new TorchflowerCropBlock(
            BlockBehaviour.Properties.copy(Blocks.WHEAT)
    ));

    public static final RegistryObject<Block> PITCHER_PLANT = registerBlock("pitcher_plant", () -> new DoublePlantBlock(
            BlockBehaviour.Properties.copy(Blocks.SUNFLOWER)
    ), OneTwentyMod.TAB);

    public static final RegistryObject<Block> PITCHER_CROP = registerBlockWithoutBlockItem("pitcher_crop", () -> new PitcherCropBlock(
            BlockBehaviour.Properties.copy(Blocks.WHEAT)
    ));

    private static SoundType hangingSignSound(String name) {
        return name.startsWith("cherry") ? ModSoundTypes.CHERRY_WOOD_HANGING_SIGN
                : name.startsWith("bamboo") ? ModSoundTypes.BAMBOO_WOOD_HANGING_SIGN
                : name.startsWith("crimson") || name.startsWith("warped") ? ModSoundTypes.NETHER_WOOD_HANGING_SIGN
                : ModSoundTypes.HANGING_SIGN;
    }

    private static RegistryObject<Block> registerCeilingHangingSign(String name, net.minecraft.world.level.block.state.properties.WoodType woodType) {
        return registerBlockWithoutBlockItem(name, () -> new ModCeilingHangingSignBlock(
                BlockBehaviour.Properties.copy(Blocks.OAK_SIGN).noCollission().strength(1.0F).sound(hangingSignSound(name)), woodType));
    }

    private static RegistryObject<Block> registerWallHangingSign(String name, net.minecraft.world.level.block.state.properties.WoodType woodType) {
        return registerBlockWithoutBlockItem(name, () -> new ModWallHangingSignBlock(
                BlockBehaviour.Properties.copy(Blocks.OAK_WALL_SIGN).strength(1.0F).sound(hangingSignSound(name)), woodType));
    }




    private static <T extends Block> RegistryObject<T> registerBlockWithoutBlockItem(String name, Supplier<T> block) {
        return BLOCKS.register(name, block);
    }

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block, CreativeModeTab tab) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn, tab);
        return toReturn;
    }

    private static <T extends Block> RegistryObject<Item> registerBlockItem(String name, RegistryObject<T> block, CreativeModeTab tab) {
        return ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().tab(tab)));
    }
    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
