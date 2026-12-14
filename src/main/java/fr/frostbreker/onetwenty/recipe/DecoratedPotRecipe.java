package fr.frostbreker.onetwenty.recipe;

import com.google.common.collect.ImmutableList;

import fr.frostbreker.frostbackport.api.BackportTags;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.objects.blocks.DecoratedPotBlockEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.SpecialRecipe;
import net.minecraft.item.crafting.IRecipeSerializer;
import net.minecraft.world.World;

import java.util.List;

public class DecoratedPotRecipe extends SpecialRecipe {
    public DecoratedPotRecipe(ResourceLocation id) {
        super(id);
    }

    private static boolean isPotIngredient(ItemStack stack) {
        return stack.getItem() == Items.BRICK || ModItems.isPotterySherd(stack.getItem()) || BackportTags.Items.POTTERY_SHERDS.contains(stack.getItem());
    }

    @Override
    public boolean matches(CraftingInventory container, World level) {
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
    public ItemStack assemble(CraftingInventory container) {
        List<Item> sherds = ImmutableList.of(
                container.getItem(1).getItem(),
                container.getItem(3).getItem(),
                container.getItem(5).getItem(),
                container.getItem(7).getItem()
        );
        ItemStack pot = new ItemStack(ModBlocks.DECORATED_POT.get(), 1);
        CompoundNBT beTag = new CompoundNBT();
        DecoratedPotBlockEntity.saveSherds(beTag, sherds);
        pot.getOrCreateTag().put("BlockEntityTag", beTag);
        return pot;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public IRecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.DECORATED_POT.get();
    }
}
