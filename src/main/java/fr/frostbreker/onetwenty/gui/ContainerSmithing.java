package fr.frostbreker.onetwenty.gui;

import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.frostbackport.api.BackportTags;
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
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ContainerSmithing extends Container {
    private final IInventory inputSlots;
    private final InventoryCraftResult resultSlot = new InventoryCraftResult();
    private final World world;
    private final BlockPos pos;

    public ContainerSmithing(InventoryPlayer playerInv, World world, BlockPos pos) {
        this.world = world;
        this.pos = pos;
        this.inputSlots = new InventoryBasic("Smithing", true, 3) {
            @Override
            public void markDirty() {
                super.markDirty();
                ContainerSmithing.this.onCraftMatrixChanged(this);
            }
        };

        // Template (0), Base Armor (1), Material (2), Result (3)
        this.addSlotToContainer(new Slot(inputSlots, 0, 26, 47));
        this.addSlotToContainer(new Slot(inputSlots, 1, 50, 47));
        this.addSlotToContainer(new Slot(inputSlots, 2, 74, 47));
        this.addSlotToContainer(new Slot(resultSlot, 0, 134, 47) {
            @Override public boolean isItemValid(ItemStack stack) { return false; }

            @Override
            public ItemStack onTake(EntityPlayer player, ItemStack stack) {
                inputSlots.decrStackSize(0, 1);
                inputSlots.decrStackSize(1, 1);
                inputSlots.decrStackSize(2, 1);
                world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.8F, 1.1F);
                updateResult();
                return stack;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventoryIn) {
        super.onCraftMatrixChanged(inventoryIn);
        updateResult();
    }

    private void updateResult() {
        ItemStack tmpl = inputSlots.getStackInSlot(0);
        ItemStack base = inputSlots.getStackInSlot(1);
        ItemStack mat = inputSlots.getStackInSlot(2);

        if (tmpl.isEmpty() || base.isEmpty() || mat.isEmpty() || !(base.getItem() instanceof ItemArmor)) {
            resultSlot.setInventorySlotContents(0, ItemStack.EMPTY);
            return;
        }

        String matName = resolveTrimMaterial(mat);
        if (matName == null) {
            resultSlot.setInventorySlotContents(0, ItemStack.EMPTY);
            return;
        }

        for (ArmorTrimApi.TrimPatternEntry entry : ArmorTrimApi.getPatterns()) {
            if (tmpl.getItem() == entry.templateItem().get()) {
                ItemStack out = base.copy();
                out.setCount(1);
                NBTTagCompound tag = out.hasTagCompound() ? out.getTagCompound() : new NBTTagCompound();
                NBTTagCompound trim = new NBTTagCompound();
                trim.setString("pattern", entry.id().toString());
                trim.setString("material", matName);
                tag.setTag("Trim", trim);
                out.setTagCompound(tag);
                resultSlot.setInventorySlotContents(0, out);
                return;
            }
        }
        resultSlot.setInventorySlotContents(0, ItemStack.EMPTY);
    }

    private static boolean isTrimTemplate(ItemStack stack) {
        for (ArmorTrimApi.TrimPatternEntry entry : ArmorTrimApi.getPatterns()) {
            if (stack.getItem() == entry.templateItem().get()) return true;
        }
        return false;
    }

    private static String resolveTrimMaterial(ItemStack stack) {
        Item item = stack.getItem();
        if (item == Items.IRON_INGOT) return "Iron";
        if (item == Items.GOLD_INGOT) return "Gold";
        if (item == Items.DIAMOND) return "Diamond";
        if (item == Items.EMERALD) return "Emerald";
        if (item == Items.QUARTZ) return "Quartz";
        if (item == Items.REDSTONE) return "Redstone";
        if (item == Items.DYE && stack.getMetadata() == 4) return "Lapis";
        if (BackportTags.matches(stack, BackportTags.COPPER_INGOTS)) return "Copper";
        if (BackportTags.matches(stack, BackportTags.AMETHYST_SHARDS)) return "Amethyst";
        return null;
    }

    @Override
    public void onContainerClosed(EntityPlayer playerIn) {
        super.onContainerClosed(playerIn);
        if (!world.isRemote) {
            this.clearContainer(playerIn, world, inputSlots);
        }
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            copy = stack.copy();
            if (index == 3) {
                if (!this.mergeItemStack(stack, 4, 40, true)) return ItemStack.EMPTY;
                slot.onSlotChange(stack, copy);
            } else if (index < 3) {
                if (!this.mergeItemStack(stack, 4, 40, false)) return ItemStack.EMPTY;
            } else {
                if (isTrimTemplate(stack)) {
                    if (!this.mergeItemStack(stack, 0, 1, false)) return ItemStack.EMPTY;
                } else if (stack.getItem() instanceof ItemArmor) {
                    if (!this.mergeItemStack(stack, 1, 2, false)) return ItemStack.EMPTY;
                } else if (resolveTrimMaterial(stack) != null) {
                    if (!this.mergeItemStack(stack, 2, 3, false)) return ItemStack.EMPTY;
                } else {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) slot.putStack(ItemStack.EMPTY);
            else slot.onSlotChanged();
            if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
            slot.onTake(playerIn, stack);
        }
        return copy;
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return playerIn.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
}
