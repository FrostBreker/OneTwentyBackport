package fr.frostbreker.onetwenty.entity;

import fr.frostbreker.onetwenty.entity.ai.IdleAI;
import fr.frostbreker.onetwenty.entity.ai.PanicAwhileAI;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityBodyHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.UUID;

/** The Camel: carries two riders, sits down and stands up, dashes forward instead of jumping. */
public class EntityCamel extends AbstractHorse {
    public static final int DASH_COOLDOWN = 55;
    private static final int SIT_DOWN_TICKS = 40;
    private static final int STAND_UP_TICKS = 52;
    private static final float WIDTH = 1.7F;
    private static final float HEIGHT = 2.375F;
    private static final float SITTING_HEIGHT_DIFFERENCE = 1.43F;
    private static final float BABY_SCALE = 0.45F;
    private static final UUID SPRINT_ID = UUID.fromString("5b0f3a2e-6c1d-4a49-9a3d-7f1f2b7c0c11");
    private static final DataParameter<Boolean> DASHING = EntityDataManager.createKey(EntityCamel.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> SITTING = EntityDataManager.createKey(EntityCamel.class, DataSerializers.BOOLEAN);
    /** The world time of the last change of pose, as an int: only differences count. */
    private static final DataParameter<Integer> POSE_CHANGE_TICK = EntityDataManager.createKey(EntityCamel.class, DataSerializers.VARINT);

    public final AnimationState sitAnimationState = new AnimationState();
    public final AnimationState sitPoseAnimationState = new AnimationState();
    public final AnimationState sitUpAnimationState = new AnimationState();
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState dashAnimationState = new AnimationState();
    private int dashCooldown;
    private int idleAnimationTimeout;

    public EntityCamel(World world) {
        super(world);
        this.setSize(WIDTH, HEIGHT);
        this.setScaleForAge(false);
        this.stepHeight = 1.5F;
        this.canGallop = false;
        this.spawnableBlock = net.minecraft.init.Blocks.SAND; // camels live in the desert since 1.21.5
        this.moveHelper = new CamelMoveHelper();
        this.setPathPriority(PathNodeType.FENCE, 0.0F);
        this.standUpInstantly();
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(32.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.09D);
        this.getEntityAttribute(JUMP_STRENGTH).setBaseValue(0.42D);
    }

    @Override
    protected void initEntityAI() {
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, new PanicAwhileAI(this, 4.0D) {
            @Override
            public void startExecuting() {
                EntityCamel.this.standUpInstantly();
                super.startExecuting();
            }
        });
        this.tasks.addTask(2, new EntityAIMate(this, 1.0D, EntityCamel.class));
        this.tasks.addTask(3, new EntityAITempt(this, 2.5D, Item.getItemFromBlock(Blocks.CACTUS), false));
        this.tasks.addTask(4, new EntityAIFollowParent(this, 2.5D) {
            @Override
            public boolean shouldExecute() {
                return !EntityCamel.this.refuseToMove() && super.shouldExecute();
            }
        });
        this.tasks.addTask(5, new CamelIdleAI());
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(DASHING, false);
        this.dataManager.register(SITTING, false);
        this.dataManager.register(POSE_CHANGE_TICK, 0);
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if (SITTING.equals(key)) {
            this.setSize(WIDTH, this.isCamelSitting() ? HEIGHT - SITTING_HEIGHT_DIFFERENCE : HEIGHT);
            this.setScaleForAge(this.isChild());
        } else if (DASHING.equals(key) && !this.firstUpdate && this.dashCooldown == 0) {
            this.dashCooldown = DASH_COOLDOWN;
        }
    }

    @Nullable
    @Override
    public IEntityLivingData onInitialSpawn(DifficultyInstance difficulty, @Nullable IEntityLivingData data) {
        this.standUpInstantly();
        return super.onInitialSpawn(difficulty, data);
    }

    @Override
    public float getHorseSize() {
        return this.isChild() ? BABY_SCALE : 1.0F;
    }

