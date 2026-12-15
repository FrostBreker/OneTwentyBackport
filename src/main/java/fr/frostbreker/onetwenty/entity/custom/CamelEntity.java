package fr.frostbreker.onetwenty.entity.custom;

import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.FollowParentGoal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.world.World;
import net.minecraft.util.math.vector.Vector3d;
import javax.annotation.Nullable;

public class CamelEntity extends AbstractHorseEntity {
    private static final DataParameter<Boolean> DATA_SITTING =
            EntityDataManager.defineId(CamelEntity.class, DataSerializers.BOOLEAN);
    private int dashCooldown = 0;

    public CamelEntity(EntityType<? extends AbstractHorseEntity> entityType, World level) {
        super(entityType, level);
        this.maxUpStep = 1.5F;
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return createBaseHorseAttributes()
                .add(Attributes.MAX_HEALTH, 32.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.09D)
                .add(Attributes.JUMP_STRENGTH, 0.42D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 4.0D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D, CamelEntity.class));
        this.goalSelector.addGoal(3, new TemptGoal(this, 2.5D, Ingredient.of(Items.CACTUS), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 2.5D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 2.0D));
        this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_SITTING, false);
    }

    public boolean isCamelSitting() {
        return this.entityData.get(DATA_SITTING);
    }

    public void setCamelSitting(boolean sitting) {
        this.entityData.set(DATA_SITTING, sitting);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.dashCooldown > 0) {
            this.dashCooldown--;
        }
        if (this.isVehicle() && this.isCamelSitting()) {
            this.setCamelSitting(false);
        }
        if (!this.level.isClientSide) {
            updateSprintBoost();
            updateRandomSitting();
        }
    }

    private static final java.util.UUID SPRINT_ID = java.util.UUID.fromString("5b0f3a2e-6c1d-4a49-9a3d-7f1f2b7c0c11");
    private int sitTicks;

    /** Vanilla: a ridden camel walks at 0.09 and gets +0.1 while the rider sprints. */
    private void updateSprintBoost() {
        net.minecraft.entity.ai.attributes.ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        boolean sprint = this.getControllingPassenger() instanceof net.minecraft.entity.player.PlayerEntity
                && ((net.minecraft.entity.player.PlayerEntity) this.getControllingPassenger()).isSprinting() && this.dashCooldown <= 0;
        boolean has = speed.getModifier(SPRINT_ID) != null;
        if (sprint && !has) {
            speed.addTransientModifier(new net.minecraft.entity.ai.attributes.AttributeModifier(SPRINT_ID, "Camel sprint", 0.1D, net.minecraft.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
        } else if (!sprint && has) {
            speed.removeModifier(SPRINT_ID);
        }
    }

    /** Vanilla camels sit down from time to time when idle and stand up when disturbed. */
    private void updateRandomSitting() {
        if (this.isVehicle() || this.isLeashed() || this.hurtTime > 0 || !this.isOnGround()) {
            if (this.isCamelSitting()) this.setCamelSitting(false);
            this.sitTicks = 0;
            return;
        }
        if (this.isCamelSitting()) {
            this.getNavigation().stop();
            if (--this.sitTicks <= 0) this.setCamelSitting(false);
        } else if (this.random.nextInt(1200) == 0) {
            this.setCamelSitting(true);
            this.sitTicks = 400 + this.random.nextInt(800);
            this.getNavigation().stop();
        }
    }

    @Override
    public boolean isTamed() {
        return true;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.getItem() == Items.CACTUS;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < 2;
    }

    @Override
    public void positionRider(Entity passenger) {
        int idx = this.getPassengers().indexOf(passenger);
        if (idx >= 0) {
            boolean front = idx == 0;
            float offsetZ = front ? 0.5F : -0.7F;
            float offsetY = this.isBaby() ? 0.8F : 1.75F;
            Vector3d rotated = new Vector3d(0.0D, offsetY, offsetZ).yRot(-this.yBodyRot * ((float) Math.PI / 180.0F));
            passenger.setPos(this.getX() + rotated.x, this.getY() + rotated.y, this.getZ() + rotated.z);
        }
    }

    @Override
    public ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.isFood(stack)) {
            if (!this.level.isClientSide) {
                if (this.getHealth() < this.getMaxHealth()) {
                    this.heal(2.0F);
                    if (!player.abilities.instabuild) stack.shrink(1);
                    return ActionResultType.SUCCESS;
                }
                if (this.getAge() == 0 && this.canFallInLove()) {
                    this.setInLove(player);
                    if (!player.abilities.instabuild) stack.shrink(1);
                    return ActionResultType.SUCCESS;
                }
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        if (stack.getItem() == Items.SADDLE && !this.isSaddled() && !this.isBaby()) {
            if (!this.level.isClientSide) {
                this.inventory.setItem(0, stack.split(1));
                this.updateContainerEquipment();
                this.playSound(SoundEvents.HORSE_SADDLE, 0.5F, 1.0F);
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        if (!this.isBaby() && this.canAddPassenger(player)) {
            if (!this.level.isClientSide) {
                player.startRiding(this);
            }
            return ActionResultType.sidedSuccess(this.level.isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        if (this.dashCooldown <= 0 && this.isOnGround() && this.isSaddled()) {
            float power = MathHelper.clamp(jumpPower / 100.0F, 0.2F, 1.0F);
            Vector3d look = this.getLookAngle().multiply(1.0D, 0.0D, 1.0D).normalize();
            this.setDeltaMovement(this.getDeltaMovement().add(look.x * 1.4D * power, 0.45D * power, look.z * 1.4D * power));
            this.hasImpulse = true;
            this.dashCooldown = 55;
            this.playSound(SoundEvents.HORSE_GALLOP, 1.0F, 0.85F);
        }
    }

    @Override
    public boolean canJump() {
        return this.isSaddled() && this.dashCooldown <= 0;
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld level, AgeableEntity otherParent) {
        return ModEntityTypes.CAMEL.get().create(level);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return fr.frostbreker.onetwenty.init.ModSounds.CAMEL_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return fr.frostbreker.onetwenty.init.ModSounds.CAMEL_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return fr.frostbreker.onetwenty.init.ModSounds.CAMEL_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("CamelSitting", this.isCamelSitting());
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.setCamelSitting(tag.getBoolean("CamelSitting"));
    }
}
