package fr.frostbreker.onetwenty.block.tile;

import fr.frostbreker.onetwenty.block.BlockChiseledBookshelf;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

/** The six books and the slot that was last used, which a comparator reads as 1 to 6. */
public class TileEntityChiseledBookshelf extends TileEntity implements IInventory {
    public static final int SLOTS = 6;
    private NonNullList<ItemStack> books = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
    private int lastSlot;

    /** Keep the books when only a property of the block changes. */
    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    public int getLastSlot() {
        return this.lastSlot;
    }

    private void changed(int slot) {
        this.lastSlot = slot + 1;
        this.markDirty();
        if (this.world != null) {
            IBlockState state = this.world.getBlockState(this.pos);
            this.world.notifyBlockUpdate(this.pos, state, state, 3);
        }
    }

    @Override
    public int getSizeInventory() {
        return SLOTS;
    }

    @Override
    public boolean isEmpty() {
        return this.books.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        return this.books.get(index);
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        ItemStack removed = ItemStackHelper.getAndSplit(this.books, index, count);
        if (!removed.isEmpty()) {
            this.changed(index);
        }
        return removed;
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        ItemStack removed = ItemStackHelper.getAndRemove(this.books, index);
        if (!removed.isEmpty()) {
            this.changed(index);
        }
        return removed;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        if (stack.isEmpty() || BlockChiseledBookshelf.isBook(stack)) {
            this.books.set(index, stack);
            this.changed(index);
        }
    }

    @Override
    public int getInventoryStackLimit() {
        return 1;
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return this.world.getTileEntity(this.pos) == this && player.getDistanceSqToCenter(this.pos) <= 64.0D;
    }

    @Override
    public void openInventory(EntityPlayer player) {
    }

    @Override
    public void closeInventory(EntityPlayer player) {
    }

    @Override
    public boolean isItemValidForSlot(int index, ItemStack stack) {
        return BlockChiseledBookshelf.isBook(stack) && this.books.get(index).isEmpty();
    }

    @Override
    public int getField(int id) {
        return 0;
    }

    @Override
    public void setField(int id, int value) {
    }

    @Override
    public int getFieldCount() {
        return 0;
    }

    @Override
    public void clear() {
        this.books.clear();
    }

    @Override
    public String getName() {
        return "tile.onetwenty.chiseled_bookshelf.name";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public ITextComponent getDisplayName() {
        return new TextComponentTranslation(this.getName());
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.books = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, this.books);
        this.lastSlot = tag.getInteger("last_slot");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        ItemStackHelper.saveAllItems(tag, this.books);
        tag.setInteger("last_slot", this.lastSlot);
        return tag;
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return this.writeToNBT(new NBTTagCompound());
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(this.pos, 0, this.getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity packet) {
        this.readFromNBT(packet.getNbtCompound());
        this.world.markBlockRangeForRenderUpdate(this.pos, this.pos);
    }
}
