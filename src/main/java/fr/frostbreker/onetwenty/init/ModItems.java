package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import fr.frostbreker.onetwenty.entity.custom.ModBoatEntity;
import fr.frostbreker.onetwenty.objects.items.BrushItem;
import fr.frostbreker.onetwenty.objects.items.ModBoatItem;
import fr.frostbreker.onetwenty.objects.items.ModHangingSignItem;
import fr.frostbreker.onetwenty.objects.items.SmithingTemplateItem;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobEntity;
import net.minecraft.item.BlockNamedItem;
import net.minecraft.item.Item;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.item.Rarity;
import net.minecraft.item.SignItem;
import net.minecraft.item.WallOrFloorItem;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ModItems {
   public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Reference.MODID);

   public static final RegistryObject<Item> NETHERITE_UPGRADE_SMITHING_TEMPLATE = ITEMS.register("netherite_upgrade_smithing_template",
           SmithingTemplateItem::createNetheriteUpgradeTemplate);
   public static final RegistryObject<Item> DUNE_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("dune_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("dune"));
   public static final RegistryObject<Item> COAST_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("coast_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("coast"));
   public static final RegistryObject<Item> EYE_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("eye_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("eye"));
   public static final RegistryObject<Item> RIB_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("rib_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("rib"));
   public static final RegistryObject<Item> SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("sentry_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("sentry"));
   public static final RegistryObject<Item> SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("snout_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("snout"));
   public static final RegistryObject<Item> SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("spire_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("spire"));
   public static final RegistryObject<Item> TIDE_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("tide_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("tide"));
   public static final RegistryObject<Item> VEX_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("vex_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("vex"));
   public static final RegistryObject<Item> WARD_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("ward_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("ward"));
   public static final RegistryObject<Item> WILD_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("wild_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("wild"));
   public static final RegistryObject<Item> WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("wayfinder_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("wayfinder"));
   public static final RegistryObject<Item> RAISER_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("raiser_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("raiser"));
   public static final RegistryObject<Item> SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("shaper_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("shaper"));
   public static final RegistryObject<Item> HOST_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("host_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("host"));
   public static final RegistryObject<Item> SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE = ITEMS.register("silence_armor_trim_smithing_template",
           () -> SmithingTemplateItem.createArmorTrimTemplate("silence"));


   //Signs and Hanging Signs

   //Signs
   public static final RegistryObject<Item> CHERRY_SIGN = ITEMS.register("cherry_sign",
           () -> new SignItem(new Item.Properties().stacksTo(16).tab(OneTwentyMod.TAB),
                   ModBlocks.CHERRY_SIGN.get(), ModBlocks.CHERRY_WALL_SIGN.get()));

   public static final RegistryObject<Item> BAMBOO_SIGN = ITEMS.register("bamboo_sign",
           () -> new SignItem(new Item.Properties().stacksTo(16).tab(OneTwentyMod.TAB),
                   ModBlocks.BAMBOO_SIGN.get(), ModBlocks.BAMBOO_WALL_SIGN.get()));

   //Boats and Rafts
   public static final RegistryObject<Item> CHERRY_BOAT = ITEMS.register("cherry_boat",
           () -> new ModBoatItem(false, ModBoatEntity.Type.CHERRY,
                   new Item.Properties().stacksTo(1).tab(OneTwentyMod.TAB)));

   public static final RegistryObject<Item> BAMBOO_RAFT = ITEMS.register("bamboo_raft",
           () -> new ModBoatItem(false, ModBoatEntity.Type.BAMBOO,
                   new Item.Properties().stacksTo(1).tab(OneTwentyMod.TAB)));

   public static final RegistryObject<Item> CHERRY_CHEST_BOAT = ITEMS.register("cherry_chest_boat",
           () -> new ModBoatItem(true, ModBoatEntity.Type.CHERRY,
                   new Item.Properties().stacksTo(1).tab(OneTwentyMod.TAB)));

   public static final RegistryObject<Item> BAMBOO_CHEST_RAFT = ITEMS.register("bamboo_chest_raft",
           () -> new ModBoatItem(true, ModBoatEntity.Type.BAMBOO,
                   new Item.Properties().stacksTo(1).tab(OneTwentyMod.TAB)));

   //Hanging Signs
   public static final RegistryObject<Item> OAK_HANGING_SIGN = registerHangingSignItem("oak_hanging_sign", ModBlocks.OAK_HANGING_SIGN, ModBlocks.OAK_WALL_HANGING_SIGN);
   public static final RegistryObject<Item> SPRUCE_HANGING_SIGN = registerHangingSignItem("spruce_hanging_sign", ModBlocks.SPRUCE_HANGING_SIGN, ModBlocks.SPRUCE_WALL_HANGING_SIGN);
   public static final RegistryObject<Item> BIRCH_HANGING_SIGN = registerHangingSignItem("birch_hanging_sign", ModBlocks.BIRCH_HANGING_SIGN, ModBlocks.BIRCH_WALL_HANGING_SIGN);
   public static final RegistryObject<Item> JUNGLE_HANGING_SIGN = registerHangingSignItem("jungle_hanging_sign", ModBlocks.JUNGLE_HANGING_SIGN, ModBlocks.JUNGLE_WALL_HANGING_SIGN);
   public static final RegistryObject<Item> ACACIA_HANGING_SIGN = registerHangingSignItem("acacia_hanging_sign", ModBlocks.ACACIA_HANGING_SIGN, ModBlocks.ACACIA_WALL_HANGING_SIGN);
   public static final RegistryObject<Item> DARK_OAK_HANGING_SIGN = registerHangingSignItem("dark_oak_hanging_sign", ModBlocks.DARK_OAK_HANGING_SIGN, ModBlocks.DARK_OAK_WALL_HANGING_SIGN);
   public static final RegistryObject<Item> MANGROVE_HANGING_SIGN = registerHangingSignItem("mangrove_hanging_sign", ModBlocks.MANGROVE_HANGING_SIGN, ModBlocks.MANGROVE_WALL_HANGING_SIGN);
   public static final RegistryObject<Item> CRIMSON_HANGING_SIGN = registerHangingSignItem("crimson_hanging_sign", ModBlocks.CRIMSON_HANGING_SIGN, ModBlocks.CRIMSON_WALL_HANGING_SIGN);
   public static final RegistryObject<Item> WARPED_HANGING_SIGN = registerHangingSignItem("warped_hanging_sign", ModBlocks.WARPED_HANGING_SIGN, ModBlocks.WARPED_WALL_HANGING_SIGN);
   public static final RegistryObject<Item> BAMBOO_HANGING_SIGN = registerHangingSignItem("bamboo_hanging_sign", ModBlocks.BAMBOO_HANGING_SIGN, ModBlocks.BAMBOO_WALL_HANGING_SIGN);
   public static final RegistryObject<Item> CHERRY_HANGING_SIGN = registerHangingSignItem("cherry_hanging_sign", ModBlocks.CHERRY_HANGING_SIGN, ModBlocks.CHERRY_WALL_HANGING_SIGN);

   //Archaeology, Piglin Head & Music Disc
   public static final RegistryObject<Item> BRUSH = ITEMS.register("brush",
           () -> new BrushItem(new Item.Properties().durability(64).tab(OneTwentyMod.TAB)));

   public static final RegistryObject<Item> PIGLIN_HEAD = ITEMS.register("piglin_head",
           () -> new WallOrFloorItem(ModBlocks.PIGLIN_HEAD.get(), ModBlocks.PIGLIN_WALL_HEAD.get(),
                   new Item.Properties().rarity(Rarity.UNCOMMON).tab(OneTwentyMod.TAB)));

   public static final RegistryObject<Item> MUSIC_DISC_RELIC = ITEMS.register("music_disc_relic",
           () -> new MusicDiscItem(14, ModSounds.MUSIC_DISC_RELIC,
                   new Item.Properties().stacksTo(1).rarity(Rarity.RARE).tab(OneTwentyMod.TAB)));

   //All 20 Pottery Sherds
   private static final List<RegistryObject<Item>> POTTERY_SHERDS = new ArrayList<>();
   public static final RegistryObject<Item> ANGLER_POTTERY_SHERD = registerSherd("angler_pottery_sherd");
   public static final RegistryObject<Item> ARCHER_POTTERY_SHERD = registerSherd("archer_pottery_sherd");
   public static final RegistryObject<Item> ARMS_UP_POTTERY_SHERD = registerSherd("arms_up_pottery_sherd");
   public static final RegistryObject<Item> BLADE_POTTERY_SHERD = registerSherd("blade_pottery_sherd");
   public static final RegistryObject<Item> BREWER_POTTERY_SHERD = registerSherd("brewer_pottery_sherd");
   public static final RegistryObject<Item> BURN_POTTERY_SHERD = registerSherd("burn_pottery_sherd");
   public static final RegistryObject<Item> DANGER_POTTERY_SHERD = registerSherd("danger_pottery_sherd");
   public static final RegistryObject<Item> EXPLORER_POTTERY_SHERD = registerSherd("explorer_pottery_sherd");
   public static final RegistryObject<Item> FRIEND_POTTERY_SHERD = registerSherd("friend_pottery_sherd");
   public static final RegistryObject<Item> HEART_POTTERY_SHERD = registerSherd("heart_pottery_sherd");
   public static final RegistryObject<Item> HEARTBREAK_POTTERY_SHERD = registerSherd("heartbreak_pottery_sherd");
   public static final RegistryObject<Item> HOWL_POTTERY_SHERD = registerSherd("howl_pottery_sherd");
   public static final RegistryObject<Item> MINER_POTTERY_SHERD = registerSherd("miner_pottery_sherd");
   public static final RegistryObject<Item> MOURNER_POTTERY_SHERD = registerSherd("mourner_pottery_sherd");
   public static final RegistryObject<Item> PLENTY_POTTERY_SHERD = registerSherd("plenty_pottery_sherd");
   public static final RegistryObject<Item> PRIZE_POTTERY_SHERD = registerSherd("prize_pottery_sherd");
   public static final RegistryObject<Item> SHEAF_POTTERY_SHERD = registerSherd("sheaf_pottery_sherd");
   public static final RegistryObject<Item> SHELTER_POTTERY_SHERD = registerSherd("shelter_pottery_sherd");
   public static final RegistryObject<Item> SKULL_POTTERY_SHERD = registerSherd("skull_pottery_sherd");
   public static final RegistryObject<Item> SNORT_POTTERY_SHERD = registerSherd("snort_pottery_sherd");

   //Ancient Seeds & Spawn Eggs
   public static final RegistryObject<Item> TORCHFLOWER_SEEDS = ITEMS.register("torchflower_seeds",
           () -> new BlockNamedItem(ModBlocks.TORCHFLOWER_CROP.get(),
                   new Item.Properties().tab(OneTwentyMod.TAB)));

   public static final RegistryObject<Item> PITCHER_POD = ITEMS.register("pitcher_pod",
           () -> new BlockNamedItem(ModBlocks.PITCHER_CROP.get(),
                   new Item.Properties().tab(OneTwentyMod.TAB)));

   public static final RegistryObject<Item> CAMEL_SPAWN_EGG = ITEMS.register("camel_spawn_egg",
           () -> new ForgeSpawnEggItem(ModEntityTypes.CAMEL, 0xFCC369, 0xCB9337,
                   new Item.Properties().tab(OneTwentyMod.TAB)));

   public static final RegistryObject<Item> SNIFFER_SPAWN_EGG = ITEMS.register("sniffer_spawn_egg",
           () -> new ForgeSpawnEggItem(ModEntityTypes.SNIFFER, 0x871E09, 0x25AB70,
                   new Item.Properties().tab(OneTwentyMod.TAB)));

   // The game has these eggs since 1.19.3. The last two are not in the creative menu.
   public static final RegistryObject<Item> IRON_GOLEM_SPAWN_EGG = registerEgg("iron_golem", () -> EntityType.IRON_GOLEM, 0xDBCDC2, 0x74A332, true);
   public static final RegistryObject<Item> SNOW_GOLEM_SPAWN_EGG = registerEgg("snow_golem", () -> EntityType.SNOW_GOLEM, 0xD9F2F2, 0x81A4A4, true);
   public static final RegistryObject<Item> ENDER_DRAGON_SPAWN_EGG = registerEgg("ender_dragon", () -> EntityType.ENDER_DRAGON, 0x1C1C1C, 0xE079FA, false);
   public static final RegistryObject<Item> WITHER_SPAWN_EGG = registerEgg("wither", () -> EntityType.WITHER, 0x141414, 0x4D72A0, false);

   private static RegistryObject<Item> registerEgg(String name, Supplier<EntityType<? extends MobEntity>> type, int base, int spots, boolean inMenu) {
      return ITEMS.register(name + "_spawn_egg", () -> new ForgeSpawnEggItem(type, base, spots, inMenu ? new Item.Properties().tab(OneTwentyMod.TAB) : new Item.Properties()));
   }

   private static RegistryObject<Item> registerSherd(String name) {
      RegistryObject<Item> item = ITEMS.register(name, () -> new Item(new Item.Properties().tab(OneTwentyMod.TAB)));
      POTTERY_SHERDS.add(item);
      return item;
   }

   public static List<Item> getAllPotterySherds() {
      List<Item> list = new ArrayList<>(POTTERY_SHERDS.size());
      for (RegistryObject<Item> ro : POTTERY_SHERDS) {
         list.add(ro.get());
      }
      return list;
   }

   public static boolean isPotterySherd(Item item) {
      for (RegistryObject<Item> ro : POTTERY_SHERDS) {
         if (ro.get() == item) {
            return true;
         }
      }
      return false;
   }

   private static RegistryObject<Item> registerHangingSignItem(String name, RegistryObject<net.minecraft.block.Block> ceiling, RegistryObject<net.minecraft.block.Block> wall) {
      return ITEMS.register(name, () -> new ModHangingSignItem(
              ceiling.get(), wall.get(),
              new Item.Properties().stacksTo(16).tab(OneTwentyMod.TAB)));
   }


   public static void register(IEventBus eventBus) {
      ITEMS.register(eventBus);
   }

}
