package fr.frostbreker.onetwenty.screen;

import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.trim.ArmorTrim;
import fr.frostbreker.onetwenty.trim.TrimMaterial;
import fr.frostbreker.onetwenty.trim.TrimPattern;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;

import java.util.Map;
import java.util.Optional;

public class ModSmithingMenu extends AbstractContainerMenu {
    public static final int TEMPLATE_SLOT = 0;
    public static final int BASE_SLOT = 1;
    public static final int ADDITIONAL_SLOT = 2;
    public static final int RESULT_SLOT = 3;

    private static final Map<Item, Item> DIAMOND_TO_NETHERITE = Map.of(
            Items.DIAMOND_HELMET, Items.NETHERITE_HELMET,
            Items.DIAMOND_CHESTPLATE, Items.NETHERITE_CHESTPLATE,
            Items.DIAMOND_LEGGINGS, Items.NETHERITE_LEGGINGS,
            Items.DIAMOND_BOOTS, Items.NETHERITE_BOOTS,
            Items.DIAMOND_SWORD, Items.NETHERITE_SWORD,
            Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE,
            Items.DIAMOND_AXE, Items.NETHERITE_AXE,
            Items.DIAMOND_SHOVEL, Items.NETHERITE_SHOVEL,
            Items.DIAMOND_HOE, Items.NETHERITE_HOE
    );

