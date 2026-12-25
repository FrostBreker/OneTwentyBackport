package fr.frostbreker.onetwenty.gui;

import com.google.common.collect.ImmutableMap;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwenty.init.ModAdvancements;
import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.trim.ArmorTrim;
import fr.frostbreker.onetwenty.trim.TrimMaterial;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Map;

/** The smithing table of 1.20: a template, a piece of equipment and a material. */
public class ContainerSmithing extends Container {
    public static final int TEMPLATE_SLOT = 0;
    public static final int BASE_SLOT = 1;
    public static final int ADDITION_SLOT = 2;
    public static final int RESULT_SLOT = 3;
    private static final int INVENTORY_START = 4;
    private static final int HOTBAR_START = 31;
    private static final int INVENTORY_END = 40;
    /** The netherite equipment belongs to the Nether mod. */
    private static final Map<Item, String> UPGRADES = ImmutableMap.<Item, String>builder()
            .put(Items.DIAMOND_SWORD, "netherite_sword")
            .put(Items.DIAMOND_PICKAXE, "netherite_pickaxe")
            .put(Items.DIAMOND_AXE, "netherite_axe")
            .put(Items.DIAMOND_SHOVEL, "netherite_shovel")
            .put(Items.DIAMOND_HOE, "netherite_hoe")
            .put(Items.DIAMOND_HELMET, "netherite_helmet")
            .put(Items.DIAMOND_CHESTPLATE, "netherite_chestplate")
            .put(Items.DIAMOND_LEGGINGS, "netherite_leggings")
            .put(Items.DIAMOND_BOOTS, "netherite_boots")
            .build();

    private final IInventory input = new InventoryBasic("Smithing", true, 3) {
        @Override
        public void markDirty() {
            super.markDirty();
            ContainerSmithing.this.onCraftMatrixChanged(this);
        }
    };
    private final InventoryCraftResult result = new InventoryCraftResult();
    private final World world;
    private final BlockPos pos;

