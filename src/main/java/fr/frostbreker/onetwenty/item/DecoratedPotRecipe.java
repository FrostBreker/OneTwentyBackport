package fr.frostbreker.onetwenty.item;

import fr.frostbreker.frostbackport.api.BackportTags;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntityDecoratedPot;
import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Four bricks or sherds in a diamond. The pot remembers which side each of them came from. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public class DecoratedPotRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
    /** Where the back, the left, the right and the front are in the crafting grid. */
    private static final List<Integer> SIDES = Arrays.asList(1, 3, 5, 7);

    @SubscribeEvent
    public static void register(RegistryEvent.Register<IRecipe> event) {
        event.getRegistry().register(new DecoratedPotRecipe().setRegistryName(OneTwentyMod.id("decorated_pot")));
    }

    private static boolean isIngredient(ItemStack stack) {
        return stack.getItem() == Items.BRICK || !stack.isEmpty()
                && Arrays.stream(OreDictionary.getOreIDs(stack)).mapToObj(OreDictionary::getOreName).anyMatch(BackportTags.POTTERY_SHERDS::equals);
    }

    @Override
    public boolean matches(InventoryCrafting grid, World world) {
        if (!this.canFit(grid.getWidth(), grid.getHeight())) {
            return false;
        }
        for (int i = 0; i < grid.getSizeInventory(); i++) {
            ItemStack stack = grid.getStackInSlot(i);
            if (SIDES.contains(i) ? !isIngredient(stack) : !stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting grid) {
        List<Item> sherds = new ArrayList<>();
        for (int slot : SIDES) {
            sherds.add(grid.getStackInSlot(slot).getItem());
        }
        ItemStack pot = this.getRecipeOutput().copy();
        if (sherds.stream().anyMatch(sherd -> sherd != Items.BRICK)) {
            pot.setTagInfo("BlockEntityTag", TileEntityDecoratedPot.saveSherds(new NBTTagCompound(), sherds));
        }
        return pot;
    }

    @Override
    public boolean canFit(int width, int height) {
        return width == 3 && height == 3;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return new ItemStack(ModBlocks.DECORATED_POT);
    }

    /** The result depends on the ingredients. */
    @Override
    public boolean isDynamic() {
        return true;
    }
}
