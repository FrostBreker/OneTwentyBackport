package fr.frostbreker.onetwenty.display;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentUtils;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

/** A block, an item or a text that commands put in the world. It has no body, and it can glide from one look to the next one. */
public abstract class EntityDisplay extends Entity {
    private static final DataParameter<NBTTagCompound> LOOK = EntityDataManager.createKey(EntityDisplay.class, DataSerializers.COMPOUND_TAG);
    /** The delay before the next look, and a number that changes to send the same delay again. */
    private static final DataParameter<Integer> DELAY = EntityDataManager.createKey(EntityDisplay.class, DataSerializers.VARINT);
    private static final DataParameter<Integer> DELAY_COUNT = EntityDataManager.createKey(EntityDisplay.class, DataSerializers.VARINT);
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

    protected EntityDisplay(Kind kind, World world) {
        super(world);
        this.kind = kind;
        this.noClip = true;
        this.setSize(0.0F, 0.0F);
        this.dataManager.set(LOOK, DisplayTags.clean(kind, new NBTTagCompound()));
        this.updateSeenBox();
    }

    public enum Kind {
        BLOCK, ITEM, TEXT
    }

    public static class OfBlock extends EntityDisplay {
        public OfBlock(World world) {
            super(Kind.BLOCK, world);
        }
    }

    public static class OfItem extends EntityDisplay {
        public OfItem(World world) {
            super(Kind.ITEM, world);
        }
    }

    public static class OfText extends EntityDisplay {
        public OfText(World world) {
            super(Kind.TEXT, world);
        }
    }

    @Override
    protected void entityInit() {
        this.dataManager.register(LOOK, new NBTTagCompound());
        this.dataManager.register(DELAY, 0);
        this.dataManager.register(DELAY_COUNT, 0);
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if (LOOK.equals(key)) {
            this.newLook = true;
            this.updateSeenBox();
        } else if (DELAY.equals(key) || DELAY_COUNT.equals(key)) {
            this.newDelay = true;
        }
    }

    @Override
    public void onUpdate() {
        Entity vehicle = this.getRidingEntity();
        if (vehicle != null && vehicle.isDead) {
            this.dismountRidingEntity();
        }
        if (!this.world.isRemote) {
            return;
        }
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;
        this.prevRotationYaw = this.rotationYaw;
        this.prevRotationPitch = this.rotationPitch;
        if (this.newDelay) {
            this.newDelay = false;
            this.start = this.ticksExisted + this.dataManager.get(DELAY);
        }
        if (this.newLook) {
            this.newLook = false;
            DisplayLook next = DisplayLook.of(this.dataManager.get(LOOK));
            this.duration = next.tag.getInteger("interpolation_duration");
            this.before = this.duration > 0 && this.now != null ? this.before == null ? this.now : this.before.towards(this.now, this.lastPart) : null;
            this.now = next;
        }
        if (this.glideSteps > 0) {
            float part = 1.0F / this.glideSteps--;
            this.setPosition(this.posX + (this.glideX - this.posX) * part, this.posY + (this.glideY - this.posY) * part, this.posZ + (this.glideZ - this.posZ) * part);
            this.rotationYaw += MathHelper.wrapDegrees(this.glideYaw - this.rotationYaw) * part;
            this.rotationPitch += (this.glidePitch - this.rotationPitch) * part;
        }
    }

    /** The look at this moment, null before the first tick. */
    @Nullable
    public DisplayLook look(float partialTicks) {
        if (this.now == null || this.before == null) {
            return this.now;
        }
        this.lastPart = MathHelper.clamp((this.ticksExisted - this.start + partialTicks) / this.duration, 0.0F, 1.0F);
        return this.before.towards(this.now, this.lastPart);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void setPositionAndRotationDirect(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        int glide = this.dataManager.get(LOOK).getInteger("teleport_duration");
        if (glide > 0) {
            this.glideSteps = glide;
            this.glideX = x;
            this.glideY = y;
            this.glideZ = z;
            this.glideYaw = yaw;
            this.glidePitch = pitch;
        } else {
            this.setPosition(x, y, z);
            this.setRotation(yaw, pitch);
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        NBTTagCompound look = DisplayTags.clean(this.kind, tag);
        if (this.kind == Kind.TEXT) {
            look.setString("text", this.resolve(look.getString("text")));
        }
        this.dataManager.set(LOOK, look);
        if (tag.hasKey("start_interpolation", 99)) {
            this.dataManager.set(DELAY, tag.getInteger("start_interpolation"));
            this.dataManager.set(DELAY_COUNT, this.dataManager.get(DELAY_COUNT) + 1);
        }
    }

    /** Fills in the scores and the names of a text. */
    private String resolve(String json) {
        if (json.isEmpty() || this.world.isRemote) {
            return json;
        }
        try {
            ITextComponent text = ITextComponent.Serializer.jsonToComponent(json);
            return text == null ? "" : ITextComponent.Serializer.componentToJson(TextComponentUtils.processComponent(this, text, this));
        } catch (Exception e) {
            OneTwentyMod.LOGGER.warn("Failed to read the text {} of a display", json, e);
            return this.dataManager.get(LOOK).getString("text");
        }
    }

    /** Lets the selectors in a text find entities. */
    @Override
    public boolean canUseCommand(int level, String command) {
        return level <= 2;
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.merge(this.dataManager.get(LOOK));
    }

    private void updateSeenBox() {
        NBTTagCompound look = this.dataManager.get(LOOK);
        float width = look.getFloat("width");
        float height = look.getFloat("height");
        this.ignoreFrustumCheck = width == 0 || height == 0;
        this.seenBox = new AxisAlignedBB(this.posX - width / 2, this.posY, this.posZ - width / 2, this.posX + width / 2, this.posY + height, this.posZ + width / 2);
    }

    @Override
    public void setPosition(double x, double y, double z) {
        super.setPosition(x, y, z);
        if (this.seenBox != null) {
            this.updateSeenBox();
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return this.seenBox;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double distance) {
        double range = this.dataManager.get(LOOK).getFloat("view_range") * 64.0D * getRenderDistanceWeight();
        return distance < range * range;
    }

    /** The color of the outline of a glowing display, -1 for the one of its team. */
    public int glowColor() {
        return this.dataManager.get(LOOK).getInteger("glow_color_override");
    }

    @Override
    public boolean replaceItemInInventory(int slot, ItemStack stack) {
        if (slot != 0 || this.kind != Kind.ITEM) {
            return false;
        }
        NBTTagCompound look = this.dataManager.get(LOOK).copy();
        look.setTag("item", stack.writeToNBT(new NBTTagCompound()));
        this.dataManager.set(LOOK, look);
        return true;
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        return false;
    }

    @Override
    public EnumPushReaction getPushReaction() {
        return EnumPushReaction.IGNORE;
    }

    @Override
    public boolean doesEntityNotTriggerPressurePlate() {
        return true;
    }

    @Override
    public boolean isImmuneToExplosions() {
        return true;
    }
}
