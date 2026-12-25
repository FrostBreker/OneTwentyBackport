package fr.frostbreker.onetwenty.objects.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Holds the sherds of a pot and, since 1.20.3, one stack of items. */
public class DecoratedPotBlockEntity extends BlockEntity implements net.minecraft.world.Container {
    public static final String TAG_SHERDS = "sherds";
    private List<Item> sherds = new ArrayList<>(List.of(Items.BRICK, Items.BRICK, Items.BRICK, Items.BRICK));

    public DecoratedPotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DECORATED_POT.get(), pos, state);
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
        if (this.lootTable != null && this.level instanceof ServerLevel) {
            LootTable table = this.level.getServer().getLootTables().get(this.lootTable);
            this.lootTable = null;
            LootContext.Builder loot = new LootContext.Builder((ServerLevel) this.level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition)).withOptionalRandomSeed(this.lootTableSeed);
            table.fill(this, loot.create(LootContextParamSets.CHEST));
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
    public boolean stillValid(Player player) {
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
        CompoundTag tag = new CompoundTag();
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
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (this.lootTable != null) {
            tag.putString("LootTable", this.lootTable.toString());
            tag.putLong("LootTableSeed", this.lootTableSeed);
        } else if (!this.item.isEmpty()) {
            tag.put("item", this.item.save(new CompoundTag()));
        }
        saveSherds(tag, this.sherds);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.sherds = loadSherds(tag);
        this.item = ItemStack.of(tag.getCompound("item"));
        this.lootTable = tag.contains("LootTable", 8) ? ResourceLocation.tryParse(tag.getString("LootTable")) : null;
        this.lootTableSeed = tag.getLong("LootTableSeed");
    }

    public static void saveSherds(CompoundTag tag, List<Item> sherds) {
        ListTag listTag = new ListTag();
        for (Item item : sherds) {
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
            listTag.add(StringTag.valueOf(key != null ? key.toString() : "minecraft:brick"));
        }
        tag.put(TAG_SHERDS, listTag);
    }

    public static List<Item> loadSherds(CompoundTag tag) {
        List<Item> result = new ArrayList<>(4);
        if (tag.contains(TAG_SHERDS, Tag.TAG_LIST)) {
            ListTag listTag = tag.getList(TAG_SHERDS, Tag.TAG_STRING);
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