    private float getScale() {
        return this.getHorseSize();
    }

    @Override
    public void setScaleForAge(boolean child) {
        this.setScale(child ? BABY_SCALE : 1.0F);
    }

    // --- sitting and standing ---

    private int worldTime() {
        return (int) this.world.getTotalWorldTime();
    }

    private void setPoseChange(boolean sitting, int ticksAgo) {
        this.dataManager.set(SITTING, sitting);
        this.dataManager.set(POSE_CHANGE_TICK, this.worldTime() - ticksAgo);
    }

    /** Ticks since the camel began to sit down or to stand up. */
    public int getPoseTime() {
        return this.worldTime() - this.dataManager.get(POSE_CHANGE_TICK);
    }

    public boolean isCamelSitting() {
        return this.dataManager.get(SITTING);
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
            this.playSound(ModSounds.CAMEL_SIT, 1.0F, 1.0F);
            this.setPoseChange(true, 0);
        }
    }

    public void standUp() {
        if (this.isCamelSitting()) {
            this.playSound(ModSounds.CAMEL_STAND, 1.0F, 1.0F);
            this.setPoseChange(false, 0);
        }
    }

    public void standUpInstantly() {
        this.setPoseChange(false, STAND_UP_TICKS + 1);
    }

    @Override
    public float getEyeHeight() {
        return this.height - 0.1F;
    }

    @Override
    protected void damageEntity(DamageSource source, float amount) {
        this.standUpInstantly();
        super.damageEntity(source, amount);
    }

    @Override
    protected void onLeashDistance(float distance) {
        if (distance > 6.0F && this.isCamelSitting() && !this.isInPoseTransition()) {
            this.standUp();
        }
    }

    // --- tick ---

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.isDashing() && this.dashCooldown < 50 && (this.onGround || this.isInWater() || this.isRiding())) {
            this.setDashing(false);
        }
        if (this.dashCooldown > 0 && --this.dashCooldown == 0) {
            this.world.playSound(null, new BlockPos(this), ModSounds.CAMEL_DASH_READY, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        }
        if (this.world.isRemote) {
            this.updateAnimations();
        }
        if (this.refuseToMove()) {
            float angle = MathHelper.wrapDegrees(this.renderYawOffset - this.rotationYawHead);
            this.rotationYawHead += angle - MathHelper.clamp(angle, -30.0F, 30.0F);
        }
        if (!this.world.isRemote && this.isCamelSitting() && this.isInWater()) {
            this.standUpInstantly();
        }
    }

    private void updateAnimations() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = this.rand.nextInt(40) + 80;
            this.idleAnimationState.start(this.ticksExisted);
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
            animation.startIfStopped(this.ticksExisted);
        } else {
            animation.stop();
        }
    }

    // --- riding ---

    @Override
    public void travel(float strafe, float vertical, float forward) {
        float swing = this.limbSwing;
        float swingAmount = this.limbSwingAmount;
        this.move(strafe, vertical, forward);
        // The legs move more slowly than those of the horse, and not at all while the camel sits or dashes.
        double x = this.posX - this.prevPosX;
        double z = this.posZ - this.prevPosZ;
        float speed = this.isCamelSitting() || this.isDashing() ? 0.0F : Math.min(MathHelper.sqrt(x * x + z * z) * 6.0F, 1.0F);
        this.prevLimbSwingAmount = swingAmount;
        this.limbSwingAmount = swingAmount + (speed - swingAmount) * 0.2F;
        this.limbSwing = swing + this.limbSwingAmount;
    }

    private void move(float strafe, float vertical, float forward) {
        Entity rider = this.getControllingPassenger();
        if (!(rider instanceof EntityLivingBase) || !this.isHorseSaddled()) {
            if (this.refuseToMove() && this.onGround) {
                this.motionX = 0.0D;
                this.motionZ = 0.0D;
                strafe = 0.0F;
                forward = 0.0F;
            }
            super.travel(strafe, vertical, forward);
            return;
        }
        EntityLivingBase living = (EntityLivingBase) rider;
        this.updateSprint(living);
        if (this.jumpPower > 0.0F && this.onGround && this.canPassengerSteer()) {
            this.dash(this.jumpPower);
        }
        this.jumpPower = 0.0F;
        if (!this.refuseToMove()) {
            super.travel(strafe, vertical, forward);
            return;
        }
        // The horse turns and walks where its rider looks. A camel that refuses to move keeps its direction.
        if (!this.world.isRemote && living.moveForward > 0.0F && this.isCamelSitting() && !this.isInPoseTransition()) {
            this.standUp();
        }
        float riderForward = living.moveForward;
        float riderStrafe = living.moveStrafing;
        float riderYaw = living.rotationYaw;
        float riderPitch = living.rotationPitch;
        float head = this.rotationYawHead;
        this.motionX = 0.0D;
        this.motionZ = 0.0D;
        living.moveForward = 0.0F;
        living.moveStrafing = 0.0F;
        living.rotationYaw = this.rotationYaw;
        living.rotationPitch = this.rotationPitch * 2.0F;
        super.travel(strafe, vertical, forward);
        this.rotationYawHead = head;
        living.moveForward = riderForward;
        living.moveStrafing = riderStrafe;
        living.rotationYaw = riderYaw;
        living.rotationPitch = riderPitch;
    }

    /** A ridden camel gets +0.1 speed while its rider sprints, except after a dash. */
    private void updateSprint(EntityLivingBase rider) {
        boolean sprint = rider instanceof EntityPlayer && rider.isSprinting() && this.dashCooldown == 0;
        IAttributeInstance speed = this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (sprint && speed.getModifier(SPRINT_ID) == null) {
            speed.applyModifier(new AttributeModifier(SPRINT_ID, "Camel sprint", 0.1D, 0).setSaved(false));
        } else if (!sprint) {
            this.stopSprint();
        }
    }

    private void stopSprint() {
        IAttributeInstance speed = this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
        if (speed.getModifier(SPRINT_ID) != null) {
            speed.removeModifier(SPRINT_ID);
        }
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        this.stopSprint();
    }

    private void dash(float power) {
        this.stopSprint();
        double speed = 22.2222D * power * this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();
        double jump = this.getHorseJumpStrength();
        if (this.isPotionActive(MobEffects.JUMP_BOOST)) {
            jump += 0.1D * (this.getActivePotionEffect(MobEffects.JUMP_BOOST).getAmplifier() + 1);
        }
        float yaw = (float) Math.toRadians(this.rotationYaw);
        this.motionX -= MathHelper.sin(yaw) * speed;
        this.motionY += 1.4285D * power * jump;
        this.motionZ += MathHelper.cos(yaw) * speed;
        this.dashCooldown = DASH_COOLDOWN;
        this.setDashing(true);
        this.isAirBorne = true;
    }

    public boolean isDashing() {
        return this.dataManager.get(DASHING);
    }

    private void setDashing(boolean dashing) {
        this.dataManager.set(DASHING, dashing);
    }

    public int getDashCooldown() {
        return this.dashCooldown;
    }

    @Override
    public boolean canJump() {
        return !this.refuseToMove() && this.dashCooldown <= 0 && super.canJump();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void setJumpPower(int power) {
        if (this.isHorseSaddled() && this.dashCooldown <= 0 && this.onGround) {
            this.jumpPower = power >= 90 ? 1.0F : 0.4F + 0.4F * Math.max(0, power) / 90.0F;
        }
    }

    @Override
    public void handleStartJump(int power) {
        this.playSound(ModSounds.CAMEL_DASH, 1.0F, 1.0F);
        this.setDashing(true);
    }

    /** A camel never rears. */
    @Override
    public void setRearing(boolean rearing) {
    }

    @Override
    public boolean canEatGrass() {
        return false;
    }

    @Override
    protected boolean canFitPassenger(Entity passenger) {
        return this.getPassengers().size() < 2;
    }

    @Override
    public void updatePassenger(Entity passenger) {
        int seat = this.getPassengers().indexOf(passenger);
        if (seat < 0) {
            return;
        }
        float front = 0.5F;
        if (this.getPassengers().size() > 1) {
            front = seat == 0 ? 0.5F : -0.7F;
            if (passenger instanceof EntityAnimal) {
                front += 0.2F;
            }
        }
        float yaw = (float) Math.toRadians(this.renderYawOffset);
        passenger.setPosition(this.posX - MathHelper.sin(yaw) * front, this.posY + this.getSeatHeight(seat == 0) + passenger.getYOffset(),
                this.posZ + MathHelper.cos(yaw) * front);
        this.clampRotation(passenger);
    }

    @Override
    public double getMountedYOffset() {
        return this.height - (this.isChild() ? 0.35F : 0.6F);
    }

    /** The front of a camel that sits down goes down before its back. It stands up in the reverse order. */
    private double getSeatHeight(boolean front) {
        double seat = this.getMountedYOffset();
        float whole = this.getScale() * SITTING_HEIGHT_DIFFERENCE;
        float down = whole - this.getScale() * 0.2F;
        float rest = whole - down;
        boolean sitting = this.isCamelSitting();
        if (!this.isInPoseTransition()) {
            return sitting ? seat + rest : seat;
        }
        int total = sitting ? SIT_DOWN_TICKS : STAND_UP_TICKS;
        int half = sitting ? 28 : front ? 24 : 32;
        float part = sitting ? front ? 0.5F : 0.1F : front ? 0.6F : 0.35F;
        float time = MathHelper.clamp(this.getPoseTime(), 0.0F, total);
        boolean firstHalf = time < half;
        float progress = firstHalf ? time / half : (time - half) / (total - half);
        float middle = whole - part * down;
        if (sitting) {
            return seat + between(progress, firstHalf ? whole : middle, firstHalf ? middle : rest);
        }
        return seat + between(progress, firstHalf ? rest - whole : rest - middle, firstHalf ? rest - middle : 0.0F);
    }

    private static float between(float progress, float start, float end) {
        return start + (end - start) * progress;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void applyOrientationToEntity(Entity passenger) {
        if (this.getControllingPassenger() != passenger) {
            this.clampRotation(passenger);
        }
    }

    private void clampRotation(Entity passenger) {
        passenger.setRenderYawOffset(this.rotationYaw);
        float angle = MathHelper.wrapDegrees(passenger.rotationYaw - this.rotationYaw);
        float turn = MathHelper.clamp(angle, -160.0F, 160.0F) - angle;
        passenger.prevRotationYaw += turn;
        passenger.rotationYaw += turn;
        passenger.setRotationYawHead(passenger.rotationYaw);
    }

    // --- an animal like the others ---

    @Override
    public boolean isTame() {
        return true;
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.getItem() == Item.getItemFromBlock(Blocks.CACTUS);
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.isSneaking() && !this.isChild()) {
            this.openGUI(player);
            return true;
        }
        if (stack.getItem() == Items.SPAWN_EGG) {
            return super.processInteract(player, hand);
        }
        if (stack.getItem() == Items.SADDLE && !this.isChild() && !this.isHorseSaddled()) {
            if (!this.world.isRemote) {
                this.horseChest.setInventorySlotContents(0, stack.splitStack(1));
            }
            return true;
        }
        if (this.isBreedingItem(stack)) {
            if (!this.handleEating(player, stack)) {
                return false;
            }
            this.consumeItemFromStack(player, stack);
            return true;
        }
        if (this.getPassengers().size() < 2 && !this.isChild()) {
            this.mountTo(player);
        }
        return true;
    }

    /** Cactus heals 2, lets a camel fall in love and makes a calf grow. */
    @Override
    protected boolean handleEating(EntityPlayer player, ItemStack stack) {
        boolean hurt = this.getHealth() < this.getMaxHealth();
        boolean ready = this.getGrowingAge() == 0 && !this.isInLove() && !this.world.isRemote;
        if (!hurt && !ready && !this.isChild()) {
            // The client does not know the age of an adult: the server decides.
            return this.world.isRemote && !this.isInLove();
        }
        if (hurt) {
            this.heal(2.0F);
        }
        if (ready) {
            this.setInLove(player);
        }
        if (this.isChild()) {
            this.world.spawnParticle(EnumParticleTypes.VILLAGER_HAPPY, this.posX + (this.rand.nextFloat() * 2.0F - 1.0F) * this.width,
                    this.posY + 0.5D + this.rand.nextFloat() * this.height, this.posZ + (this.rand.nextFloat() * 2.0F - 1.0F) * this.width, 0.0D, 0.0D, 0.0D);
            if (!this.world.isRemote) {
                this.addGrowth(10);
            }
        }
        if (!this.isSilent()) {
            this.world.playSound(null, this.posX, this.posY, this.posZ, ModSounds.CAMEL_EAT, this.getSoundCategory(), 1.0F,
                    1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F);
        }
        return true;
    }

    @Override
    public boolean canMateWith(EntityAnimal other) {
        return other != this && other instanceof EntityCamel && this.canMate() && ((EntityCamel) other).canMate();
    }

    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable mate) {
        return new EntityCamel(this.world);
    }

    @Override
    public void onInventoryChanged(IInventory inventory) {
        boolean saddled = this.isHorseSaddled();
        this.updateHorseSlots();
        if (this.ticksExisted > 20 && !saddled && this.isHorseSaddled()) {
            this.playSound(ModSounds.CAMEL_SADDLE, 0.5F, 1.0F);
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, Block block) {
        this.playSound(block.getSoundType(this.world.getBlockState(pos), this.world, pos, this) == SoundType.SAND ? ModSounds.CAMEL_STEP_SAND : ModSounds.CAMEL_STEP, 1.0F, 1.0F);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CAMEL_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CAMEL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CAMEL_DEATH;
    }

    @Nullable
    @Override
    protected SoundEvent getAngrySound() {
        return null;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("CamelSitting", this.isCamelSitting());
        tag.setInteger("PoseTime", Math.max(0, this.getPoseTime()));
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.setPoseChange(tag.getBoolean("CamelSitting"), tag.hasKey("PoseTime") ? tag.getInteger("PoseTime") : STAND_UP_TICKS + 1);
    }

    @Override
    protected EntityBodyHelper createBodyHelper() {
        return new EntityBodyHelper(this) {
            @Override
            public void updateRenderAngles() {
                if (!EntityCamel.this.refuseToMove()) {
                    super.updateRenderAngles();
                }
            }
        };
    }

    /** A sitting camel that wants to go somewhere stands up first. */
    private final class CamelMoveHelper extends EntityMoveHelper {
        private CamelMoveHelper() {
            super(EntityCamel.this);
        }

        @Override
        public void onUpdateMoveHelper() {
            if (this.action == EntityMoveHelper.Action.MOVE_TO && !EntityCamel.this.getLeashed() && EntityCamel.this.isCamelSitting()
                    && !EntityCamel.this.isInPoseTransition()) {
                EntityCamel.this.standUp();
            }
            super.onUpdateMoveHelper();
        }
    }

    /** Walks around, looks around, and changes its pose at most every 20 seconds. */
    private final class CamelIdleAI extends IdleAI {
        private CamelIdleAI() {
            super(EntityCamel.this, 2.0D);
            this.addStroll(1).addWalkToLookTarget(1).addNothing(1, 30, 60).addLookAtPlayer(1).addLookAround(1);
            this.add(1, new Activity(0, 0) {
                @Override
                public boolean start() {
                    EntityCamel camel = EntityCamel.this;
                    if (CamelIdleAI.this.isWalking() || camel.isInWater() || camel.getPoseTime() < 400 || camel.getLeashed()
                            || !camel.onGround || camel.isBeingRidden()) {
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
            return !EntityCamel.this.refuseToMove();
        }
    }
}
