package fr.frostbreker.onetwenty.entity.custom;

import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.monster.piglin.PiglinTasks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** Cherry chest boat and bamboo chest raft: the vanilla 1.19 chest boat does not exist in this version. */
public class ModChestBoatEntity extends ModBoatEntity implements IInventory, INamedContainerProvider {
    private static final int CONTAINER_SIZE = 27;
    private NonNullList<ItemStack> itemStacks = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);

    public ModChestBoatEntity(EntityType<? extends ModChestBoatEntity> type, World level) {
        super(type, level);
    }

    public ModChestBoatEntity(World level, double x, double y, double z) {
        this(ModEntityTypes.MOD_CHEST_BOAT.get(), level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty() && !this.isEyeInFluid(FluidTags.WATER);
    }

    @Override
    public void positionRider(Entity passenger) {
        if (this.hasPassenger(passenger)) {
            float xOffset = 0.15F;
            float yOffset = (float) ((this.removed ? 0.01D : this.getPassengersRidingOffset()) + passenger.getMyRidingOffset());
            Vector3d vec = (new Vector3d(xOffset, 0.0D, 0.0D))
                    .yRot(-this.yRot * ((float) Math.PI / 180F) - ((float) Math.PI / 2F));
            passenger.setPos(this.getX() + vec.x, this.getY() + yOffset, this.getZ() + vec.z);
            passenger.yRot += this.yRot - this.yRotO;
            passenger.setYHeadRot(passenger.getYHeadRot() + this.yRot - this.yRotO);
            this.clampRotation(passenger);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        ItemStackHelper.saveAllItems(tag, this.itemStacks);
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.itemStacks = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
        ItemStackHelper.loadAllItems(tag, this.itemStacks);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !this.level.isClientSide && this.removed && this.level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            InventoryHelper.dropContents(this.level, this, this);
            if (source.getDirectEntity() instanceof PlayerEntity) {
                PiglinTasks.angerNearbyPiglins((PlayerEntity) source.getDirectEntity(), true);
            }
        }
        return result;
    }

    @Override
    public ActionResultType interact(PlayerEntity player, Hand hand) {
        if (this.canAddPassenger(player) && !player.isSecondaryUseActive()) {
            return super.interact(player, hand);
        }
        if (!this.level.isClientSide) {
            this.openChestMenu(player);
        }
        return ActionResultType.sidedSuccess(this.level.isClientSide);
    }

    public void openChestMenu(PlayerEntity player) {
        player.openMenu(this);
        if (!player.level.isClientSide) {
            PiglinTasks.angerNearbyPiglins(player, true);
        }
    }

    @Override
    public Item getDropItem() {
        return this.getModVariant() == Type.BAMBOO ? ModItems.BAMBOO_CHEST_RAFT.get() : ModItems.CHERRY_CHEST_BOAT.get();
    }

    @Override
    public int getContainerSize() {
        return CONTAINER_SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.itemStacks) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.itemStacks.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return ItemStackHelper.removeItem(this.itemStacks, slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = this.itemStacks.get(slot);
        if (stack.isEmpty()) return ItemStack.EMPTY;
        this.itemStacks.set(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.itemStacks.set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return !this.removed && this.position().closerThan(player.position(), 8.0D);
    }

    @Override
    public void clearContent() {
        this.itemStacks.clear();
    }

    @Nullable
    @Override
    public Container createMenu(int containerId, PlayerInventory playerInventory, PlayerEntity player) {
        return ChestContainer.threeRows(containerId, playerInventory, this);
    }
}
