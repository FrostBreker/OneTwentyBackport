package fr.frostbreker.onetwenty.entity.custom;

import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import fr.frostbreker.onetwenty.entity.ai.IdleGoal;
import fr.frostbreker.onetwenty.entity.ai.PanicAwhileGoal;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** The Camel: carries two riders, sits down and stands up, dashes forward instead of jumping. */
public class CamelEntity extends AbstractHorse {
    public static final int DASH_COOLDOWN = 55;
    private static final int SIT_DOWN_TICKS = 40;
    private static final int STAND_UP_TICKS = 52;
    private static final float SITTING_HEIGHT_DIFFERENCE = 1.43F;
    private static final UUID SPRINT_ID = UUID.fromString("5b0f3a2e-6c1d-4a49-9a3d-7f1f2b7c0c11");
    private static final EntityDataAccessor<Boolean> DATA_DASHING = SynchedEntityData.defineId(CamelEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SITTING = SynchedEntityData.defineId(CamelEntity.class, EntityDataSerializers.BOOLEAN);
    /** The game time of the last change of pose, as an int: only differences count. */
    private static final EntityDataAccessor<Integer> DATA_POSE_CHANGE_TICK = SynchedEntityData.defineId(CamelEntity.class, EntityDataSerializers.INT);

    public final AnimationState sitAnimationState = new AnimationState();
    public final AnimationState sitPoseAnimationState = new AnimationState();
    public final AnimationState sitUpAnimationState = new AnimationState();
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState dashAnimationState = new AnimationState();
    private int dashCooldown;
    private int idleAnimationTimeout;
    private PanicAwhileGoal panicGoal;

    public CamelEntity(EntityType<? extends AbstractHorse> type, Level level) {
        super(type, level);
        this.maxUpStep = 1.5F;
        this.moveControl = new CamelMoveControl();
        this.getNavigation().setCanFloat(true);
        this.setPathfindingMalus(BlockPathTypes.FENCE, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBaseHorseAttributes()
                .add(Attributes.MAX_HEALTH, 32.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.09D)
                .add(Attributes.JUMP_STRENGTH, 0.42D);
    }

    @Override
    protected void registerGoals() {
        this.panicGoal = new PanicAwhileGoal(this, 4.0D) {
            @Override
            public void start() {
                CamelEntity.this.standUpInstantly();
                super.start();
            }
        };
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, this.panicGoal);
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D, CamelEntity.class));
        this.goalSelector.addGoal(3, new TemptGoal(this, 2.5D, Ingredient.of(Items.CACTUS), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 2.5D) {
            @Override
            public boolean canUse() {
                return !CamelEntity.this.refuseToMove() && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new CamelIdleGoal());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_DASHING, false);
        this.entityData.define(DATA_SITTING, false);
        this.entityData.define(DATA_POSE_CHANGE_TICK, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_SITTING.equals(key)) {
            this.refreshDimensions();
        } else if (DATA_DASHING.equals(key) && !this.firstTick && this.dashCooldown == 0) {
            this.dashCooldown = DASH_COOLDOWN;
        }
        super.onSyncedDataUpdated(key);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        this.setPoseChange(false, STAND_UP_TICKS + 1);
        return super.finalizeSpawn(level, difficulty, reason, data, tag);
    }

    @Override
    protected void randomizeAttributes(net.minecraft.util.RandomSource random) {
    }

    // --- sitting and standing ---

    private int gameTime() {
        return (int) this.level.getGameTime();
    }

    private void setPoseChange(boolean sitting, int ticksAgo) {
        this.entityData.set(DATA_SITTING, sitting);
        this.entityData.set(DATA_POSE_CHANGE_TICK, this.gameTime() - ticksAgo);
    }

    /** Ticks since the camel began to sit down or to stand up. */
    public int getPoseTime() {
        return this.gameTime() - this.entityData.get(DATA_POSE_CHANGE_TICK);
    }

