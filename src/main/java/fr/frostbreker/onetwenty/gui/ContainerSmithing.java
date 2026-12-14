package fr.frostbreker.onetwenty.gui;

import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.frostbackport.api.BackportTags;
import fr.frostbreker.onetwenty.init.ModItems;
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
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;

public class ContainerSmithing extends Container {
    private final IInventory inputSlots;
    private final InventoryCraftResult resultSlot = new InventoryCraftResult();
    private final World world;
    private final BlockPos pos;
    private int usedTmplSlot = -1;
    private int usedBaseSlot = -1;
    private int usedMatSlot = -1;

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

        // 3 Input slots (order-independent!) + Result slot
        this.addSlotToContainer(new Slot(inputSlots, 0, 26, 47));
        this.addSlotToContainer(new Slot(inputSlots, 1, 50, 47));
        this.addSlotToContainer(new Slot(inputSlots, 2, 74, 47));
        this.addSlotToContainer(new Slot(resultSlot, 0, 134, 47) {
            @Override public boolean isItemValid(ItemStack stack) { return false; }

            @Override
            public ItemStack onTake(EntityPlayer player, ItemStack stack) {
                if (usedTmplSlot >= 0) inputSlots.decrStackSize(usedTmplSlot, 1);
                if (usedBaseSlot >= 0) inputSlots.decrStackSize(usedBaseSlot, 1);
                if (usedMatSlot >= 0) inputSlots.decrStackSize(usedMatSlot, 1);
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
        usedTmplSlot = -1;
        usedBaseSlot = -1;
        usedMatSlot = -1;

        int tmplIdx = -1, baseIdx = -1, matIdx = -1;
        for (int i = 0; i < 3; i++) {
            ItemStack s = inputSlots.getStackInSlot(i);
            if (s.isEmpty()) continue;
            if (tmplIdx < 0 && isTrimTemplate(s)) {
                tmplIdx = i;
            } else if (baseIdx < 0 && (s.getItem() instanceof ItemArmor || getNetheriteUpgrade(s.getItem()) != null)) {
                baseIdx = i;
            } else if (matIdx < 0 && resolveTrimMaterial(s) != null) {
                matIdx = i;
            }
        }

        if (baseIdx < 0 || matIdx < 0) {
            resultSlot.setInventorySlotContents(0, ItemStack.EMPTY);
            this.detectAndSendChanges();
            return;
        }

        ItemStack tmpl = tmplIdx >= 0 ? inputSlots.getStackInSlot(tmplIdx) : ItemStack.EMPTY;
        ItemStack base = inputSlots.getStackInSlot(baseIdx);
        ItemStack mat = inputSlots.getStackInSlot(matIdx);

        // 1. Cross-mod synergy: 1.20 Netherite Upgrade (requires Netherite Upgrade Template + Diamond Gear + Netherite Ingot)
        if (!tmpl.isEmpty() && tmpl.getItem() == ModItems.NETHERITE_UPGRADE_TEMPLATE && isNetheriteIngot(mat)) {
            Item upgraded = getNetheriteUpgrade(base.getItem());
            if (upgraded != null) {
                ItemStack out = new ItemStack(upgraded, 1);
                if (base.hasTagCompound()) {
                    out.setTagCompound(base.getTagCompound().copy());
                }
                usedTmplSlot = tmplIdx;
                usedBaseSlot = baseIdx;
                usedMatSlot = matIdx;
                resultSlot.setInventorySlotContents(0, out);
                this.detectAndSendChanges();
                return;
            }
        }

        // 2. Armor Trim (requires Template + Armor + Trim Material)
        if (!tmpl.isEmpty() && base.getItem() instanceof ItemArmor) {
            String matName = resolveTrimMaterial(mat);
            if (matName != null) {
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
                        usedTmplSlot = tmplIdx;
                        usedBaseSlot = baseIdx;
                        usedMatSlot = matIdx;
                        resultSlot.setInventorySlotContents(0, out);
                        this.detectAndSendChanges();
                        return;
                    }
                }
            }
        }

        resultSlot.setInventorySlotContents(0, ItemStack.EMPTY);
        this.detectAndSendChanges();
    }

    private static boolean isTrimTemplate(ItemStack stack) {
        if (stack.getItem() == ModItems.NETHERITE_UPGRADE_TEMPLATE) return true;
        for (ArmorTrimApi.TrimPatternEntry entry : ArmorTrimApi.getPatterns()) {
            if (stack.getItem() == entry.templateItem().get()) return true;
        }
        return false;
    }

    private static boolean isNetheriteIngot(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation reg = stack.getItem().getRegistryName();
        if (reg != null && "netherite".equals(reg.getNamespace()) && "netherite_ingot".equals(reg.getPath())) {
            return true;
        }
        for (int id : OreDictionary.getOreIDs(stack)) {
            if ("ingotNetherite".equals(OreDictionary.getOreName(id))) return true;
        }
        return false;
    }

    private static Item getNetheriteUpgrade(Item diamondItem) {
        String target = null;
        if (diamondItem == Items.DIAMOND_SWORD) target = "netherite:netherite_sword";
        else if (diamondItem == Items.DIAMOND_PICKAXE) target = "netherite:netherite_pickaxe";
        else if (diamondItem == Items.DIAMOND_AXE) target = "netherite:netherite_axe";
        else if (diamondItem == Items.DIAMOND_SHOVEL) target = "netherite:netherite_shovel";
        else if (diamondItem == Items.DIAMOND_HOE) target = "netherite:netherite_hoe";
        else if (diamondItem == Items.DIAMOND_HELMET) target = "netherite:netherite_helmet";
        else if (diamondItem == Items.DIAMOND_CHESTPLATE) target = "netherite:netherite_chestplate";
        else if (diamondItem == Items.DIAMOND_LEGGINGS) target = "netherite:netherite_leggings";
        else if (diamondItem == Items.DIAMOND_BOOTS) target = "netherite:netherite_boots";
        return target != null ? Item.getByNameOrId(target) : null;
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
        if (isNetheriteIngot(stack)) return "Netherite";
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
                } else if (stack.getItem() instanceof ItemArmor || getNetheriteUpgrade(stack.getItem()) != null) {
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
