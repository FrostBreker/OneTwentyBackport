package fr.frostbreker.onetwenty.block.tile;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootTable;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Holds the sherds of a pot (back, left, right, front) and, since 1.20.3, one stack of items. */
public class TileEntityDecoratedPot extends TileEntity implements IInventory {
    public static final int SIDES = 4;
    private static final String TAG_SHERDS = "sherds";
    private static final int EVENT_WOBBLE = 1;
    private List<Item> sherds = loadSherds(new NBTTagCompound());
    private ItemStack item = ItemStack.EMPTY;
    /** What the pot of a structure will hold, decided the first time somebody looks into it. */
    @Nullable
    private ResourceLocation lootTable;
    private long lootTableSeed;
    private long wobbleStart;
    @Nullable
    private WobbleStyle wobbleStyle;

    public enum WobbleStyle {
        POSITIVE(7),
        NEGATIVE(10);

        public final int duration;

        WobbleStyle(int duration) {
            this.duration = duration;
        }
    }

    /** Keep the content when the pot cracks. */
    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    public void wobble(WobbleStyle style) {
        this.world.addBlockEvent(this.pos, this.getBlockType(), EVENT_WOBBLE, style.ordinal());
    }

    @Override
    public boolean receiveClientEvent(int id, int param) {
        if (id != EVENT_WOBBLE || param < 0 || param >= WobbleStyle.values().length) {
            return super.receiveClientEvent(id, param);
        }
        this.wobbleStart = this.world.getTotalWorldTime();
        this.wobbleStyle = WobbleStyle.values()[param];
        if (this.world.isRemote && this.wobbleStyle == WobbleStyle.POSITIVE) {
            OneTwentyMod.proxy.spawnPotDust(this.world, this.pos);
        }
        return true;
    }

    @Nullable
    public WobbleStyle getWobbleStyle() {
        return this.wobbleStyle;
    }

    /** @return from 0 to 1 while the pot wobbles */
    public float getWobbleProgress(float partialTicks) {
        return this.wobbleStyle == null ? -1.0F : (this.world.getTotalWorldTime() - this.wobbleStart + partialTicks) / this.wobbleStyle.duration;
    }

    public List<Item> getSherds() {
        return this.sherds;
    }

    /** The pot as an item, with its sherds and without what is inside. */
    public ItemStack getPotAsItem() {
        ItemStack pot = new ItemStack(ModBlocks.DECORATED_POT);
        if (this.sherds.stream().anyMatch(sherd -> sherd != Items.BRICK)) {
            pot.setTagInfo("BlockEntityTag", saveSherds(new NBTTagCompound(), this.sherds));
        }
        return pot;
    }

    public static NBTTagCompound saveSherds(NBTTagCompound tag, List<Item> sherds) {
        NBTTagList list = new NBTTagList();
        for (Item sherd : sherds) {
            list.appendTag(new NBTTagString(String.valueOf(sherd.getRegistryName())));
        }
        tag.setTag(TAG_SHERDS, list);
        return tag;
    }

    public static List<Item> loadSherds(NBTTagCompound tag) {
        List<Item> sherds = new ArrayList<>(SIDES);
        NBTTagList list = tag.getTagList(TAG_SHERDS, 8);
        for (int i = 0; i < SIDES; i++) {
            Item sherd = i < list.tagCount() ? Item.getByNameOrId(list.getStringTagAt(i)) : null;
            sherds.add(sherd == null ? Items.BRICK : sherd);
        }
        return sherds;
    }

    private void unpackLootTable() {
        if (this.lootTable != null && this.world instanceof WorldServer) {
            LootTable table = this.world.getLootTableManager().getLootTableFromLocation(this.lootTable);
            this.lootTable = null;
            Random random = this.lootTableSeed == 0L ? new Random() : new Random(this.lootTableSeed);
            table.fillInventory(this, random, new LootContext.Builder((WorldServer) this.world).build());
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.sherds = loadSherds(tag);
        this.item = tag.hasKey("item", 10) ? new ItemStack(tag.getCompoundTag("item")) : ItemStack.EMPTY;
        this.lootTable = tag.hasKey("LootTable", 8) ? new ResourceLocation(tag.getString("LootTable")) : null;
        this.lootTableSeed = tag.getLong("LootTableSeed");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        saveSherds(tag, this.sherds);
        if (this.lootTable != null) {
            tag.setString("LootTable", this.lootTable.toString());
            tag.setLong("LootTableSeed", this.lootTableSeed);
        } else if (!this.item.isEmpty()) {
            tag.setTag("item", this.item.writeToNBT(new NBTTagCompound()));
        }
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
    }

    @Override
    public int getSizeInventory() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        this.unpackLootTable();
        return this.item.isEmpty();
    }

    @Override
    public ItemStack getStackInSlot(int index) {
        this.unpackLootTable();
        return index == 0 ? this.item : ItemStack.EMPTY;
    }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        ItemStack removed = this.getStackInSlot(index).splitStack(count);
        this.markDirty();
        return removed;
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        ItemStack removed = this.getStackInSlot(index);
        this.setInventorySlotContents(index, ItemStack.EMPTY);
        return removed;
    }

    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        if (index == 0) {
            this.unpackLootTable();
            this.item = stack;
            this.markDirty();
        }
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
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
        return index == 0;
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
        this.item = ItemStack.EMPTY;
    }

    @Override
    public String getName() {
        return "tile.onetwenty.decorated_pot.name";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public ITextComponent getDisplayName() {
        return new TextComponentTranslation(this.getName());
    }
}