    public boolean isCamelSitting() {
        return this.entityData.get(DATA_SITTING);
    }

    /** The client may receive a pose that begins in its future: the camel still shows the pose before. */
    public boolean isCamelVisuallySitting() {
        return this.getPoseTime() < 0 != this.isCamelSitting();
    }

    public boolean isInPoseTransition() {
        return this.getPoseTime() < (this.isCamelSitting() ? SIT_DOWN_TICKS : STAND_UP_TICKS);
    }

    /** A camel that sits, or that changes its pose, does not walk. */
    public boolean refuseToMove() {
        return this.isCamelSitting() || this.isInPoseTransition();
    }

    public void sitDown() {
        if (!this.isCamelSitting()) {
            this.playSound(ModSounds.CAMEL_SIT.get(), 1.0F, 1.0F);
            this.setPoseChange(true, 0);
        }
    }

    public void standUp() {
        if (this.isCamelSitting()) {
            this.playSound(ModSounds.CAMEL_STAND.get(), 1.0F, 1.0F);
            this.setPoseChange(false, 0);
        }
    }

    public void standUpInstantly() {
        this.setPoseChange(false, STAND_UP_TICKS + 1);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions size = super.getDimensions(pose);
        return this.isCamelSitting() ? EntityDimensions.scalable(size.width, size.height - SITTING_HEIGHT_DIFFERENCE * this.getScale()) : size;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
        return size.height - 0.1F;
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        this.standUpInstantly();
        super.actuallyHurt(source, amount);
    }

    @Override
    protected void onLeashDistance(float distance) {
        if (distance > 6.0F && this.isCamelSitting() && !this.isInPoseTransition()) {
            this.standUp();
        }
    }

    // --- tick ---

    @Override
    public void tick() {
        super.tick();
        if (this.isDashing() && this.dashCooldown < 50 && (this.isOnGround() || this.isInWater() || this.isPassenger())) {
            this.setDashing(false);
        }
        if (this.dashCooldown > 0 && --this.dashCooldown == 0) {
            this.level.playSound(null, this.blockPosition(), ModSounds.CAMEL_DASH_READY.get(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        if (this.level.isClientSide) {
            this.updateAnimations();
        }
        if (this.refuseToMove()) {
            this.keepHeadInFront(30.0F);
        }
        if (this.isCamelSitting() && this.isInWater()) {
            this.standUpInstantly();
        }
    }

    private void keepHeadInFront(float maxAngle) {
        float angle = Mth.wrapDegrees(this.yBodyRot - this.getYHeadRot());
        this.setYHeadRot(this.getYHeadRot() + angle - Mth.clamp(angle, -maxAngle, maxAngle));
    }

    private void updateAnimations() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = this.random.nextInt(40) + 80;
            this.idleAnimationState.start(this.tickCount);
        } else {
            this.idleAnimationTimeout--;
        }
        boolean sitting = this.isCamelVisuallySitting();
        boolean sittingDown = this.isCamelSitting() && this.getPoseTime() >= 0 && this.getPoseTime() < SIT_DOWN_TICKS;
        this.animateWhen(this.sitAnimationState, sitting && sittingDown);
        this.animateWhen(this.sitPoseAnimationState, sitting && !sittingDown);
        this.animateWhen(this.sitUpAnimationState, !sitting && this.isInPoseTransition() && this.getPoseTime() >= 0);
        this.animateWhen(this.dashAnimationState, !sitting && this.isDashing());
    }

    private void animateWhen(AnimationState animation, boolean active) {
        if (active) {
            animation.startIfStopped(this.tickCount);
        } else {
            animation.stop();
        }
    }

    @Override
    public void calculateEntityAnimation(LivingEntity entity, boolean flying) {
        this.animationSpeedOld = this.animationSpeed;
        double x = this.getX() - this.xo;
        double z = this.getZ() - this.zo;
        float speed = this.isCamelSitting() || this.dashAnimationState.isStarted() ? 0.0F : Math.min((float) Math.sqrt(x * x + z * z) * 6.0F, 1.0F);
        this.animationSpeed += (speed - this.animationSpeed) * 0.2F;
        this.animationPosition += this.animationSpeed;
    }

    // --- riding ---

    @Override
    public void travel(Vec3 input) {
        Entity rider = this.getControllingPassenger();
        if (!(rider instanceof LivingEntity) || !this.isSaddled()) {
            if (this.refuseToMove() && this.isOnGround()) {
                this.setDeltaMovement(this.getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
                input = input.multiply(0.0D, 1.0D, 0.0D);
            }
            super.travel(input);
            return;
        }
        this.updateSprint((LivingEntity) rider);
        if (this.playerJumpPendingScale > 0.0F && this.isOnGround()) {
            this.dash(this.playerJumpPendingScale);
        }
        this.playerJumpPendingScale = 0.0F;
        if (!this.refuseToMove()) {
            super.travel(input);
            return;
        }
        // The horse turns and walks where its rider looks. A camel that refuses to move keeps its direction.
        LivingEntity living = (LivingEntity) rider;
        if (living.zza > 0.0F && this.isCamelSitting() && !this.isInPoseTransition()) {
            this.standUp();
        }
        float forward = living.zza;
        float side = living.xxa;
        float yaw = living.getYRot();
        float pitch = living.getXRot();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.0D, 1.0D, 0.0D));
        living.zza = 0.0F;
        living.xxa = 0.0F;
        living.setYRot(this.getYRot());
        living.setXRot(this.getXRot() * 2.0F);
        float head = this.getYHeadRot();
        super.travel(input);
        this.setYHeadRot(head);
        living.zza = forward;
        living.xxa = side;
        living.setYRot(yaw);
        living.setXRot(pitch);
    }

