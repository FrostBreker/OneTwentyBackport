package fr.frostbreker.onetwenty.entity.custom;

import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.IStringSerializable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.block.Block;

import java.util.function.IntFunction;
import java.util.function.Supplier;

public class ModBoatEntity extends BoatEntity {
    private static final DataParameter<Integer> DATA_ID_TYPE =
            EntityDataManager.defineId(ModBoatEntity.class, DataSerializers.INT);

    public ModBoatEntity(EntityType<? extends BoatEntity> entityType, World level) {
        super(entityType, level);
    }

    public ModBoatEntity(World level, double x, double y, double z) {
        this(ModEntityTypes.MOD_BOAT.get(), level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    public Item getDropItem() {
        return getModVariant() == Type.BAMBOO ? ModItems.BAMBOO_RAFT.get() : ModItems.CHERRY_BOAT.get();
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.getModVariant() == Type.BAMBOO ? 0.25D : -0.1D;
    }

    /** A boat that breaks in a fall drops the planks of its own wood; the vanilla type of this entity is always oak. */
    @Override
    public net.minecraft.entity.item.ItemEntity spawnAtLocation(net.minecraft.util.IItemProvider item) {
        return super.spawnAtLocation(item.asItem() == net.minecraft.item.Items.OAK_PLANKS ? this.getModVariant().getPlanks() : item);
    }

    public void setVariant(Type variant) {
        this.entityData.set(DATA_ID_TYPE, variant.ordinal());
    }

    public Type getModVariant() {
        return Type.byId(this.entityData.get(DATA_ID_TYPE));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ID_TYPE, Type.CHERRY.ordinal());
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT tag) {
        tag.putString("Type", this.getModVariant().getSerializedName());
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT tag) {
        if (tag.contains("Type", 8)) {
            this.setVariant(Type.byName(tag.getString("Type")));
        }
    }

    public enum Type implements IStringSerializable {
        CHERRY(ModBlocks.CHERRY_PLANKS, "cherry"),
        BAMBOO(ModBlocks.BAMBOO_PLANKS, "bamboo");

        private final String name;
        private final Supplier<Block> planks;

        Type(Supplier<Block> planks, String name) {
            this.name = name;
            this.planks = planks;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public String getName() {
            return this.name;
        }

        public Block getPlanks() {
            return this.planks.get();
        }

        @Override
        public String toString() {
            return this.name;
        }

        public static Type byId(int id) {
            Type[] values = values();
            if (id < 0 || id >= values.length) {
                return CHERRY;
            }
            return values[id];
        }

        public static Type byName(String name) {
            for (Type type : values()) {
                if (type.getName().equals(name)) {
                    return type;
                }
            }
            return CHERRY;
        }
    }

    /** The vanilla spawn packet of this version only knows the vanilla entity types. */
    @Override
    public net.minecraft.network.IPacket<?> getAddEntityPacket() {
        return net.minecraftforge.fml.network.NetworkHooks.getEntitySpawningPacket(this);
    }
}
