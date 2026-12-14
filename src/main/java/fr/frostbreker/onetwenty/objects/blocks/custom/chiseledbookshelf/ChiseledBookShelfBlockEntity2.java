package fr.frostbreker.onetwenty.objects.blocks.custom.chiseledbookshelf;

import org.apache.logging.log4j.LogManager;
import fr.frostbreker.onetwenty.objects.blocks.ModBlockEntities;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.NonNullList;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tags.ItemTags;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.state.BooleanProperty;
import org.apache.logging.log4j.Logger;

import java.util.Objects;
import java.util.function.Predicate;

public class ChiseledBookShelfBlockEntity2 extends TileEntity implements IInventory {
    public static final int MAX_BOOKS_IN_STORAGE = 6;
    private static final Logger LOGGER = LogManager.getLogger();
    private final NonNullList<ItemStack> items = NonNullList.withSize(6, ItemStack.EMPTY);
    private int lastInteractedSlot = -1;

    public ChiseledBookShelfBlockEntity2() {
        super(ModBlockEntities.CHISELED_BOOKSHELF.get());
    }

    private void updateState(int p_261806_) {
        if (p_261806_ >= 0 && p_261806_ < 6) {
            this.lastInteractedSlot = p_261806_;
            BlockState blockstate = this.getBlockState();

            for(int i = 0; i < ChiseledBookShelfBlock2.SLOT_OCCUPIED_PROPERTIES.size(); ++i) {
                boolean flag = !this.getItem(i).isEmpty();
                BooleanProperty booleanproperty = ChiseledBookShelfBlock2.SLOT_OCCUPIED_PROPERTIES.get(i);
                blockstate = blockstate.setValue(booleanproperty, Boolean.valueOf(flag));
            }

            Objects.requireNonNull(this.level).setBlock(this.worldPosition, blockstate, 3);
            this.setChanged();
        } else {
            LOGGER.error("Expected slot 0-5, got {}", (int)p_261806_);
        }
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.items.clear();
        ItemStackHelper.loadAllItems(tag, this.items);
        this.lastInteractedSlot = tag.getInt("last_interacted_slot");
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        ItemStackHelper.saveAllItems(tag, this.items, true);
        tag.putInt("last_interacted_slot", this.lastInteractedSlot);
        return tag;
    }

    public int count() {
        return (int)this.items.stream().filter(s -> !s.isEmpty()).count();
    }

    public void clearContent() {
        this.items.clear();
    }

    public int getContainerSize() {
        return 6;
    }

    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    public ItemStack getItem(int p_256203_) {
        return this.items.get(p_256203_);
    }

    public ItemStack removeItem(int p_255828_, int p_255673_) {
        ItemStack itemstack = this.items.get(p_255828_);
        this.items.set(p_255828_, ItemStack.EMPTY);
        if (!itemstack.isEmpty()) {
            this.updateState(p_255828_);
        }

        return itemstack;
    }

    public ItemStack removeItemNoUpdate(int p_255874_) {
        return this.removeItem(p_255874_, 1);
    }

    public void setItem(int p_256610_, ItemStack itemStack) {
        if (itemStack.getItem().is(ItemTags.LECTERN_BOOKS) || itemStack.getItem() == Items.BOOK || itemStack.getItem() == Items.ENCHANTED_BOOK) {
            this.items.set(p_256610_, itemStack);
            this.updateState(p_256610_);
        }

    }

    public int getMaxStackSize() {
        return 1;
    }

    public boolean stillValid(PlayerEntity p_256481_) {
        if (this.level == null) {
            return false;
        } else if (this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        } else {
            return !(p_256481_.distanceToSqr((double)this.worldPosition.getX() + 0.5D, (double)this.worldPosition.getY() + 0.5D, (double)this.worldPosition.getZ() + 0.5D) > 64.0D);
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return (stack.getItem().is(ItemTags.LECTERN_BOOKS) || stack.getItem() == Items.BOOK || stack.getItem() == Items.ENCHANTED_BOOK)
                && this.getItem(slot).isEmpty();
    }

    public int getLastInteractedSlot() {
        return this.lastInteractedSlot;
    }
}