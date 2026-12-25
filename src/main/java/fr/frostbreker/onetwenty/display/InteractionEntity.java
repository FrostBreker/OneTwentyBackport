package fr.frostbreker.onetwenty.display;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nullable;

/** An invisible box that remembers who hit it last and who used it last, for maps and data packs. */
public class InteractionEntity extends Entity {
    private static final DataParameter<Float> WIDTH = EntityDataManager.defineId(InteractionEntity.class, DataSerializers.FLOAT);
    private static final DataParameter<Float> HEIGHT = EntityDataManager.defineId(InteractionEntity.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> RESPONSE = EntityDataManager.defineId(InteractionEntity.class, DataSerializers.BOOLEAN);
    /** The player and the time of the last hit and of the last use, as they are saved. */
    @Nullable
    private CompoundNBT attack;
    @Nullable
    private CompoundNBT interaction;

    public InteractionEntity(EntityType<?> type, World level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(WIDTH, 1.0F);
        this.entityData.define(HEIGHT, 1.0F);
        this.entityData.define(RESPONSE, false);
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT tag) {
        if (tag.contains("width", 99)) {
            this.entityData.set(WIDTH, tag.getFloat("width"));
        }
        if (tag.contains("height", 99)) {
            this.entityData.set(HEIGHT, tag.getFloat("height"));
        }
        this.attack = tag.getCompound("attack").hasUUID("player") ? tag.getCompound("attack").copy() : null;
        this.interaction = tag.getCompound("interaction").hasUUID("player") ? tag.getCompound("interaction").copy() : null;
        this.entityData.set(RESPONSE, tag.getBoolean("response"));
        this.setBoundingBox(this.makeBoundingBox());
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT tag) {
        tag.putFloat("width", this.entityData.get(WIDTH));
        tag.putFloat("height", this.entityData.get(HEIGHT));
        if (this.attack != null) {
            tag.put("attack", this.attack.copy());
        }
        if (this.interaction != null) {
            tag.put("interaction", this.interaction.copy());
        }
        tag.putBoolean("response", this.entityData.get(RESPONSE));
    }

    private CompoundNBT by(PlayerEntity player) {
        CompoundNBT tag = new CompoundNBT();
        tag.putUUID("player", player.getUUID());
        tag.putLong("timestamp", this.level.getGameTime());
        return tag;
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (!(attacker instanceof PlayerEntity)) {
            return false;
        }
        this.attack = this.by((PlayerEntity) attacker);
        if (attacker instanceof ServerPlayerEntity) {
            CriteriaTriggers.PLAYER_HURT_ENTITY.trigger((ServerPlayerEntity) attacker, this, DamageSource.GENERIC, 1.0F, 1.0F, false);
        }
        return !this.entityData.get(RESPONSE);
    }

    @Override
    public ActionResultType interact(PlayerEntity player, Hand hand) {
        if (this.level.isClientSide) {
            return this.entityData.get(RESPONSE) ? ActionResultType.SUCCESS : ActionResultType.CONSUME;
        }
        this.interaction = this.by(player);
        return ActionResultType.CONSUME;
    }

    /** The player of the last hit, or of the last use. */
    @Nullable
    public LivingEntity last(boolean hit) {
        CompoundNBT tag = hit ? this.attack : this.interaction;
        return tag == null ? null : this.level.getPlayerByUUID(tag.getUUID("player"));
    }

    @Override
    public void tick() {
    }

    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        super.onSyncedDataUpdated(key);
        if (WIDTH.equals(key) || HEIGHT.equals(key)) {
            this.setBoundingBox(this.makeBoundingBox());
        }
    }

    @Override
    public EntitySize getDimensions(Pose pose) {
        return EntitySize.scalable(this.entityData.get(WIDTH), this.entityData.get(HEIGHT));
    }

    private AxisAlignedBB makeBoundingBox() {
        return this.getDimensions(Pose.STANDING).makeBoundingBox(this.position());
    }

    @Override
    public void setPos(double x, double y, double z) {
        super.setPos(x, y, z);
        if (this.entityData != null) {
            this.setBoundingBox(this.makeBoundingBox());
        }
    }

    @Override
    public boolean isPickable() {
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
