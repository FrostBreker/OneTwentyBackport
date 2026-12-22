package fr.frostbreker.onetwenty.block.tile;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

public class TileEntityChiseledBookshelf extends TileEntity implements IInventory {
    private NonNullList<ItemStack> books = NonNullList.withSize(6, ItemStack.EMPTY);
    private int lastSlot = 0;

    /** Keep the books when only a property of the block changes. */
    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    public boolean insertBook(ItemStack stack) {
        for (int i = 0; i < 6; i++) {
            if (books.get(i).isEmpty()) {
                ItemStack one = stack.splitStack(1);
                books.set(i, one);
                lastSlot = i + 1;
                markDirty();
                return true;
            }
        }
        return false;
    }

    public ItemStack removeLastBook() {
        for (int i = 5; i >= 0; i--) {
            if (!books.get(i).isEmpty()) {
                ItemStack out = books.get(i);
                books.set(i, ItemStack.EMPTY);
                lastSlot = i + 1;
                markDirty();
                return out;
            }
        }
        return ItemStack.EMPTY;
    }

    public int getBookCount() {
        int c = 0;
        for (ItemStack s : books) if (!s.isEmpty()) c++;
        return c;
    }

    public int getLastSlot() { return lastSlot; }

    @Override public int getSizeInventory() { return 6; }
    @Override public boolean isEmpty() { return getBookCount() == 0; }
    @Override public ItemStack getStackInSlot(int index) { return books.get(index); }
    @Override public ItemStack decrStackSize(int index, int count) { return ItemStackHelper.getAndSplit(books, index, count); }
    @Override public ItemStack removeStackFromSlot(int index) { return ItemStackHelper.getAndRemove(books, index); }
    @Override public void setInventorySlotContents(int index, ItemStack stack) { books.set(index, stack); markDirty(); }
    @Override public int getInventoryStackLimit() { return 1; }
    @Override public boolean isUsableByPlayer(EntityPlayer player) { return true; }
    @Override public void openInventory(EntityPlayer player) {}
    @Override public void closeInventory(EntityPlayer player) {}
    @Override public boolean isItemValidForSlot(int index, ItemStack stack) { return true; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int value) {}
    @Override public int getFieldCount() { return 0; }
    @Override public void clear() { books.clear(); }
    @Override public String getName() { return "tile.onetwenty.chiseled_bookshelf.name"; }
    @Override public boolean hasCustomName() { return false; }
    @Override public ITextComponent getDisplayName() { return new TextComponentTranslation(getName()); }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        books = NonNullList.withSize(6, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, books);
        lastSlot = tag.getInteger("last_slot");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        ItemStackHelper.saveAllItems(tag, books);
        tag.setInteger("last_slot", lastSlot);
        return tag;
    }
}
