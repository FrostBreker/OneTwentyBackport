package fr.frostbreker.onetwenty.recipe;

import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.objects.blocks.DecoratedPotBlockEntity;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.List;

public class DecoratedPotRecipe extends CustomRecipe {
    public DecoratedPotRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    private static boolean isPotIngredient(ItemStack stack) {
        return stack.is(Items.BRICK) || ModItems.isPotterySherd(stack.getItem());
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        if (container.getWidth() != 3 || container.getHeight() != 3) {
            return false;
        }
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (slot == 1 || slot == 3 || slot == 5 || slot == 7) {
                if (!isPotIngredient(stack)) {
                    return false;
                }
            } else if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        List<Item> sherds = List.of(
                container.getItem(1).getItem(),
                container.getItem(3).getItem(),
                container.getItem(5).getItem(),
                container.getItem(7).getItem()
        );
        ItemStack pot = new ItemStack(ModBlocks.DECORATED_POT.get(), 1);
        CompoundTag beTag = new CompoundTag();
        DecoratedPotBlockEntity.saveSherds(beTag, sherds);
        pot.getOrCreateTag().put("BlockEntityTag", beTag);
        return pot;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.DECORATED_POT.get();
    }
}
