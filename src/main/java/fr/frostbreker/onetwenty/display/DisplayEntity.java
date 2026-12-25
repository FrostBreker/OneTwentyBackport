package fr.frostbreker.onetwenty.display;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nullable;

/** A block, an item or a text that commands put in the world. It has no body, and it can glide from one look to the next one. */
public class DisplayEntity extends Entity {
    private static final Logger LOGGER = LoggerFactory.getLogger(DisplayEntity.class);
    private static final EntityDataAccessor<CompoundTag> LOOK = SynchedEntityData.defineId(DisplayEntity.class, EntityDataSerializers.COMPOUND_TAG);
    /** The delay before the next look, and a number that changes to send the same delay again. */
    private static final EntityDataAccessor<Integer> DELAY = SynchedEntityData.defineId(DisplayEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DELAY_COUNT = SynchedEntityData.defineId(DisplayEntity.class, EntityDataSerializers.INT);
    public final Kind kind;
    private AABB seenBox;
    private boolean newLook;
    private boolean newDelay;
    private long start = Integer.MIN_VALUE;
    private int duration;
    private float lastPart;
    @Nullable
    private DisplayLook before;
    @Nullable
    private DisplayLook now;
    private int glideSteps;
    private double glideX;
    private double glideY;
    private double glideZ;
    private float glideYaw;
    private float glidePitch;

    public DisplayEntity(Kind kind, EntityType<?> type, Level level) {
        super(type, level);
        this.kind = kind;
        this.noPhysics = true;
        this.noCulling = true;
        this.entityData.set(LOOK, DisplayTags.clean(kind, new CompoundTag()));
        this.updateSeenBox();
    }

    public enum Kind {
        BLOCK, ITEM, TEXT
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(LOOK, new CompoundTag());
        this.entityData.define(DELAY, 0);
        this.entityData.define(DELAY_COUNT, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (LOOK.equals(key)) {
            this.newLook = true;
            this.updateSeenBox();
        } else if (DELAY.equals(key) || DELAY_COUNT.equals(key)) {
            this.newDelay = true;
        }
    }

    @Override
    public void tick() {
        Entity vehicle = this.getVehicle();
        if (vehicle != null && vehicle.isRemoved()) {
            this.stopRiding();
        }
        if (!this.level.isClientSide) {
            return;
        }
        if (this.newDelay) {
            this.newDelay = false;
            this.start = this.tickCount + this.entityData.get(DELAY);
        }
        if (this.newLook) {
            this.newLook = false;
            DisplayLook next = DisplayLook.of(this.entityData.get(LOOK));
            this.duration = next.tag.getInt("interpolation_duration");
            this.before = this.duration > 0 && this.now != null ? this.before == null ? this.now : this.before.towards(this.now, this.lastPart) : null;
            this.now = next;
        }
        if (this.glideSteps > 0) {
            float part = 1.0F / this.glideSteps--;
            this.setPos(this.getX() + (this.glideX - this.getX()) * part, this.getY() + (this.glideY - this.getY()) * part, this.getZ() + (this.glideZ - this.getZ()) * part);
            this.setYRot(this.getYRot() + Mth.wrapDegrees(this.glideYaw - this.getYRot()) * part);
            this.setXRot(this.getXRot() + (this.glidePitch - this.getXRot()) * part);
        }
    }

    /** The look at this moment, null before the first tick. */
    @Nullable
    public DisplayLook look(float partialTick) {
        if (this.now == null || this.before == null) {
            return this.now;
        }
        this.lastPart = Mth.clamp((this.tickCount - this.start + partialTick) / this.duration, 0.0F, 1.0F);
        return this.before.towards(this.now, this.lastPart);
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        int glide = this.entityData.get(LOOK).getInt("teleport_duration");
        if (glide > 0) {
            this.glideSteps = glide;
            this.glideX = x;
            this.glideY = y;
            this.glideZ = z;
            this.glideYaw = yaw;
            this.glidePitch = pitch;
        } else {
            this.setPos(x, y, z);
            this.setRot(yaw, pitch);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        CompoundTag look = DisplayTags.clean(this.kind, tag);
        if (this.kind == Kind.TEXT) {
            look.putString("text", this.resolve(look.getString("text")));
        }
        this.entityData.set(LOOK, look);
        if (tag.contains("start_interpolation", 99)) {
            this.entityData.set(DELAY, tag.getInt("start_interpolation"));
            this.entityData.set(DELAY_COUNT, this.entityData.get(DELAY_COUNT) + 1);
        }
    }

    /** Fills in the scores and the names of a text. */
    private String resolve(String json) {
        if (json.isEmpty() || !(this.level instanceof net.minecraft.server.level.ServerLevel)) {
            return json;
        }
        try {
            Component text = Component.Serializer.fromJson(json);
            if (text == null) {
                return "";
            }
            CommandSourceStack source = this.createCommandSourceStack().withPermission(2);
            return Component.Serializer.toJson(ComponentUtils.updateForEntity(source, text, this, 0));
        } catch (Exception e) {
            LOGGER.warn("Failed to read the text {} of a display", json, e);
            return this.entityData.get(LOOK).getString("text");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.merge(this.entityData.get(LOOK));
    }

    private void updateSeenBox() {
        CompoundTag look = this.entityData.get(LOOK);
        float width = look.getFloat("width");
        float height = look.getFloat("height");
        this.noCulling = width == 0 || height == 0;
        this.seenBox = new AABB(this.getX() - width / 2, this.getY(), this.getZ() - width / 2, this.getX() + width / 2, this.getY() + height, this.getZ() + width / 2);
    }

    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);
        if (this.seenBox != null) {
            this.updateSeenBox();
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.seenBox;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double range = this.entityData.get(LOOK).getFloat("view_range") * 64.0D * getViewScale();
        return distance < range * range;
    }

    @Override
    public int getTeamColor() {
        int own = this.entityData.get(LOOK).getInt("glow_color_override");
        return own != -1 ? own : super.getTeamColor();
    }

    @Override
    public SlotAccess getSlot(int slot) {
        if (slot != 0 || this.kind != Kind.ITEM) {
            return SlotAccess.NULL;
        }
        return new SlotAccess() {
            @Override
            public ItemStack get() {
                return ItemStack.of(DisplayEntity.this.entityData.get(LOOK).getCompound("item"));
            }

            @Override
            public boolean set(ItemStack stack) {
                CompoundTag look = DisplayEntity.this.entityData.get(LOOK).copy();
                look.put("item", stack.save(new CompoundTag()));
                DisplayEntity.this.entityData.set(LOOK, look);
                return true;
            }
        };
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
