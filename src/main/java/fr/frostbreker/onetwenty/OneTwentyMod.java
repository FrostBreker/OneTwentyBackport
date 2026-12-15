package fr.frostbreker.onetwenty;

import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.frostbackport.api.BackportTags;
import fr.frostbreker.onetwenty.block.tile.TileEntityChiseledBookshelf;
import fr.frostbreker.onetwenty.entity.EntityCamel;
import fr.frostbreker.onetwenty.gui.ModGuiHandler;
import fr.frostbreker.onetwenty.init.ModBiomes;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.worldgen.ArchaeologyWorldGen;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Biomes;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = OneTwentyMod.MOD_ID, name = "OneTwentyBackport", version = "2.0.1-1.12.2",
        acceptedMinecraftVersions = "[1.12.2]", dependencies = "required-after:frostbackport@[1.0.1,)")
public class OneTwentyMod {
    public static final String MOD_ID = "onetwenty";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static OneTwentyMod instance;

    public static final CreativeTabs TAB = new CreativeTabs("onetwenty") {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(ModBlocks.CHERRY_SAPLING);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GameRegistry.registerTileEntity(TileEntityChiseledBookshelf.class, id("chiseled_bookshelf"));
        GameRegistry.registerTileEntity(fr.frostbreker.onetwenty.block.tile.TileEntitySuspicious.class, id("suspicious_block"));
        GameRegistry.registerTileEntity(fr.frostbreker.onetwenty.block.tile.TileEntityHangingSign.class, id("hanging_sign"));
        BackportCapabilities.registerFeature("onetwenty:cherry_grove");
        BackportCapabilities.registerFeature("onetwenty:bamboo_wood");
        BackportCapabilities.registerFeature("onetwenty:archaeology");
        BackportCapabilities.registerFeature("onetwenty:chiseled_bookshelf");
        BackportCapabilities.registerFeature("onetwenty:trims");
        BackportCapabilities.registerFeature("onetwenty:camel");
        BackportCapabilities.registerFeature("onetwenty:sniffer");
        // Disabled mob features stop natural spawns (handled by FrostBackportLib)
        BackportCapabilities.bindEntity("onetwenty:camel", id("camel"));
        BackportCapabilities.bindEntity("onetwenty:sniffer", id("sniffer"));
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new ModGuiHandler());
        ModBiomes.initBiomes();
        ArchaeologyWorldGen archaeology = new ArchaeologyWorldGen();
        GameRegistry.registerWorldGenerator(archaeology, 8);
        net.minecraftforge.common.MinecraftForge.TERRAIN_GEN_BUS.register(archaeology);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(archaeology);

        for (Item tmpl : ModItems.TRIM_TEMPLATES) {
            ResourceLocation reg = tmpl.getRegistryName();
            if (reg != null) {
                String pName = reg.getPath().replace("_armor_trim_smithing_template", "");
                ArmorTrimApi.registerPattern(id(pName), () -> tmpl);
            }
        }

        EntityRegistry.addSpawn(EntityCamel.class, 6, 1, 2, EnumCreatureType.CREATURE, Biomes.DESERT, Biomes.DESERT_HILLS);
        LOGGER.info("OneTwentyBackport 2.0.1-1.12.2 initialized with FrostBackportLib!");
    }

    /**
     * OreDictionary entries must exist before Forge loads JSON recipes (start of init),
     * so FrostBackportLib's oredict_present conditions can see them.
     */
    @Mod.EventBusSubscriber(modid = MOD_ID)
    public static final class OreDictRegistration {
        private OreDictRegistration() {
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onRegisterItems(RegistryEvent.Register<Item> event) {
            OreDictionary.registerOre("plankWood", ModBlocks.CHERRY_PLANKS);
            OreDictionary.registerOre("plankWood", ModBlocks.BAMBOO_PLANKS);
            OreDictionary.registerOre("slabWood", ModBlocks.CHERRY_SLAB);
            OreDictionary.registerOre("slabWood", ModBlocks.BAMBOO_SLAB);
            OreDictionary.registerOre("slabWood", ModBlocks.BAMBOO_MOSAIC_SLAB);
            OreDictionary.registerOre("logWood", ModBlocks.CHERRY_LOG);
            OreDictionary.registerOre("logWood", ModBlocks.STRIPPED_CHERRY_LOG);
            OreDictionary.registerOre("logWood", ModBlocks.CHERRY_WOOD);
            OreDictionary.registerOre("logWood", ModBlocks.STRIPPED_CHERRY_WOOD);
            OreDictionary.registerOre("treeLeaves", ModBlocks.CHERRY_LEAVES);
            OreDictionary.registerOre("treeSapling", ModBlocks.CHERRY_SAPLING);

            for (Item sherd : ModItems.POTTERY_SHERDS) {
                OreDictionary.registerOre(BackportTags.POTTERY_SHERDS, sherd);
            }
            for (Item tmpl : ModItems.TRIM_TEMPLATES) {
                OreDictionary.registerOre(BackportTags.ARMOR_TRIM_TEMPLATES, tmpl);
            }
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        if (event.getSide() == Side.CLIENT) {
            fr.frostbreker.onetwenty.client.ClientSetup.registerArmorTrimLayers();
        }
        // Cross-mod synergy with NetherUpdate: register Crimson & Warped Hanging Sign recipes automatically!
        Item chain = Item.getByNameOrId("netherite:chain");
        Item chainOrIron = chain != null ? chain : net.minecraft.init.Items.IRON_INGOT;
        Item crimsonStem = Item.getByNameOrId("netherite:stripped_crimson_stem");
        if (crimsonStem != null) {
            GameRegistry.addShapedRecipe(id("crimson_hanging_sign_synergy"), null,
                    new ItemStack(ModBlocks.CRIMSON_HANGING_SIGN, 6),
                    "C C", "LLL", "LLL", 'C', chainOrIron, 'L', crimsonStem);
        }
        Item warpedStem = Item.getByNameOrId("netherite:stripped_warped_stem");
        if (warpedStem != null) {
            GameRegistry.addShapedRecipe(id("warped_hanging_sign_synergy"), null,
                    new ItemStack(ModBlocks.WARPED_HANGING_SIGN, 6),
                    "C C", "LLL", "LLL", 'C', chainOrIron, 'L', warpedStem);
        }
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
