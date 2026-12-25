package fr.frostbreker.onetwenty;

import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.frostbackport.api.BackportTags;
import fr.frostbreker.onetwenty.block.tile.TileEntityChiseledBookshelf;
import fr.frostbreker.onetwenty.command.DamageCommand;
import fr.frostbreker.onetwenty.command.FillBiomeCommand;
import fr.frostbreker.onetwenty.command.RideCommand;
import fr.frostbreker.onetwenty.entity.EntitySniffer;
import fr.frostbreker.onetwenty.gui.ModGuiHandler;
import fr.frostbreker.onetwenty.init.ModBiomes;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import fr.frostbreker.onetwenty.sculk.Frequencies;
import fr.frostbreker.onetwenty.sculk.TileEntityCalibratedSculkSensor;
import fr.frostbreker.onetwenty.worldgen.ArchaeologyWorldGen;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootTableList;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = OneTwentyMod.MOD_ID, name = "OneTwentyBackport", version = "2.1.0-1.12.2",
        acceptedMinecraftVersions = "[1.12.2]", dependencies = "required-after:frostbackport@[1.0.2,)")
public class OneTwentyMod {
    public static final String MOD_ID = "onetwenty";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @SidedProxy(clientSide = "fr.frostbreker.onetwenty.client.ClientProxy", serverSide = "fr.frostbreker.onetwenty.CommonProxy")
    public static CommonProxy proxy;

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
        GameRegistry.registerTileEntity(fr.frostbreker.onetwenty.block.tile.TileEntitySign120.class, id("sign"));
        GameRegistry.registerTileEntity(fr.frostbreker.onetwenty.block.tile.TileEntityPiglinHead.class, id("piglin_head"));
        GameRegistry.registerTileEntity(fr.frostbreker.onetwenty.block.tile.TileEntityDecoratedPot.class, id("decorated_pot"));
        GameRegistry.registerTileEntity(TileEntityCalibratedSculkSensor.class, id("calibrated_sculk_sensor"));
        fr.frostbreker.onetwenty.sign.SignSides.register();
        fr.frostbreker.onetwenty.sign.SignNetwork.register();
        fr.frostbreker.onetwenty.entity.ChestBoatNetwork.register();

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
        LootTableList.register(EntitySniffer.DIGGING_LOOT);
        Frequencies.apply();
        ModSoundTypes.changeNetherWood();
        ModBiomes.initBiomes();
        ModBlocks.initFire();
        fr.frostbreker.onetwenty.rule.WorldRules.init();
        fr.frostbreker.onetwenty.event.PlantEvents.feedBirds();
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

        LOGGER.info("OneTwentyBackport 2.1.0-1.12.2 initialized with FrostBackportLib!");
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
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new DamageCommand());
        event.registerServerCommand(new RideCommand());
        event.registerServerCommand(new FillBiomeCommand());
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit();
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
