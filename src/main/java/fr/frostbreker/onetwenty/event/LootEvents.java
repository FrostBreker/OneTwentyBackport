package fr.frostbreker.onetwenty.event;

import com.google.common.collect.ImmutableListMultimap;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.conditions.RandomChance;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraft.world.storage.loot.functions.SetCount;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** The smithing templates in the chests of the structures, those of the other backports as well. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class LootEvents {
    private static final ImmutableListMultimap<ResourceLocation, Template> TEMPLATES;

    static {
        ImmutableListMultimap.Builder<ResourceLocation, Template> map = ImmutableListMultimap.builder();
        add(map, "minecraft:chests/desert_pyramid", ModItems.DUNE_TRIM, 0.143F, 2);
        add(map, "minecraft:chests/jungle_temple", ModItems.WILD_TRIM, 0.333F, 2);
        add(map, "minecraft:chests/stronghold_corridor", ModItems.EYE_TRIM, 0.1F, 1);
        add(map, "minecraft:chests/stronghold_library", ModItems.EYE_TRIM, 1.0F, 1);
        add(map, "minecraft:chests/nether_bridge", ModItems.RIB_TRIM, 0.067F, 1);
        add(map, "minecraft:chests/end_city_treasure", ModItems.SPIRE_TRIM, 0.067F, 1);
        add(map, "minecraft:chests/woodland_mansion", ModItems.VEX_TRIM, 0.5F, 1);
        add(map, "minecraft:entities/elder_guardian", ModItems.TIDE_TRIM, 0.2F, 1);
        for (String bastion : new String[]{"bridge", "hoglin_stable", "other", "treasure"}) {
            add(map, "netherite:chests/bastion_" + bastion, ModItems.NETHERITE_UPGRADE_TEMPLATE, bastion.equals("treasure") ? 1.0F : 0.1F, 1);
            add(map, "netherite:chests/bastion_" + bastion, ModItems.SNOUT_TRIM, 0.083F, 1);
        }
        add(map, "wildupdate:chests/ancient_city", ModItems.WARD_TRIM, 0.05F, 1);
        add(map, "wildupdate:chests/ancient_city", ModItems.SILENCE_TRIM, 0.012F, 1);
        TEMPLATES = map.build();
    }

    private LootEvents() {
    }

    private static void add(ImmutableListMultimap.Builder<ResourceLocation, Template> map, String table, Item item, float chance, int count) {
        map.put(new ResourceLocation(table), new Template(item, chance, count));
    }

    @SubscribeEvent
    public static void onLoad(LootTableLoadEvent event) {
        if (!TEMPLATES.containsKey(event.getName()) || !BackportCapabilities.isFeatureEnabled("onetwenty:trims")) {
            return;
        }
        for (Template template : TEMPLATES.get(event.getName())) {
            String name = String.valueOf(template.item.getRegistryName());
            LootFunction[] functions = {new SetCount(new LootCondition[0], new RandomValueRange(template.count))};
            event.getTable().addPool(new LootPool(new LootEntry[]{new LootEntryItem(template.item, 1, 0, functions, new LootCondition[0], name)},
                    new LootCondition[]{new RandomChance(template.chance)}, new RandomValueRange(1.0F), new RandomValueRange(0.0F), name));
        }
    }

    private static final class Template {
        private final Item item;
        private final float chance;
        private final int count;

        private Template(Item item, float chance, int count) {
            this.item = item;
            this.chance = chance;
            this.count = count;
        }
    }
}