    /** A ridden camel gets +0.1 speed while its rider sprints, except after a dash. */
    private void updateSprint(LivingEntity rider) {
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        boolean sprint = rider instanceof Player && rider.isSprinting() && this.dashCooldown == 0;
        if (sprint == (speed.getModifier(SPRINT_ID) != null)) {
            return;
        }
        if (sprint) {
            speed.addTransientModifier(new AttributeModifier(SPRINT_ID, "Camel sprint", 0.1D, AttributeModifier.Operation.ADDITION));
        } else {
            speed.removeModifier(SPRINT_ID);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(SPRINT_ID) != null) {
            speed.removeModifier(SPRINT_ID);
        }
    }

    private void dash(float power) {
        AttributeInstance attribute = this.getAttribute(Attributes.MOVEMENT_SPEED);
        attribute.removeModifier(SPRINT_ID);
        double speed = attribute.getValue();
        double jump = this.getCustomJump() * this.getBlockJumpFactor() + this.getJumpBoostPower();
        Vec3 forward = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize()
                .scale(22.2222F * power * speed * this.getBlockSpeedFactor());
        this.setDeltaMovement(this.getDeltaMovement().add(forward.x, 1.4285F * power * jump, forward.z));
        this.dashCooldown = DASH_COOLDOWN;
        this.setDashing(true);
        this.hasImpulse = true;
    }

    public boolean isDashing() {
        return this.entityData.get(DATA_DASHING);
    }

    private void setDashing(boolean dashing) {
        this.entityData.set(DATA_DASHING, dashing);
    }

    public int getDashCooldown() {
        return this.dashCooldown;
    }

    @Override
    public boolean canJump() {
        return !this.refuseToMove() && this.dashCooldown <= 0 && super.canJump();
    }

    @Override
    public void onPlayerJump(int power) {
        if (this.isSaddled() && this.dashCooldown <= 0 && this.isOnGround()) {
            this.playerJumpPendingScale = power >= 90 ? 1.0F : 0.4F + 0.4F * Math.max(0, power) / 90.0F;
        }
    }

    @Override
    public void handleStartJump(int power) {
        this.playSound(ModSounds.CAMEL_DASH.get(), 1.0F, 1.0F);
        this.setDashing(true);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < 2;
    }

