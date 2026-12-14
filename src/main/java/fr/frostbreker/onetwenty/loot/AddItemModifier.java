package fr.frostbreker.onetwenty.loot;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AddItemModifier extends LootModifier {
    private final Item item;
    private final float chance;
    private final int count;

    public AddItemModifier(LootItemCondition[] conditionsIn, Item item, float chance, int count) {
        super(conditionsIn);
        this.item = item;
        this.chance = chance;
        this.count = count;
    }

    @Override
    protected @NotNull List<ItemStack> doApply(List<ItemStack> generatedLoot, LootContext context) {
        if (context.getRandom().nextFloat() <= this.chance) {
            generatedLoot.add(new ItemStack(this.item, this.count));
        }
        return generatedLoot;
    }

    public static class Serializer extends GlobalLootModifierSerializer<AddItemModifier> {
        @Override
        public AddItemModifier read(ResourceLocation name, JsonObject object, LootItemCondition[] conditions) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(GsonHelper.getAsString(object, "item")));
            float chance = GsonHelper.getAsFloat(object, "chance", 1.0F);
            int count = GsonHelper.getAsInt(object, "count", 1);
            return new AddItemModifier(conditions, item, chance, count);
        }

        @Override
        public JsonObject write(AddItemModifier instance) {
            JsonObject json = makeConditions(instance.conditions);
            json.addProperty("item", ForgeRegistries.ITEMS.getKey(instance.item).toString());
            json.addProperty("chance", instance.chance);
            json.addProperty("count", instance.count);
            return json;
        }
    }
}
