package fr.frostbreker.onetwenty.entity.custom;

import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.util.math.BlockPos;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.BreedGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtGoal;
import net.minecraft.entity.ai.goal.PanicGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import javax.annotation.Nullable;

import java.util.EnumSet;

public class SnifferEntity extends AnimalEntity {
    private int digCooldown = 200;
    /** Vanilla: a sniffer remembers the last 20 spots it dug and never digs them again. */
    private final java.util.List<BlockPos> exploredPositions = new java.util.ArrayList<>();

    private void storeExplored(BlockPos pos) {
        this.exploredPositions.add(pos.immutable());
        if (this.exploredPositions.size() > 20) this.exploredPositions.remove(0);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        long[] explored = new long[this.exploredPositions.size()];
        for (int i = 0; i < explored.length; i++) explored[i] = this.exploredPositions.get(i).asLong();
        tag.putLongArray("ExploredPositions", explored);
        tag.putInt("DigCooldown", this.digCooldown);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.exploredPositions.clear();
        for (long l : tag.getLongArray("ExploredPositions")) this.exploredPositions.add(BlockPos.of(l));
        if (tag.contains("DigCooldown")) this.digCooldown = tag.getInt("DigCooldown");
    }

    public SnifferEntity(EntityType<? extends AnimalEntity> entityType, World level) {
        super(entityType, level);
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return AnimalEntity.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.1D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1D, Ingredient.of(ModItems.TORCHFLOWER_SEEDS.get()), false));
        this.goalSelector.addGoal(4, new SnifferDigGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomWalkingGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(7, new LookRandomlyGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.digCooldown > 0) {
            this.digCooldown--;
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.getItem() == ModItems.TORCHFLOWER_SEEDS.get();
    }

    @Override
    public void spawnChildFromBreeding(ServerWorld level, AnimalEntity mate) {
        this.setAge(6000);
        mate.setAge(6000);
        this.resetLove();
        mate.resetLove();
        ItemEntity egg = new ItemEntity(level, this.getX(), this.getY(), this.getZ(), new ItemStack(ModBlocks.SNIFFER_EGG.get()));
        level.addFreshEntity(egg);
        this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, 0.8F);
    }

    @Nullable
    @Override
    public AgeableEntity getBreedOffspring(ServerWorld level, AgeableEntity otherParent) {
        return ModEntityTypes.SNIFFER.get().create(level);
    }

    public boolean canDigHere() {
        if (this.isBaby() || this.digCooldown > 0 || !this.isOnGround()) {
            return false;
        }
        if (this.exploredPositions.contains(this.blockPosition().below())) {
            return false;
        }
        BlockState below = this.level.getBlockState(this.blockPosition().below());
        return below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.DIRT) || below.is(Blocks.PODZOL)
                || below.is(Blocks.COARSE_DIRT);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return fr.frostbreker.onetwenty.init.ModSounds.SNIFFER_IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return fr.frostbreker.onetwenty.init.ModSounds.SNIFFER_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return fr.frostbreker.onetwenty.init.ModSounds.SNIFFER_DEATH.get();
    }

    static class SnifferDigGoal extends Goal {
        private final SnifferEntity sniffer;
        private int digTicks;

        public SnifferDigGoal(SnifferEntity sniffer) {
            this.sniffer = sniffer;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.sniffer.canDigHere() && this.sniffer.getRandom().nextInt(120) == 0;
        }

        @Override
        public void start() {
            this.digTicks = 80;
            this.sniffer.getNavigation().stop();
        }

        @Override
        public boolean canContinueToUse() {
            return this.digTicks > 0 && this.sniffer.isOnGround();
        }

        @Override
        public void tick() {
            this.digTicks--;
            if (this.digTicks % 10 == 0 && this.sniffer.level instanceof ServerWorld) {
                ServerWorld serverLevel = (ServerWorld) this.sniffer.level;
                BlockPos belowPos = this.sniffer.blockPosition().below();
                BlockState below = serverLevel.getBlockState(belowPos);
                serverLevel.sendParticles(new BlockParticleData(ParticleTypes.BLOCK, below),
                        this.sniffer.getX(), this.sniffer.getY() + 0.1D, this.sniffer.getZ(),
                        6, 0.3D, 0.1D, 0.3D, 0.05D);
                this.sniffer.playSound(SoundEvents.GRAVEL_BREAK, 0.7F, 0.9F);
            }
            if (this.digTicks == 0 && !this.sniffer.level.isClientSide) {
                ItemStack dugSeed = this.sniffer.getRandom().nextBoolean()
                        ? new ItemStack(ModItems.TORCHFLOWER_SEEDS.get())
                        : new ItemStack(ModItems.PITCHER_POD.get());
                ItemEntity drop = new ItemEntity(this.sniffer.level,
                        this.sniffer.getX(), this.sniffer.getY() + 0.3D, this.sniffer.getZ(), dugSeed);
                drop.setDefaultPickUpDelay();
                this.sniffer.level.addFreshEntity(drop);
                this.sniffer.playSound(SoundEvents.ITEM_PICKUP, 0.8F, 1.0F);
                this.sniffer.storeExplored(this.sniffer.blockPosition().below());
                this.sniffer.digCooldown = 9600; // vanilla: 8 minutes between digs
            }
        }
    }
}