    public ContainerSmithing(InventoryPlayer inventory, World world, BlockPos pos) {
        this.world = world;
        this.pos = pos;
        this.addSlotToContainer(new Slot(this.input, TEMPLATE_SLOT, 8, 48) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return isTemplate(stack);
            }
        });
        this.addSlotToContainer(new Slot(this.input, BASE_SLOT, 26, 48) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return isBase(stack);
            }
        });
        this.addSlotToContainer(new Slot(this.input, ADDITION_SLOT, 44, 48) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return TrimMaterial.fromIngredient(stack) != null;
            }
        });
        this.addSlotToContainer(new Slot(this.result, 0, 98, 48) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public ItemStack onTake(EntityPlayer player, ItemStack stack) {
                ContainerSmithing.this.onTakeResult(player, stack);
                return stack;
            }
        });
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlotToContainer(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlotToContainer(new Slot(inventory, column, 8 + column * 18, 142));
        }
    }

    private void onTakeResult(EntityPlayer player, ItemStack stack) {
        stack.onCrafting(player.world, player, stack.getCount());
        ResourceLocation pattern = ArmorTrim.patternOf(this.input.getStackInSlot(TEMPLATE_SLOT));
        if (pattern != null) {
            ModAdvancements.trimmed(player, pattern.getPath());
        }
        for (int slot = 0; slot < 3; slot++) {
            this.input.decrStackSize(slot, 1);
        }
        if (!this.world.isRemote) {
            SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("netherite", "block.smithing_table.use"));
            this.world.playSound(null, this.pos, sound == null ? SoundEvents.BLOCK_ANVIL_USE : sound, SoundCategory.BLOCKS, 1.0F, this.world.rand.nextFloat() * 0.1F + 0.9F);
        }
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventory) {
        super.onCraftMatrixChanged(inventory);
        if (inventory == this.input) {
            this.result.setInventorySlotContents(0, craft(this.input.getStackInSlot(TEMPLATE_SLOT), this.input.getStackInSlot(BASE_SLOT), this.input.getStackInSlot(ADDITION_SLOT)));
            this.detectAndSendChanges();
        }
    }

    public static boolean isTemplate(ItemStack stack) {
        return stack.getItem() == ModItems.NETHERITE_UPGRADE_TEMPLATE || ArmorTrim.patternOf(stack) != null;
    }

    private static boolean isBase(ItemStack stack) {
        return stack.getItem() instanceof ItemArmor || upgradeOf(stack.getItem()) != null;
    }

    @Nullable
    private static Item upgradeOf(Item item) {
        String name = UPGRADES.get(item);
        ResourceLocation id = item.getRegistryName();
        if (name != null || !id.getPath().startsWith("diamond_")) {
            return name == null ? null : Item.getByNameOrId("netherite:" + name);
        }
        // The diamond equipment of another mod, as far as there is the same of netherite.
        name = "netherite_" + id.getPath().substring("diamond_".length());
        for (String mod : new String[]{id.getNamespace(), "onetwentyone"}) {
            Item upgrade = Item.getByNameOrId(mod + ":" + name);
            if (upgrade != null && !(mod.equals("onetwentyone") && !BackportCapabilities.isFeatureEnabled("onetwentyone:mounts_of_mayhem"))) {
                return upgrade;
            }
        }
        return null;
    }

    /** The upgraded or trimmed equipment, empty when these items do nothing together. */
    public static ItemStack craft(ItemStack template, ItemStack base, ItemStack addition) {
        if (template.isEmpty() || base.isEmpty() || addition.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (template.getItem() == ModItems.NETHERITE_UPGRADE_TEMPLATE) {
            Item upgrade = TrimMaterial.isNetheriteIngot(addition) ? upgradeOf(base.getItem()) : null;
            if (upgrade == null) {
                return ItemStack.EMPTY;
            }
            ItemStack upgraded = new ItemStack(upgrade, 1, base.getItemDamage());
            if (base.hasTagCompound()) {
                upgraded.setTagCompound(base.getTagCompound().copy());
            }
            return upgraded;
        }
        ResourceLocation pattern = ArmorTrim.patternOf(template);
        TrimMaterial material = TrimMaterial.fromIngredient(addition);
        if (pattern == null || material == null || !(base.getItem() instanceof ItemArmor)) {
            return ItemStack.EMPTY;
        }
        ArmorTrim trim = new ArmorTrim(pattern, material);
        if (trim.equals(ArmorTrim.of(base))) {
            return ItemStack.EMPTY;
        }
        ItemStack trimmed = base.copy();
        trimmed.setCount(1);
        trim.applyTo(trimmed);
        return trimmed;
    }

    /** The items in the table do nothing together. */
    public boolean hasInvalidInput() {
        return !this.input.getStackInSlot(TEMPLATE_SLOT).isEmpty() && !this.input.getStackInSlot(BASE_SLOT).isEmpty()
                && !this.input.getStackInSlot(ADDITION_SLOT).isEmpty() && this.result.getStackInSlot(0).isEmpty();
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (!this.world.isRemote) {
            this.clearContainer(player, this.world, this.input);
        }
    }

    /** A double click does not take the result. */
    @Override
    public boolean canMergeSlot(ItemStack stack, Slot slot) {
        return slot.inventory != this.result && super.canMergeSlot(stack, slot);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = this.inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getStack();
        ItemStack before = stack.copy();
        if (index == RESULT_SLOT) {
            if (!this.mergeItemStack(stack, INVENTORY_START, INVENTORY_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onSlotChange(stack, before);
        } else if (index < RESULT_SLOT) {
            if (!this.mergeItemStack(stack, INVENTORY_START, INVENTORY_END, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            int target = isTemplate(stack) ? TEMPLATE_SLOT : TrimMaterial.fromIngredient(stack) != null ? ADDITION_SLOT : isBase(stack) ? BASE_SLOT : -1;
            if (target >= 0 && !this.inventorySlots.get(target).getHasStack()) {
                if (!this.mergeItemStack(stack, target, target + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < HOTBAR_START ? !this.mergeItemStack(stack, HOTBAR_START, INVENTORY_END, false) : !this.mergeItemStack(stack, INVENTORY_START, HOTBAR_START, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.putStack(ItemStack.EMPTY);
        } else {
            slot.onSlotChanged();
        }
        if (stack.getCount() == before.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, index == RESULT_SLOT ? before : stack);
        return before;
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return !this.world.isAirBlock(this.pos) && player.getDistanceSq(this.pos.getX() + 0.5D, this.pos.getY() + 0.5D, this.pos.getZ() + 0.5D) <= 64.0D;
    }
}
