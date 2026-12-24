package fr.frostbreker.onetwenty.entity.custom;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.client.SnifferDiggingSound;
import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import fr.frostbreker.onetwenty.entity.ai.IdleGoal;
import fr.frostbreker.onetwenty.entity.ai.PanicAwhileGoal;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * The Sniffer. It scents the air, sniffs for a place to dig, walks there with its nose on the ground, digs for a
 * seed and stands up again. It never digs the last 20 places again and rests for 8 minutes after a dig.
 */
public class SnifferEntity extends Animal {
    public static final TagKey<Block> DIGGABLE = TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(OneTwentyMod.MOD_ID, "sniffer_diggable_block"));
    private static final ResourceLocation DIGGING_LOOT = new ResourceLocation(OneTwentyMod.MOD_ID, "gameplay/sniffer_digging");
    private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(SnifferEntity.class, EntityDataSerializers.INT);
    private static final int REMEMBERED_POSITIONS = 20;
    private static final int DIG_COOLDOWN = 9600;
    private static final int DROP_SEED_DELAY = 120;
    private static final byte DIGGING_SOUND_EVENT = 63;

    public final AnimationState feelingHappyAnimationState = new AnimationState();
    public final AnimationState scentingAnimationState = new AnimationState();
    public final AnimationState sniffingAnimationState = new AnimationState();
    public final AnimationState diggingAnimationState = new AnimationState();
    public final AnimationState risingAnimationState = new AnimationState();
    private final List<BlockPos> exploredPositions = new ArrayList<>();
    private PanicAwhileGoal panicGoal;
    private TemptGoal temptGoal;
    private boolean tempted;
    private int digCooldown;
    /** Ticks since the present state began. */
    private int stateTicks;
    @Nullable
    private BlockPos digTarget;
    private boolean readyToDig;
    private boolean happy;

    public enum State {
        IDLING, FEELING_HAPPY, SCENTING, SNIFFING, SEARCHING, DIGGING, RISING
    }

    public SnifferEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        this.getNavigation().setCanFloat(true);
        this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
        this.setPathfindingMalus(BlockPathTypes.DANGER_POWDER_SNOW, -1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.1D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_STATE, 0);
    }

    @Override
    protected void registerGoals() {
        this.panicGoal = new PanicAwhileGoal(this, 2.0D) {
            @Override
            public void start() {
                SnifferEntity.this.resetSniffing();
                SnifferEntity.this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
                super.start();
            }

            @Override
            public void stop() {
                super.stop();
                SnifferEntity.this.setPathfindingMalus(BlockPathTypes.WATER, -1.0F);
            }
        };
        this.temptGoal = new TemptGoal(this, 1.25D, Ingredient.of(ModItems.TORCHFLOWER_SEEDS.get()), false) {
            @Override
            public void start() {
                SnifferEntity.this.resetSniffing();
                SnifferEntity.this.tempted = true;
                super.start();
            }

            @Override
            public void stop() {
                super.stop();
                SnifferEntity.this.tempted = false;
            }
        };
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, this.panicGoal);
        this.goalSelector.addGoal(2, new DigGoal());
        this.goalSelector.addGoal(3, new SearchGoal());
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0D) {
            @Override
            public void start() {
                SnifferEntity.this.resetSniffing();
                super.start();
            }
        });
        this.goalSelector.addGoal(5, this.temptGoal);
        this.goalSelector.addGoal(6, new HappyGoal());
        this.goalSelector.addGoal(7, new IdleGoal(this, 1.0D)
                .addWalkToLookTarget(2)
                .add(1, new Scenting())
                .add(1, new Sniffing())
                .addLookAtPlayer(1)
                .addStroll(1)
                .addNothing(2, 5, 20));
    }

    // --- states ---

    public State getState() {
        return State.values()[Mth.clamp(this.entityData.get(DATA_STATE), 0, State.values().length - 1)];
    }

    public boolean isSearching() {
        return this.getState() == State.SEARCHING;
    }

    public boolean canPlayDiggingSound() {
        return this.getState() == State.DIGGING || this.getState() == State.SEARCHING;
    }

    public void transitionTo(State state) {
        this.stateTicks = 0;
        switch (state) {
            case SCENTING:
                this.playSound(ModSounds.SNIFFER_SCENTING.get(), 1.0F, this.isBaby() ? 1.3F : 1.0F);
                break;
            case SNIFFING:
                this.playSound(ModSounds.SNIFFER_SNIFFING.get(), 1.0F, 1.0F);
                break;
            case RISING:
                this.playSound(ModSounds.SNIFFER_DIGGING_STOP.get(), 1.0F, 1.0F);
                break;
            case FEELING_HAPPY:
                this.playSound(ModSounds.SNIFFER_HAPPY.get(), 1.0F, 1.0F);
                break;
            default:
                break;
        }
        this.entityData.set(DATA_STATE, state.ordinal());
        if (state == State.DIGGING) {
            this.level.broadcastEntityEvent(this, DIGGING_SOUND_EVENT);
        }
    }

    private void resetSniffing() {
        this.readyToDig = false;
        this.digTarget = null;
        this.transitionTo(State.IDLING);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == DIGGING_SOUND_EVENT) {
            SnifferDiggingSound.play(this);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_STATE.equals(key)) {
            this.stopAnimations();
            switch (this.getState()) {
                case SCENTING:
                    this.scentingAnimationState.startIfStopped(this.tickCount);
                    break;
                case SNIFFING:
                    this.sniffingAnimationState.startIfStopped(this.tickCount);
                    break;
                case DIGGING:
                    this.diggingAnimationState.startIfStopped(this.tickCount);
                    break;
                case RISING:
                    this.risingAnimationState.startIfStopped(this.tickCount);
                    break;
                case FEELING_HAPPY:
                    this.feelingHappyAnimationState.startIfStopped(this.tickCount);
                    break;
                default:
                    break;
            }
            this.stateTicks = 0;
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }

    private void stopAnimations() {
        this.diggingAnimationState.stop();
        this.sniffingAnimationState.stop();
        this.risingAnimationState.stop();
        this.feelingHappyAnimationState.stop();
        this.scentingAnimationState.stop();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions size = super.getDimensions(pose);
        return this.getState() == State.DIGGING ? EntityDimensions.scalable(size.width, size.height - 0.4F * this.getScale()) : size;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
        return size.height * 0.6F;
    }

    // --- digging ---

    private boolean canSniff() {
        return !this.tempted && !this.panicGoal.isRunning() && !this.isInWater() && !this.isInLove() && this.isOnGround() && !this.isPassenger();
    }

    private boolean canDig() {
        return !this.panicGoal.isRunning() && !this.tempted && !this.isBaby() && !this.isInWater() && this.isOnGround() && !this.isPassenger()
                && this.canDig(this.getHeadBlock().below());
    }

    private boolean canDig(BlockPos pos) {
        if (!this.level.getBlockState(pos).is(DIGGABLE) || this.exploredPositions.contains(pos)) {
            return false;
        }
        Path path = this.getNavigation().createPath(pos, 1);
        return path != null && path.canReach();
    }

    @Nullable
    private BlockPos findDigPosition() {
        for (int i = 0; i < 5; i++) {
            Vec3 place = LandRandomPos.getPos(this, 10 + 2 * i, 3);
            if (place != null) {
                BlockPos pos = new BlockPos(place).below();
                if (this.level.getWorldBorder().isWithinBounds(pos) && this.canDig(pos)) {
                    return pos;
                }
            }
        }
        return null;
    }

    private Vec3 getHeadPosition() {
        return this.position().add(this.getForward().scale(2.25D));
    }

    private BlockPos getHeadBlock() {
        Vec3 head = this.getHeadPosition();
        return new BlockPos(head.x, this.getY() + 0.2D, head.z);
    }

    private void rememberDugPosition() {
        this.exploredPositions.add(this.getOnPos().immutable());
        while (this.exploredPositions.size() > REMEMBERED_POSITIONS) {
            this.exploredPositions.remove(0);
        }
    }

    private void dropSeed(ServerLevel level) {
        BlockPos head = this.getHeadBlock();
        LootContext.Builder context = new LootContext.Builder(level)
                .withRandom(this.random)
                .withParameter(LootContextParams.ORIGIN, this.getHeadPosition())
                .withParameter(LootContextParams.THIS_ENTITY, this);
        for (ItemStack stack : level.getServer().getLootTables().get(DIGGING_LOOT).getRandomItems(context.create(LootContextParamSets.GIFT))) {
            ItemEntity item = new ItemEntity(level, head.getX(), head.getY(), head.getZ(), stack);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
        this.playSound(ModSounds.SNIFFER_DROP_SEED.get(), 1.0F, 1.0F);
    }

    private void showDiggingParticles() {
        BlockPos head = this.getHeadBlock();
        BlockState ground = this.level.getBlockState(head.below());
        if (ground.getRenderShape() == RenderShape.INVISIBLE) {
            return;
        }
        for (int i = 0; i < 30; i++) {
            this.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, ground), head.getX() + 0.5D, head.getY() - 0.15D, head.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
        }
        if (this.tickCount % 10 == 0) {
            this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), ground.getSoundType().getHitSound(), this.getSoundSource(), 0.5F, 0.5F, false);
        }
    }

    @Override
    public void tick() {
        this.stateTicks++;
        if (this.digCooldown > 0) {
            this.digCooldown--;
        }
        if (this.getState() == State.DIGGING) {
            if (this.level.isClientSide) {
                if (this.stateTicks > 34 && this.stateTicks < 120) {
                    this.showDiggingParticles();
                }
            } else if (this.stateTicks == DROP_SEED_DELAY) {
                this.dropSeed((ServerLevel) this.level);
            }
            if (this.tickCount % 10 == 0) {
                this.level.gameEvent(GameEvent.ENTITY_SHAKE, this.getHeadBlock(), GameEvent.Context.of(this));
            }
        } else if (this.isSearching() && this.level.isClientSide && this.tickCount % 20 == 0) {
            this.level.playLocalSound(this.getX(), this.getY(), this.getZ(), ModSounds.SNIFFER_SEARCHING.get(), this.getSoundSource(), 1.0F, 1.0F, false);
        }
        super.tick();
    }

    @Override
    public void die(DamageSource source) {
        this.transitionTo(State.IDLING);
        super.die(source);
    }

    // --- an animal like the others ---

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.TORCHFLOWER_SEEDS.get());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        boolean food = this.isFood(player.getItemInHand(hand));
        boolean baby = this.isBaby();
        InteractionResult result = super.mobInteract(player, hand);
        if (food && result.consumesAction()) {
            if (baby) {
                fr.frostbreker.onetwenty.events.ModAdvancements.grant(player, "husbandry/feed_snifflet", "feed_snifflet");
            }
            this.level.playSound(null, this, ModSounds.SNIFFER_EAT.get(), SoundSource.NEUTRAL, 1.0F, Mth.randomBetween(this.random, 0.8F, 1.2F));
        }
        return result;
    }

    private boolean isFreeToMate() {
        State state = this.getState();
        return state == State.IDLING || state == State.SCENTING || state == State.FEELING_HAPPY;
    }

    @Override
    public boolean canMate(Animal other) {
        return other instanceof SnifferEntity && this.isFreeToMate() && ((SnifferEntity) other).isFreeToMate() && super.canMate(other);
    }

    /** Two sniffers lay an egg instead of having a baby. */
    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal mate) {
        ItemEntity egg = new ItemEntity(level, this.getX(), this.getY(), this.getZ(), new ItemStack(ModBlocks.SNIFFER_EGG.get()));
        egg.setDefaultPickUpDelay();
        this.finishBreeding(level, mate);
        this.playSound(ModSounds.SNIFFER_EGG_PLOP.get(), 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 0.5F);
        level.addFreshEntity(egg);
    }

    private void finishBreeding(ServerLevel level, Animal mate) {
        ServerPlayer player = this.getLoveCause() != null ? this.getLoveCause() : mate.getLoveCause();
        if (player != null) {
            player.awardStat(Stats.ANIMALS_BRED);
            CriteriaTriggers.BRED_ANIMALS.trigger(player, this, mate, null);
        }
        this.setAge(6000);
        mate.setAge(6000);
        this.resetLove();
        mate.resetLove();
        level.broadcastEntityEvent(this, (byte) 18);
        if (level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            level.addFreshEntity(new ExperienceOrb(level, this.getX(), this.getY(), this.getZ(), this.random.nextInt(7) + 1));
        }
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntityTypes.SNIFFER.get().create(level);
    }

    /** A snifflet needs 40 minutes to grow, twice the time of the other animals. */
    @Override
    public void setBaby(boolean baby) {
        this.setAge(baby ? -48000 : 0);
    }

    @Override
    protected void jumpFromGround() {
        super.jumpFromGround();
        if (this.moveControl.getSpeedModifier() > 0.0D && this.getDeltaMovement().horizontalDistanceSqr() < 0.01D) {
            this.moveRelative(0.1F, new Vec3(0.0D, 0.0D, 1.0D));
        }
    }

    @Override
    public double getPassengersRidingOffset() {
        return 1.8D;
    }

    @Override
    public int getMaxHeadYRot() {
        return 50;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(0.6D);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(ModSounds.SNIFFER_STEP.get(), 0.15F, 1.0F);
    }

    @Override
    public SoundEvent getEatingSound(ItemStack stack) {
        return ModSounds.SNIFFER_EAT.get();
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.canPlayDiggingSound() ? null : ModSounds.SNIFFER_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SNIFFER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SNIFFER_DEATH.get();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        long[] explored = new long[this.exploredPositions.size()];
        for (int i = 0; i < explored.length; i++) {
            explored[i] = this.exploredPositions.get(i).asLong();
        }
        tag.putLongArray("ExploredPositions", explored);
        tag.putInt("DigCooldown", this.digCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.exploredPositions.clear();
        for (long pos : tag.getLongArray("ExploredPositions")) {
            this.exploredPositions.add(BlockPos.of(pos));
        }
        this.digCooldown = tag.getInt("DigCooldown");
    }

    // --- goals ---

    /** Sniffs the air without looking for anything. */
    private final class Scenting extends IdleGoal.Activity {
        private Scenting() {
            super(40, 80);
        }

        @Override
        public boolean start() {
            SnifferEntity.this.transitionTo(State.SCENTING);
            return true;
        }

        @Override
        public void stop(boolean finished) {
            SnifferEntity.this.transitionTo(State.IDLING);
        }
    }

    /** Smells the ground, then chooses the place to dig. */
    private final class Sniffing extends IdleGoal.Activity {
        private Sniffing() {
            super(40, 80);
        }

        @Override
        public boolean start() {
            if (SnifferEntity.this.isBaby() || SnifferEntity.this.digCooldown > 0 || !SnifferEntity.this.getNavigation().isDone()
                    || !SnifferEntity.this.canSniff()) {
                return false;
            }
            SnifferEntity.this.transitionTo(State.SNIFFING);
            return true;
        }

        @Override
        public boolean canContinue() {
            return SnifferEntity.this.canSniff();
        }

        @Override
        public void stop(boolean finished) {
            SnifferEntity.this.transitionTo(State.IDLING);
            if (finished) {
                SnifferEntity.this.digTarget = SnifferEntity.this.findDigPosition();
            }
        }
    }

    /** Walks to the chosen place with the nose on the ground. */
    private final class SearchGoal extends Goal {
        private int ticks;

        private SearchGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return SnifferEntity.this.digTarget != null && !SnifferEntity.this.readyToDig && SnifferEntity.this.canSniff();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.ticks = 0;
            BlockPos target = SnifferEntity.this.digTarget;
            SnifferEntity.this.getNavigation().moveTo(SnifferEntity.this.getNavigation().createPath(target, 0), 1.25D);
            SnifferEntity.this.transitionTo(State.SEARCHING);
        }

        @Override
        public boolean canContinueToUse() {
            return SnifferEntity.this.digTarget != null && this.ticks < 600 && SnifferEntity.this.canSniff() && !SnifferEntity.this.getNavigation().isDone();
        }

        @Override
        public void tick() {
            this.ticks++;
        }

        @Override
        public void stop() {
            SnifferEntity.this.getNavigation().stop();
            SnifferEntity.this.digTarget = null;
            SnifferEntity.this.readyToDig = SnifferEntity.this.canDig() && SnifferEntity.this.canSniff();
            if (!SnifferEntity.this.readyToDig) {
                SnifferEntity.this.transitionTo(State.IDLING);
            }
        }
    }

    /** Digs for 8 to 9 seconds, then stands up for 2 seconds. */
    private final class DigGoal extends Goal {
        private int ticks;
        private int duration;
        private boolean rising;

        private DigGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return SnifferEntity.this.readyToDig;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.ticks = 0;
            this.rising = false;
            this.duration = 160 + SnifferEntity.this.random.nextInt(21);
            SnifferEntity.this.getNavigation().stop();
            SnifferEntity.this.transitionTo(State.DIGGING);
        }

        @Override
        public boolean canContinueToUse() {
            return SnifferEntity.this.readyToDig && (this.rising || SnifferEntity.this.canDig() && !SnifferEntity.this.isInLove());
        }

        @Override
        public void tick() {
            if (++this.ticks < this.duration || !SnifferEntity.this.readyToDig) {
                return;
            }
            if (this.rising) {
                SnifferEntity.this.rememberDugPosition();
                SnifferEntity.this.happy = true;
                SnifferEntity.this.readyToDig = false;
            } else {
                this.rising = true;
                this.duration += 40;
                SnifferEntity.this.digCooldown = DIG_COOLDOWN;
                SnifferEntity.this.transitionTo(State.RISING);
            }
        }

        @Override
        public void stop() {
            SnifferEntity.this.resetSniffing();
        }
    }

    /** Enjoys the found seed for 2 to 5 seconds. */
    private final class HappyGoal extends Goal {
        private int ticks;

        private HappyGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return SnifferEntity.this.happy;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.ticks = 40 + SnifferEntity.this.random.nextInt(61);
            SnifferEntity.this.transitionTo(State.FEELING_HAPPY);
        }

        @Override
        public boolean canContinueToUse() {
            return this.ticks > 0;
        }

        @Override
        public void tick() {
            this.ticks--;
        }

        @Override
        public void stop() {
            SnifferEntity.this.happy = false;
            SnifferEntity.this.transitionTo(State.IDLING);
        }
    }
}
