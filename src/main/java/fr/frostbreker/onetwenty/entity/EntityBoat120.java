package fr.frostbreker.onetwenty.entity;

import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.World;

/** The cherry boat and the bamboo raft. */
public class EntityBoat120 extends EntityBoat {
    private static final DataParameter<Boolean> RAFT = EntityDataManager.createKey(EntityBoat120.class, DataSerializers.BOOLEAN);
    private static final String TAG_RAFT = "Raft";

    public EntityBoat120(World world) {
        super(world);
    }

    public EntityBoat120(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(RAFT, false);
    }

    /** @return true for bamboo, false for cherry */
    public boolean isRaft() {
        return this.dataManager.get(RAFT);
    }

    public void setRaft(boolean raft) {
        this.dataManager.set(RAFT, raft);
    }

    /** A raft has no hull to sit in. */
    @Override
    public double getMountedYOffset() {
        return this.isRaft() ? 0.25D : super.getMountedYOffset();
    }

    /** A boat broken by a fall leaves planks of its own wood. */
    @Override
    public EntityItem entityDropItem(ItemStack stack, float offsetY) {
        if (stack.getItem() == Item.getItemFromBlock(Blocks.PLANKS)) {
            stack = new ItemStack(this.isRaft() ? ModBlocks.BAMBOO_PLANKS : ModBlocks.CHERRY_PLANKS, stack.getCount());
        }
        return super.entityDropItem(stack, offsetY);
    }

    @Override
    public Item getItemBoat() {
        return this.isRaft() ? ModItems.BAMBOO_RAFT : ModItems.CHERRY_BOAT;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean(TAG_RAFT, this.isRaft());
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setRaft(tag.getBoolean(TAG_RAFT));
    }
}
