package fr.frostbreker.onetwenty.objects.blocks;

import com.google.common.collect.ImmutableList;

import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.StringNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SUpdateTileEntityPacket;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public class DecoratedPotBlockEntity extends TileEntity {
    public static final String TAG_SHERDS = "sherds";
    private List<Item> sherds = new ArrayList<>(ImmutableList.of(Items.BRICK, Items.BRICK, Items.BRICK, Items.BRICK));

    public DecoratedPotBlockEntity() {
        super(ModBlockEntities.DECORATED_POT.get());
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
        saveSherds(tag, this.sherds);
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.sherds = loadSherds(tag);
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
