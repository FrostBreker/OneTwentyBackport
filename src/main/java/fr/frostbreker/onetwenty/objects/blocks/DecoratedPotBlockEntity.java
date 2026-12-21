package fr.frostbreker.onetwenty.objects.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public class DecoratedPotBlockEntity extends BlockEntity {
    public static final String TAG_SHERDS = "sherds";
    private List<Item> sherds = new ArrayList<>(List.of(Items.BRICK, Items.BRICK, Items.BRICK, Items.BRICK));

    public DecoratedPotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DECORATED_POT.get(), pos, state);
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
        saveSherds(tag, this.sherds);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.sherds = loadSherds(tag);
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