    @Override
    public void positionRider(Entity passenger) {
        int seat = this.getPassengers().indexOf(passenger);
        if (seat < 0) {
            return;
        }
        float front = 0.5F;
        if (this.getPassengers().size() > 1) {
            front = seat == 0 ? 0.5F : -0.7F;
            if (passenger instanceof Animal) {
                front += 0.2F;
            }
        }
        Vec3 offset = new Vec3(0.0D, 0.0D, front).yRot(-this.yBodyRot * Mth.DEG_TO_RAD);
        passenger.setPos(this.getX() + offset.x, this.getY() + this.getSeatHeight(seat == 0, 0.0F) + passenger.getMyRidingOffset(), this.getZ() + offset.z);
        this.clampRotation(passenger);
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.getDimensions(this.getPose()).height - (this.isBaby() ? 0.35F : 0.6F);
    }

    /** The front of a camel that sits down goes down before its back. It stands up in the reverse order. */
    private double getSeatHeight(boolean front, float partialTick) {
        double height = this.getPassengersRidingOffset();
        float whole = this.getScale() * SITTING_HEIGHT_DIFFERENCE;
        float down = whole - this.getScale() * 0.2F;
        float rest = whole - down;
        boolean sitting = this.isCamelSitting();
        if (!this.isInPoseTransition()) {
            return sitting ? height + rest : height;
        }
        int total = sitting ? SIT_DOWN_TICKS : STAND_UP_TICKS;
        int half = sitting ? 28 : front ? 24 : 32;
        float part = sitting ? (front ? 0.5F : 0.1F) : (front ? 0.6F : 0.35F);
        float time = Mth.clamp(this.getPoseTime() + partialTick, 0.0F, total);
        boolean firstHalf = time < half;
        float progress = firstHalf ? time / half : (time - half) / (total - half);
        float middle = whole - part * down;
        if (sitting) {
            return height + Mth.lerp(progress, firstHalf ? whole : middle, firstHalf ? middle : rest);
        }
        return height + Mth.lerp(progress, firstHalf ? rest - whole : rest - middle, firstHalf ? rest - middle : 0.0F);
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        if (this.getControllingPassenger() != passenger) {
            this.clampRotation(passenger);
        }
    }

