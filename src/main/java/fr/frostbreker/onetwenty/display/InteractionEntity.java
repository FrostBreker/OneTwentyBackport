package fr.frostbreker.onetwenty.display;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;

/** An invisible box that remembers who hit it last and who used it last, for maps and data packs. */
public class InteractionEntity extends Entity {
    private static final EntityDataAccessor<Float> WIDTH = SynchedEntityData.defineId(InteractionEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(InteractionEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> RESPONSE = SynchedEntityData.defineId(InteractionEntity.class, EntityDataSerializers.BOOLEAN);
    /** The player and the time of the last hit and of the last use, as they are saved. */
    @Nullable
    private CompoundTag attack;
    @Nullable
    private CompoundTag interaction;

    public InteractionEntity(EntityType<?> type, Level level) {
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
    protected void readAdditionalSaveData(CompoundTag tag) {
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
    protected void addAdditionalSaveData(CompoundTag tag) {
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

    private CompoundTag by(Player player) {
        CompoundTag tag = new CompoundTag();
        tag.putUUID("player", player.getUUID());
        tag.putLong("timestamp", this.level.getGameTime());
        return tag;
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (!(attacker instanceof Player)) {
            return false;
        }
        this.attack = this.by((Player) attacker);
        if (attacker instanceof ServerPlayer) {
            CriteriaTriggers.PLAYER_HURT_ENTITY.trigger((ServerPlayer) attacker, this, DamageSource.GENERIC, 1.0F, 1.0F, false);
        }
        return !this.entityData.get(RESPONSE);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.level.isClientSide) {
            return this.entityData.get(RESPONSE) ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        this.interaction = this.by(player);
        return InteractionResult.CONSUME;
    }

    /** The player of the last hit, or of the last use. */
    @Nullable
    public LivingEntity last(boolean hit) {
        CompoundTag tag = hit ? this.attack : this.interaction;
        return tag == null ? null : this.level.getPlayerByUUID(tag.getUUID("player"));
    }

    @Override
    public void tick() {
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (WIDTH.equals(key) || HEIGHT.equals(key)) {
            this.setBoundingBox(this.makeBoundingBox());
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(this.entityData.get(WIDTH), this.entityData.get(HEIGHT));
    }

    @Override
    protected AABB makeBoundingBox() {
        return this.getDimensions(Pose.STANDING).makeBoundingBox(this.position());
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
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
