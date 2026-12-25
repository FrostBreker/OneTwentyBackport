package fr.frostbreker.onetwenty.display;

import net.minecraft.block.material.PushReaction;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentUtils;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;

/** A block, an item or a text that commands put in the world. It has no body, and it can glide from one look to the next one. */
public class DisplayEntity extends Entity {
    private static final Logger LOGGER = LogManager.getLogger(DisplayEntity.class);
    private static final DataParameter<CompoundNBT> LOOK = EntityDataManager.defineId(DisplayEntity.class, DataSerializers.COMPOUND_TAG);
    /** The delay before the next look, and a number that changes to send the same delay again. */
    private static final DataParameter<Integer> DELAY = EntityDataManager.defineId(DisplayEntity.class, DataSerializers.INT);
    private static final DataParameter<Integer> DELAY_COUNT = EntityDataManager.defineId(DisplayEntity.class, DataSerializers.INT);
    public final Kind kind;
    private AxisAlignedBB seenBox;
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

    public DisplayEntity(Kind kind, EntityType<?> type, World level) {
        super(type, level);
        this.kind = kind;
        this.noPhysics = true;
        this.noCulling = true;
        this.entityData.set(LOOK, DisplayTags.clean(kind, new CompoundNBT()));
        this.updateSeenBox();
    }

    public enum Kind {
        BLOCK, ITEM, TEXT
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(LOOK, new CompoundNBT());
        this.entityData.define(DELAY, 0);
        this.entityData.define(DELAY_COUNT, 0);
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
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
        if (vehicle != null && vehicle.removed) {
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
            this.yRot += MathHelper.wrapDegrees(this.glideYaw - this.yRot) * part;
            this.xRot += (this.glidePitch - this.xRot) * part;
        }
    }

    /** The look at this moment, null before the first tick. */
    @Nullable
    public DisplayLook look(float partialTick) {
        if (this.now == null || this.before == null) {
            return this.now;
        }
        this.lastPart = MathHelper.clamp((this.tickCount - this.start + partialTick) / this.duration, 0.0F, 1.0F);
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
    protected void readAdditionalSaveData(CompoundNBT tag) {
        CompoundNBT look = DisplayTags.clean(this.kind, tag);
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
        if (json.isEmpty() || !(this.level instanceof net.minecraft.world.server.ServerWorld)) {
            return json;
        }
        try {
            ITextComponent text = ITextComponent.Serializer.fromJson(json);
            if (text == null) {
                return "";
            }
            CommandSource source = this.createCommandSourceStack().withPermission(2);
            return ITextComponent.Serializer.toJson(TextComponentUtils.updateForEntity(source, text, this, 0));
        } catch (Exception e) {
            LOGGER.warn("Failed to read the text {} of a display", json, e);
            return this.entityData.get(LOOK).getString("text");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT tag) {
        tag.merge(this.entityData.get(LOOK));
    }

    private void updateSeenBox() {
        CompoundNBT look = this.entityData.get(LOOK);
        float width = look.getFloat("width");
        float height = look.getFloat("height");
        this.noCulling = width == 0 || height == 0;
        this.seenBox = new AxisAlignedBB(this.getX() - width / 2, this.getY(), this.getZ() - width / 2, this.getX() + width / 2, this.getY() + height, this.getZ() + width / 2);
    }

    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);
        if (this.seenBox != null) {
            this.updateSeenBox();
        }
    }

    @Override
    public AxisAlignedBB getBoundingBoxForCulling() {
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
    public boolean setSlot(int slot, ItemStack stack) {
        if (slot != 0 || this.kind != Kind.ITEM) {
            return false;
        }
        CompoundNBT look = this.entityData.get(LOOK).copy();
        look.put("item", stack.save(new CompoundNBT()));
        this.entityData.set(LOOK, look);
        return true;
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
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
