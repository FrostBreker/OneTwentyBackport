package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.item.ItemBoat120;
import fr.frostbreker.onetwenty.item.ItemBrush;
import fr.frostbreker.onetwenty.item.ItemRecord120;
import fr.frostbreker.onetwenty.item.ItemSeeds120;
import fr.frostbreker.onetwenty.item.ItemSimple120;
import fr.frostbreker.onetwenty.item.ItemSmithingTemplate;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDoor;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModItems {
    public static final List<Item> ALL_ITEMS = new ArrayList<>();
    public static final List<Item> POTTERY_SHERDS = new ArrayList<>();
    public static final List<Item> TRIM_TEMPLATES = new ArrayList<>();

    public static final Item BRUSH = add(new ItemBrush());
    public static final Item TORCHFLOWER_SEEDS = add(new ItemSeeds120("torchflower_seeds", ModBlocks.TORCHFLOWER_CROP));
    public static final Item PITCHER_POD = add(new ItemSeeds120("pitcher_pod", ModBlocks.PITCHER_CROP));
    public static final Item NETHERITE_UPGRADE_TEMPLATE = add(new ItemSmithingTemplate("netherite_upgrade_smithing_template", "upgrade.onetwenty.netherite_upgrade", "netherite_upgrade"));
    public static final Item MUSIC_DISC_RELIC = add(new ItemRecord120("music_disc_relic", ModSounds.MUSIC_DISC_RELIC));
    public static final Item CHERRY_BOAT = add(new ItemBoat120("cherry_boat", false, false));
    public static final Item CHERRY_CHEST_BOAT = add(new ItemBoat120("cherry_chest_boat", false, true));
    public static final Item BAMBOO_RAFT = add(new ItemBoat120("bamboo_raft", true, false));
    public static final Item BAMBOO_CHEST_RAFT = add(new ItemBoat120("bamboo_chest_raft", true, true));
    public static final Item CHERRY_DOOR_ITEM = add(new ItemDoor(ModBlocks.CHERRY_DOOR) {{ setRegistryName(OneTwentyMod.id("cherry_door")); setTranslationKey(OneTwentyMod.MOD_ID + ".cherry_door"); setCreativeTab(OneTwentyMod.TAB); }});
    public static final Item BAMBOO_DOOR_ITEM = add(new ItemDoor(ModBlocks.BAMBOO_DOOR) {{ setRegistryName(OneTwentyMod.id("bamboo_door")); setTranslationKey(OneTwentyMod.MOD_ID + ".bamboo_door"); setCreativeTab(OneTwentyMod.TAB); }});

    public static final Item ANGLER_POTTERY_SHERD = addSherd("angler_pottery_sherd");
    public static final Item ARCHER_POTTERY_SHERD = addSherd("archer_pottery_sherd");
    public static final Item ARMS_UP_POTTERY_SHERD = addSherd("arms_up_pottery_sherd");
    public static final Item BLADE_POTTERY_SHERD = addSherd("blade_pottery_sherd");
    public static final Item BREWER_POTTERY_SHERD = addSherd("brewer_pottery_sherd");
    public static final Item BURN_POTTERY_SHERD = addSherd("burn_pottery_sherd");
    public static final Item DANGER_POTTERY_SHERD = addSherd("danger_pottery_sherd");
    public static final Item EXPLORER_POTTERY_SHERD = addSherd("explorer_pottery_sherd");
    public static final Item FRIEND_POTTERY_SHERD = addSherd("friend_pottery_sherd");
    public static final Item HEART_POTTERY_SHERD = addSherd("heart_pottery_sherd");
    public static final Item HEARTBREAK_POTTERY_SHERD = addSherd("heartbreak_pottery_sherd");
    public static final Item HOWL_POTTERY_SHERD = addSherd("howl_pottery_sherd");
    public static final Item MINER_POTTERY_SHERD = addSherd("miner_pottery_sherd");
    public static final Item MOURNER_POTTERY_SHERD = addSherd("mourner_pottery_sherd");
    public static final Item PLENTY_POTTERY_SHERD = addSherd("plenty_pottery_sherd");
    public static final Item PRIZE_POTTERY_SHERD = addSherd("prize_pottery_sherd");
    public static final Item SHEAF_POTTERY_SHERD = addSherd("sheaf_pottery_sherd");
    public static final Item SHELTER_POTTERY_SHERD = addSherd("shelter_pottery_sherd");
    public static final Item SKULL_POTTERY_SHERD = addSherd("skull_pottery_sherd");
    public static final Item SNORT_POTTERY_SHERD = addSherd("snort_pottery_sherd");

    public static final Item COAST_TRIM = addTrim("coast_armor_trim_smithing_template");
    public static final Item DUNE_TRIM = addTrim("dune_armor_trim_smithing_template");
    public static final Item EYE_TRIM = addTrim("eye_armor_trim_smithing_template");
    public static final Item HOST_TRIM = addTrim("host_armor_trim_smithing_template");
    public static final Item RAISER_TRIM = addTrim("raiser_armor_trim_smithing_template");
    public static final Item RIB_TRIM = addTrim("rib_armor_trim_smithing_template");
    public static final Item SENTRY_TRIM = addTrim("sentry_armor_trim_smithing_template");
    public static final Item SHAPER_TRIM = addTrim("shaper_armor_trim_smithing_template");
    public static final Item SILENCE_TRIM = addTrim("silence_armor_trim_smithing_template");
    public static final Item SNOUT_TRIM = addTrim("snout_armor_trim_smithing_template");
    public static final Item SPIRE_TRIM = addTrim("spire_armor_trim_smithing_template");
    public static final Item TIDE_TRIM = addTrim("tide_armor_trim_smithing_template");
    public static final Item VEX_TRIM = addTrim("vex_armor_trim_smithing_template");
    public static final Item WARD_TRIM = addTrim("ward_armor_trim_smithing_template");
    public static final Item WAYFINDER_TRIM = addTrim("wayfinder_armor_trim_smithing_template");
    public static final Item WILD_TRIM = addTrim("wild_armor_trim_smithing_template");

    private ModItems() {}

    private static Item add(Item i) { ALL_ITEMS.add(i); return i; }
    private static Item addSherd(String name) { Item i = add(new ItemSimple120(name)); POTTERY_SHERDS.add(i); return i; }
    private static Item addTrim(String name) { Item i = add(new ItemSmithingTemplate(name, "trim_pattern.onetwenty." + name.replace("_armor_trim_smithing_template", ""), "armor_trim")); TRIM_TEMPLATES.add(i); return i; }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(ALL_ITEMS.toArray(new Item[0]));
    }
}
