package fr.frostbreker.onetwenty.display;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** An invisible box that remembers who hit it last and who used it last, for maps and commands. */
public class EntityInteraction extends Entity {
    private static final DataParameter<Float> WIDTH = EntityDataManager.createKey(EntityInteraction.class, DataSerializers.FLOAT);
    private static final DataParameter<Float> HEIGHT = EntityDataManager.createKey(EntityInteraction.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> RESPONSE = EntityDataManager.createKey(EntityInteraction.class, DataSerializers.BOOLEAN);
    /** The player and the time of the last hit and of the last use, as they are saved. */
    @Nullable
    private NBTTagCompound attack;
    @Nullable
    private NBTTagCompound interaction;

    public EntityInteraction(World world) {
        super(world);
        this.noClip = true;
        this.setSize(1.0F, 1.0F);
    }

    @Override
    protected void entityInit() {
        this.dataManager.register(WIDTH, 1.0F);
        this.dataManager.register(HEIGHT, 1.0F);
        this.dataManager.register(RESPONSE, false);
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound tag) {
        if (tag.hasKey("width", 99)) {
            this.dataManager.set(WIDTH, tag.getFloat("width"));
        }
        if (tag.hasKey("height", 99)) {
            this.dataManager.set(HEIGHT, tag.getFloat("height"));
        }
        this.updateSize();
        this.attack = tag.hasKey("attack", 10) ? tag.getCompoundTag("attack") : null;
        this.interaction = tag.hasKey("interaction", 10) ? tag.getCompoundTag("interaction") : null;
        this.dataManager.set(RESPONSE, tag.getBoolean("response"));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound tag) {
        tag.setFloat("width", this.dataManager.get(WIDTH));
        tag.setFloat("height", this.dataManager.get(HEIGHT));
        if (this.attack != null) {
            tag.setTag("attack", this.attack.copy());
        }
        if (this.interaction != null) {
            tag.setTag("interaction", this.interaction.copy());
        }
        tag.setBoolean("response", this.dataManager.get(RESPONSE));
    }

    private NBTTagCompound by(EntityPlayer player) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setUniqueId("player", player.getUniqueID());
        tag.setLong("timestamp", this.world.getTotalWorldTime());
        return tag;
    }

    /** True ends the hit here: no sound of a blow. */
    @Override
    public boolean hitByEntity(Entity attacker) {
        if (!(attacker instanceof EntityPlayer)) {
            return false;
        }
        this.attack = this.by((EntityPlayer) attacker);
        if (attacker instanceof EntityPlayerMP) {
            CriteriaTriggers.PLAYER_HURT_ENTITY.trigger((EntityPlayerMP) attacker, this, DamageSource.GENERIC, 1.0F, 1.0F, false);
        }
        return !this.dataManager.get(RESPONSE);
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (this.world.isRemote) {
            return this.dataManager.get(RESPONSE);
        }
        this.interaction = this.by(player);
        return true;
    }

    @Override
    public void onUpdate() {
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if (WIDTH.equals(key) || HEIGHT.equals(key)) {
            this.updateSize();
        }
    }

    /** The game moves the box when it grows, so the box is put back around the entity. */
    private void updateSize() {
        this.width = this.dataManager.get(WIDTH);
        this.height = this.dataManager.get(HEIGHT);
        this.setPosition(this.posX, this.posY, this.posZ);
    }

    @Override
    public boolean canBeCollidedWith() {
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