    private void clampRotation(Entity passenger) {
        passenger.setYBodyRot(this.getYRot());
        float yaw = passenger.getYRot();
        float angle = Mth.wrapDegrees(yaw - this.getYRot());
        float allowed = Mth.clamp(angle, -160.0F, 160.0F);
        passenger.yRotO += allowed - angle;
        passenger.setYRot(yaw + allowed - angle);
        passenger.setYHeadRot(yaw + allowed - angle);
    }

    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0D, this.getSeatHeight(true, 0.0F) - 0.2F * this.getScale(), this.getBbWidth() * 0.56F);
    }

    @Override
    public int getMaxHeadYRot() {
        return 30;
    }

    // --- an animal like the others ---

    @Override
    public boolean isTamed() {
        return true;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(Items.CACTUS);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSecondaryUseActive() && !this.isBaby()) {
            if (!this.level.isClientSide) {
                player.openHorseInventory(this, this.inventory);
            }
            return InteractionResult.sidedSuccess(this.level.isClientSide);
        }
        InteractionResult result = stack.interactLivingEntity(player, this, hand);
        if (result.consumesAction()) {
            return result;
        }
        if (this.isFood(stack)) {
            return this.fedFood(player, stack);
        }
        if (this.getPassengers().size() < 2 && !this.isBaby()) {
            this.doPlayerRide(player);
        }
        return InteractionResult.sidedSuccess(this.level.isClientSide);
    }

    @Override
    protected boolean handleEating(Player player, ItemStack stack) {
        if (!this.isFood(stack)) {
            return false;
        }
        boolean hurt = this.getHealth() < this.getMaxHealth();
        if (hurt) {
            this.heal(2.0F);
        }
        boolean ready = this.getAge() == 0 && this.canFallInLove();
        if (ready) {
            this.setInLove(player);
        }
        if (this.isBaby()) {
            this.level.addParticle(ParticleTypes.HAPPY_VILLAGER, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), 0.0D, 0.0D, 0.0D);
            if (!this.level.isClientSide) {
                this.ageUp(10);
            }
        }
        if (!hurt && !ready && !this.isBaby()) {
            return false;
        }
        if (!this.isSilent()) {
            this.level.playSound(null, this.getX(), this.getY(), this.getZ(), ModSounds.CAMEL_EAT.get(), this.getSoundSource(), 1.0F,
                    1.0F + (this.random.nextFloat() - this.random.nextFloat()) * 0.2F);
        }
        return true;
    }

    @Override
    public boolean canMate(Animal other) {
        return other != this && other instanceof CamelEntity && this.canParent() && ((CamelEntity) other).canParent();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntityTypes.CAMEL.get().create(level);
    }

    @Override
    public void equipSaddle(@Nullable SoundSource source) {
        super.equipSaddle(null);
        if (source != null) {
            this.level.playSound(null, this, ModSounds.CAMEL_SADDLE.get(), source, 0.5F, 1.0F);
        }
    }

    @Override
    public void containerChanged(Container container) {
        boolean saddled = this.isSaddled();
        this.updateContainerEquipment();
        if (this.tickCount > 20 && !saddled && this.isSaddled()) {
            this.playSound(ModSounds.CAMEL_SADDLE.get(), 0.5F, 1.0F);
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(state.getSoundType() == SoundType.SAND ? ModSounds.CAMEL_STEP_SAND.get() : ModSounds.CAMEL_STEP.get(), 1.0F, 1.0F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CAMEL_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CAMEL_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CAMEL_DEATH.get();
    }

    @Nullable
    @Override
    protected SoundEvent getEatingSound() {
        return ModSounds.CAMEL_EAT.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("CamelSitting", this.isCamelSitting());
        tag.putInt("PoseTime", Math.max(0, this.getPoseTime()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setPoseChange(tag.getBoolean("CamelSitting"), tag.contains("PoseTime") ? tag.getInt("PoseTime") : STAND_UP_TICKS + 1);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (!CamelEntity.this.refuseToMove()) {
                    super.clientTick();
                }
            }
        };
    }

    /** A sitting camel that wants to go somewhere stands up first. */
    private final class CamelMoveControl extends MoveControl {
        private CamelMoveControl() {
            super(CamelEntity.this);
        }

        @Override
        public void tick() {
            if (this.operation == MoveControl.Operation.MOVE_TO && !CamelEntity.this.isLeashed() && CamelEntity.this.isCamelSitting()
                    && !CamelEntity.this.isInPoseTransition()) {
                CamelEntity.this.standUp();
            }
            super.tick();
        }
    }

    /** Walks around, looks around, and changes its pose at most every 20 seconds. */
    private final class CamelIdleGoal extends IdleGoal {
        private CamelIdleGoal() {
            super(CamelEntity.this, 2.0D);
            this.addStroll(1).addWalkToLookTarget(1).addNothing(1, 30, 60).addLookAtPlayer(1).addLookAround(1);
            this.add(1, new Activity(0, 0) {
                @Override
                public boolean start() {
                    CamelEntity camel = CamelEntity.this;
                    if (CamelIdleGoal.this.isWalking() || camel.isInWater() || camel.getPoseTime() < 400 || camel.isLeashed()
                            || !camel.isOnGround() || camel.isVehicle()) {
                        return false;
                    }
                    if (camel.isCamelSitting()) {
                        camel.standUp();
                    } else {
                        camel.sitDown();
                    }
                    return true;
                }
            });
        }

        @Override
        protected boolean canWalk() {
            return !CamelEntity.this.refuseToMove();
        }
    }
}
