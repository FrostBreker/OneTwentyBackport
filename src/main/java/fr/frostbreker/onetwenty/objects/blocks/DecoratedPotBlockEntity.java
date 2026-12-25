package fr.frostbreker.onetwenty.objects.blocks;

import com.google.common.collect.ImmutableList;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootParameterSets;
import net.minecraft.loot.LootParameters;
import net.minecraft.loot.LootTable;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Holds the sherds of a pot and, since 1.20.3, one stack of items. */
public class DecoratedPotBlockEntity extends TileEntity implements net.minecraft.inventory.IInventory {
    public static final String TAG_SHERDS = "sherds";
    private List<Item> sherds = new ArrayList<>(ImmutableList.of(Items.BRICK, Items.BRICK, Items.BRICK, Items.BRICK));

    public DecoratedPotBlockEntity() {
        super(ModBlockEntities.DECORATED_POT.get());
    }

    private static final int EVENT_POT_WOBBLES = 1;
    private ItemStack item = ItemStack.EMPTY;
    /** What the pot of a structure will hold, decided the first time somebody looks into it. */
    @Nullable
    private ResourceLocation lootTable;
    private long lootTableSeed;
    public long wobbleStartedAtTick;
    @Nullable
    public WobbleStyle lastWobbleStyle;

    public enum WobbleStyle {
        POSITIVE(7),
        NEGATIVE(10);

        public final int duration;

        WobbleStyle(int duration) {
            this.duration = duration;
        }
    }

    public void wobble(WobbleStyle style) {
        if (this.level != null && !this.level.isClientSide) {
            this.level.blockEvent(this.worldPosition, this.getBlockState().getBlock(), EVENT_POT_WOBBLES, style.ordinal());
        }
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (this.level != null && id == EVENT_POT_WOBBLES && param >= 0 && param < WobbleStyle.values().length) {
            this.wobbleStartedAtTick = this.level.getGameTime();
            this.lastWobbleStyle = WobbleStyle.values()[param];
            return true;
        }
        return super.triggerEvent(id, param);
    }

    private void unpackLootTable() {
        if (this.lootTable != null && this.level instanceof ServerWorld) {
            LootTable table = this.level.getServer().getLootTables().get(this.lootTable);
            this.lootTable = null;
            LootContext.Builder loot = new LootContext.Builder((ServerWorld) this.level).withParameter(LootParameters.ORIGIN, Vector3d.atCenterOf(this.worldPosition)).withOptionalRandomSeed(this.lootTableSeed);
            table.fill(this, loot.create(LootParameterSets.CHEST));
        }
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        this.unpackLootTable();
        return this.item.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        this.unpackLootTable();
        return slot == 0 ? this.item : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        this.unpackLootTable();
        ItemStack removed = slot == 0 ? this.item.split(count) : ItemStack.EMPTY;
        if (!removed.isEmpty()) {
            this.setChanged();
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack removed = this.getItem(slot);
        if (slot == 0) {
            this.item = ItemStack.EMPTY;
        }
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.unpackLootTable();
        if (slot == 0) {
            this.item = stack;
            this.setChanged();
        }
    }

    @Override
    public boolean stillValid(PlayerEntity player) {
        return this.level != null && this.level.getBlockEntity(this.worldPosition) == this
                && player.distanceToSqr(this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 0.5D, this.worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    @Override
    public void clearContent() {
        this.item = ItemStack.EMPTY;
    }

    /** The pot as an item, with its sherds and without what is inside. */
    public ItemStack getPotAsItem() {
        ItemStack pot = new ItemStack(fr.frostbreker.onetwenty.init.ModBlocks.DECORATED_POT.get());
        CompoundNBT tag = new CompoundNBT();
        saveSherds(tag, this.sherds);
        pot.getOrCreateTag().put("BlockEntityTag", tag);
        return pot;
    }

    public List<Item> getSherds() {
        return this.sherds;
    }

    public void setSherds(List<Item> sherds) {
        this.sherds = new ArrayList<>(sherds);
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    // Client sync: the renderer draws the sherds, so the client needs them on chunk load and on change.
    @Override
    public CompoundNBT getUpdateTag() {
        return this.save(new CompoundNBT());
    }

    @Override
    public SUpdateTileEntityPacket getUpdatePacket() {
        return new SUpdateTileEntityPacket(this.worldPosition, 0, this.getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SUpdateTileEntityPacket packet) {
        this.load(this.getBlockState(), packet.getTag());
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        if (this.lootTable != null) {
            tag.putString("LootTable", this.lootTable.toString());
            tag.putLong("LootTableSeed", this.lootTableSeed);
        } else if (!this.item.isEmpty()) {
            tag.put("item", this.item.save(new CompoundNBT()));
        }
        saveSherds(tag, this.sherds);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.sherds = loadSherds(tag);
        this.item = ItemStack.of(tag.getCompound("item"));
        this.lootTable = tag.contains("LootTable", 8) ? ResourceLocation.tryParse(tag.getString("LootTable")) : null;
        this.lootTableSeed = tag.getLong("LootTableSeed");
    }

    public static void saveSherds(CompoundNBT tag, List<Item> sherds) {
        ListNBT listTag = new ListNBT();
        for (Item item : sherds) {
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
            listTag.add(StringNBT.valueOf(key != null ? key.toString() : "minecraft:brick"));
        }
        tag.put(TAG_SHERDS, listTag);
    }

    public static List<Item> loadSherds(CompoundNBT tag) {
        List<Item> result = new ArrayList<>(4);
        if (tag.contains(TAG_SHERDS, net.minecraftforge.common.util.Constants.NBT.TAG_LIST)) {
            ListNBT listTag = tag.getList(TAG_SHERDS, net.minecraftforge.common.util.Constants.NBT.TAG_STRING);
            for (int i = 0; i < Math.min(4, listTag.size()); i++) {
                ResourceLocation id = ResourceLocation.tryParse(listTag.getString(i));
                Item item = id != null ? ForgeRegistries.ITEMS.getValue(id) : Items.BRICK;
                result.add(item != null ? item : Items.BRICK);
            }
        }
        while (result.size() < 4) {
            result.add(Items.BRICK);
        }
        return result;
    }
}
