package fr.frostbreker.onetwenty.entity;

import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ITeleporter;

/** The boats of this mod with a chest behind the only seat. */
public class EntityChestBoat120 extends EntityBoat120 implements IInventory {
    private final InventoryBasic inventory = new InventoryBasic("container.chest", false, 27);
    private boolean dropContents = true;

    public EntityChestBoat120(World worldIn) {
        super(worldIn);
    }

    public EntityChestBoat120(World worldIn, double x, double y, double z) {
        super(worldIn, x, y, z);
    }

    /** A second click, or one while sneaking, opens the chest. */
    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (!player.isSneaking() && this.canFitPassenger(player)) {
            return super.processInitialInteract(player, hand);
        }
        if (!this.world.isRemote) {
            player.displayGUIChest(this);
        }
        return true;
    }

    @Override
    protected boolean canFitPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    /** The rider sits in front of the chest. */
    @Override
    public void updatePassenger(Entity passenger) {
        super.updatePassenger(passenger);
        if (this.isPassenger(passenger)) {
            float yaw = this.rotationYaw * (float) (Math.PI / 180.0D);
            passenger.setPosition(passenger.posX - MathHelper.sin(yaw) * 0.15F, passenger.posY, passenger.posZ + MathHelper.cos(yaw) * 0.15F);
        }
    }

    @Override
    public void setDead() {
        if (this.dropContents && !this.isDead && !this.world.isRemote) {
            InventoryHelper.dropInventoryItems(this.world, this, this);
        }
        super.setDead();
    }

    /** The boat that arrives in the other dimension holds the items. */
    @Override
    public Entity changeDimension(int dimension, ITeleporter teleporter) {
        this.dropContents = false;
        return super.changeDimension(dimension, teleporter);
    }

    @Override
    public Item getItemBoat() {
        return this.isRaft() ? ModItems.BAMBOO_CHEST_RAFT : ModItems.CHERRY_CHEST_BOAT;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < this.inventory.getSizeInventory(); i++) {
            ItemStack stack = this.inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                NBTTagCompound slot = new NBTTagCompound();
                slot.setByte("Slot", (byte) i);
                stack.writeToNBT(slot);
                list.appendTag(slot);
            }
        }
        compound.setTag("Items", list);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        NBTTagList list = compound.getTagList("Items", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound slot = list.getCompoundTagAt(i);
            int idx = slot.getByte("Slot") & 255;
            if (idx < this.inventory.getSizeInventory()) {
                this.inventory.setInventorySlotContents(idx, new ItemStack(slot));
            }
        }
    }

    // --- the chest, also for the hoppers ---

    @Override
    public int getSizeInventory() {
        return this.inventory.getSizeInventory();
    }

    @Override
    public boolean isEmpty() {
        return this.inventory.isEmpty();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.inventory.getStackInSlot(slot);
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        return this.inventory.decrStackSize(slot, count);
    }

    @Override
    public ItemStack removeStackFromSlot(int slot) {
        return this.inventory.removeStackFromSlot(slot);
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        this.inventory.setInventorySlotContents(slot, stack);
    }

    @Override
    public int getInventoryStackLimit() {
        return this.inventory.getInventoryStackLimit();
    }

    @Override
    public void markDirty() {
        this.inventory.markDirty();
    }

    @Override
    public boolean isUsableByPlayer(EntityPlayer player) {
        return !this.isDead && player.getDistanceSq(this) <= 64.0D;
    }

    @Override
    public void openInventory(EntityPlayer player) {
    }

    @Override
    public void closeInventory(EntityPlayer player) {
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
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
        this.inventory.clear();
    }
}
