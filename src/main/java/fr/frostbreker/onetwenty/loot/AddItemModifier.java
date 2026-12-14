package fr.frostbreker.onetwenty.loot;

import com.google.gson.JsonObject;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.JSONUtils;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.conditions.ILootCondition;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.registries.ForgeRegistries;
import javax.annotation.Nonnull;

import java.util.List;

public class AddItemModifier extends LootModifier {
    private final Item item;
    private final float chance;
    private final int count;

    public AddItemModifier(ILootCondition[] conditionsIn, Item item, float chance, int count) {
        super(conditionsIn);
        this.item = item;
        this.chance = chance;
        this.count = count;
    }

    @Override
    protected @Nonnull List<ItemStack> doApply(List<ItemStack> generatedLoot, LootContext context) {
        if (context.getRandom().nextFloat() <= this.chance) {
            generatedLoot.add(new ItemStack(this.item, this.count));
        }
        return generatedLoot;
    }

    public static class Serializer extends GlobalLootModifierSerializer<AddItemModifier> {
        @Override
        public AddItemModifier read(ResourceLocation name, JsonObject object, ILootCondition[] conditions) {
            Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(JSONUtils.getAsString(object, "item")));
            float chance = JSONUtils.getAsFloat(object, "chance", 1.0F);
            int count = JSONUtils.getAsInt(object, "count", 1);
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