    private final ContainerLevelAccess access;
    private final Player player;
    private final Level level;
    private final Container inputSlots = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            ModSmithingMenu.this.slotsChanged(this);
        }
    };
    private final ResultContainer resultSlots = new ResultContainer();

    public ModSmithingMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public ModSmithingMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModMenuTypes.SMITHING_MENU.get(), containerId);
        this.access = access;
        this.player = playerInventory.player;
        this.level = playerInventory.player.level;

        // 3 Input slots matching Minecraft 1.20 smithing.png
        this.addSlot(new Slot(this.inputSlots, TEMPLATE_SLOT, 8, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isTemplate(stack);
            }
        });
        this.addSlot(new Slot(this.inputSlots, BASE_SLOT, 26, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !isTemplate(stack);
            }
        });
        this.addSlot(new Slot(this.inputSlots, ADDITIONAL_SLOT, 44, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return isAddition(stack);
            }
        });

        // Result slot
        this.addSlot(new Slot(this.resultSlots, 0, 98, 48) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return this.hasItem();
            }

            @Override
            public void onTake(Player player, ItemStack stack) {
                stack.onCraftedBy(player.level, player, stack.getCount());
                TrimPattern pattern = TrimPattern.fromTemplate(ModSmithingMenu.this.inputSlots.getItem(TEMPLATE_SLOT));
                if (pattern != null) {
                    fr.frostbreker.onetwenty.events.ModAdvancements.trimmed(player, pattern.getId());
                }
                ModSmithingMenu.this.shrinkStackInSlot(TEMPLATE_SLOT);
                ModSmithingMenu.this.shrinkStackInSlot(BASE_SLOT);
                ModSmithingMenu.this.shrinkStackInSlot(ADDITIONAL_SLOT);
                ModSmithingMenu.this.access.execute((lvl, pos) ->
                        lvl.levelEvent(LevelEvent.SOUND_SMITHING_TABLE_USED, pos, 0));
            }
        });

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // Hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    private void shrinkStackInSlot(int index) {
        ItemStack stack = this.inputSlots.getItem(index);
        if (!stack.isEmpty()) {
            stack.shrink(1);
            this.inputSlots.setItem(index, stack);
        }
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == this.inputSlots) {
            this.createResult();
        }
    }

    private static boolean isTemplate(ItemStack stack) {
        return stack.getItem() == ModItems.NETHERITE_UPGRADE_SMITHING_TEMPLATE.get() || TrimPattern.fromTemplate(stack) != null;
    }

    private boolean isAddition(ItemStack stack) {
        return stack.getItem() == Items.NETHERITE_INGOT || TrimMaterial.fromIngredient(stack) != null
                || this.level.getRecipeManager().getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.SMITHING).stream().anyMatch(recipe -> recipe.isAdditionIngredient(stack));
    }

    /** Smithing recipes of other mods have no template. The ones of the game need the netherite upgrade since 1.20. */
    private ItemStack resultWithoutTemplate(ItemStack base, ItemStack addition) {
        SimpleContainer input = new SimpleContainer(base, addition);
        java.util.Optional<net.minecraft.world.item.crafting.UpgradeRecipe> recipe = this.level.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMITHING, input, this.level);
        return recipe.isPresent() && !recipe.get().getId().getNamespace().equals("minecraft") ? recipe.get().assemble(input) : ItemStack.EMPTY;
    }

    private void createResult() {
        ItemStack template = this.inputSlots.getItem(TEMPLATE_SLOT);
        ItemStack base = this.inputSlots.getItem(BASE_SLOT);
        ItemStack addition = this.inputSlots.getItem(ADDITIONAL_SLOT);

        if (template.isEmpty() || base.isEmpty() || addition.isEmpty()) {
            boolean noTemplate = template.isEmpty() && !base.isEmpty() && !addition.isEmpty();
            this.resultSlots.setItem(0, noTemplate ? this.resultWithoutTemplate(base, addition) : ItemStack.EMPTY);
            return;
        }

        // 1. Netherite Upgrade
        if (template.is(ModItems.NETHERITE_UPGRADE_SMITHING_TEMPLATE.get()) && addition.is(Items.NETHERITE_INGOT)) {
            Item upgraded = DIAMOND_TO_NETHERITE.get(base.getItem());
            if (upgraded != null) {
                ItemStack result = new ItemStack(upgraded, 1);
                if (base.hasTag()) {
                    result.setTag(base.getTag().copy());
                }
                this.resultSlots.setItem(0, result);
                return;
            }
        }

        // 2. Armor Trim
        TrimPattern pattern = TrimPattern.fromTemplate(template);
        TrimMaterial material = TrimMaterial.fromIngredient(addition);
        if (pattern != null && material != null && base.getItem() instanceof ArmorItem) {
            Optional<ArmorTrim> existing = ArmorTrim.getTrim(base);
            if (existing.isPresent() && existing.get().pattern() == pattern && existing.get().material() == material) {
                this.resultSlots.setItem(0, ItemStack.EMPTY);
                return;
            }
            ItemStack result = base.copy();
            result.setCount(1);
            ArmorTrim.setTrim(result, new ArmorTrim(pattern, material));
            this.resultSlots.setItem(0, result);
            return;
        }

        this.resultSlots.setItem(0, ItemStack.EMPTY);
    }

    public boolean hasInvalidInput() {
        boolean anyInput = !this.inputSlots.getItem(TEMPLATE_SLOT).isEmpty()
                || !this.inputSlots.getItem(BASE_SLOT).isEmpty()
                || !this.inputSlots.getItem(ADDITIONAL_SLOT).isEmpty();
        return anyInput && this.resultSlots.getItem(0).isEmpty();
    }

    public ItemStack getResultPreview() {
        ItemStack result = this.resultSlots.getItem(0);
        if (!result.isEmpty()) {
            return result;
        }
        return this.inputSlots.getItem(BASE_SLOT);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack resultCopy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            resultCopy = slotStack.copy();
            if (index == RESULT_SLOT) {
                if (!this.moveItemStackTo(slotStack, 4, 40, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(slotStack, resultCopy);
            } else if (index >= 4) {
                boolean addition = this.isAddition(slotStack);
                if (!(addition && this.moveItemStackTo(slotStack, ADDITIONAL_SLOT, ADDITIONAL_SLOT + 1, false))
                        && !this.moveItemStackTo(slotStack, 0, addition ? BASE_SLOT : ADDITIONAL_SLOT, false)) {
                    if (index < 31) {
                        if (!this.moveItemStackTo(slotStack, 31, 40, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.moveItemStackTo(slotStack, 4, 31, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.moveItemStackTo(slotStack, 4, 40, false)) {
                return ItemStack.EMPTY;
            }

            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotStack.getCount() == resultCopy.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotStack);
        }
        return resultCopy;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((lvl, pos) -> this.clearContainer(player, this.inputSlots));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, Blocks.SMITHING_TABLE);
    }
}
