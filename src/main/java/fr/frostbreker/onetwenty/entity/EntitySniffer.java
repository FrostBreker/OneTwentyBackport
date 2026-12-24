package fr.frostbreker.onetwenty.entity;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.ai.IdleAI;
import fr.frostbreker.onetwenty.entity.ai.PanicAwhileAI;
import fr.frostbreker.onetwenty.init.ModAdvancements;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModItems;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.pathfinding.Path;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.stats.StatList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The Sniffer. It scents the air, sniffs for a place to dig, walks there with its nose on the ground, digs for a
 * seed and stands up again. It never digs the last 20 places again and rests for 8 minutes after a dig.
 */
public class EntitySniffer extends EntityAnimal {
    public static final ResourceLocation DIGGING_LOOT = OneTwentyMod.id("gameplay/sniffer_digging");
    /** The names of the blocks, whatever mod they come from. The dirt of this version holds coarse dirt and podzol. */
    private static final Set<String> DIGGABLE = new HashSet<>(Arrays.asList("dirt", "grass", "rooted_dirt", "moss_block", "mud", "muddy_mangrove_roots"));
    private static final DataParameter<Integer> STATE = EntityDataManager.createKey(EntitySniffer.class, DataSerializers.VARINT);
    private static final float WIDTH = 1.9F;
    private static final float HEIGHT = 1.75F;
    private static final int REMEMBERED_POSITIONS = 20;
    private static final int DIG_COOLDOWN = 9600;
    private static final int DROP_SEED_DELAY = 120;
    private static final int BABY_AGE = -48000;
    private static final int ADULT_REST = 6000;
    private static final byte DIGGING_SOUND_EVENT = 63;
    private static final byte HEARTS_EVENT = 18;

    public final AnimationState feelingHappyAnimationState = new AnimationState();
    public final AnimationState scentingAnimationState = new AnimationState();
    public final AnimationState sniffingAnimationState = new AnimationState();
    public final AnimationState diggingAnimationState = new AnimationState();
    public final AnimationState risingAnimationState = new AnimationState();
    private final List<BlockPos> exploredPositions = new ArrayList<>();
    private PanicAwhileAI panic;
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

    public EntitySniffer(World world) {
        super(world);
        this.setSize(WIDTH, HEIGHT);
        this.setPathPriority(PathNodeType.WATER, -1.0F);
    }

    @Override
    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(14.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.1D);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(STATE, 0);
    }

    @Override
    protected void initEntityAI() {
        this.panic = new PanicAwhileAI(this, 2.0D) {
            @Override
            public void startExecuting() {
                EntitySniffer.this.resetSniffing();
                EntitySniffer.this.setPathPriority(PathNodeType.WATER, 0.0F);
                super.startExecuting();
            }

            @Override
            public void resetTask() {
                super.resetTask();
                EntitySniffer.this.setPathPriority(PathNodeType.WATER, -1.0F);
            }
        };
        this.tasks.addTask(0, new EntityAISwimming(this));
        this.tasks.addTask(1, this.panic);
        this.tasks.addTask(2, new DigAI());
        this.tasks.addTask(3, new SearchAI());
        this.tasks.addTask(4, new EntityAIMate(this, 1.0D) {
            @Override
            public void startExecuting() {
                EntitySniffer.this.resetSniffing();
                super.startExecuting();
            }
        });
        this.tasks.addTask(5, new EntityAITempt(this, 1.25D, ModItems.TORCHFLOWER_SEEDS, false) {
            @Override
            public void startExecuting() {
                EntitySniffer.this.resetSniffing();
                EntitySniffer.this.tempted = true;
                super.startExecuting();
            }

            @Override
            public void resetTask() {
                super.resetTask();
                EntitySniffer.this.tempted = false;
            }
        });
        this.tasks.addTask(6, new HappyAI());
        this.tasks.addTask(7, new IdleAI(this, 1.0D)
                .addWalkToLookTarget(2)
                .add(1, new Scenting())
                .add(1, new Sniffing())
                .addLookAtPlayer(1)
                .addStroll(1)
                .addNothing(2, 5, 20));
    }

    // --- states ---

    public State getState() {
        return State.values()[MathHelper.clamp(this.dataManager.get(STATE), 0, State.values().length - 1)];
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
                this.playSound(ModSounds.SNIFFER_SCENTING, 1.0F, this.isChild() ? 1.3F : 1.0F);
                break;
            case SNIFFING:
                this.playSound(ModSounds.SNIFFER_SNIFFING, 1.0F, 1.0F);
                break;
            case RISING:
                this.playSound(ModSounds.SNIFFER_DIGGING_STOP, 1.0F, 1.0F);
                break;
            case FEELING_HAPPY:
                this.playSound(ModSounds.SNIFFER_HAPPY, 1.0F, 1.0F);
                break;
            default:
                break;
        }
        this.dataManager.set(STATE, state.ordinal());
        if (state == State.DIGGING) {
            this.world.setEntityState(this, DIGGING_SOUND_EVENT);
        }
    }

    private void resetSniffing() {
        this.readyToDig = false;
        this.digTarget = null;
        this.transitionTo(State.IDLING);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void handleStatusUpdate(byte id) {
        if (id == DIGGING_SOUND_EVENT) {
            OneTwentyMod.proxy.playDiggingSound(this);
        } else {
            super.handleStatusUpdate(id);
        }
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if (STATE.equals(key)) {
            State state = this.getState();
            animateWhen(this.scentingAnimationState, state == State.SCENTING, this.ticksExisted);
            animateWhen(this.sniffingAnimationState, state == State.SNIFFING, this.ticksExisted);
            animateWhen(this.diggingAnimationState, state == State.DIGGING, this.ticksExisted);
            animateWhen(this.risingAnimationState, state == State.RISING, this.ticksExisted);
            animateWhen(this.feelingHappyAnimationState, state == State.FEELING_HAPPY, this.ticksExisted);
            this.stateTicks = 0;
            this.setSize(WIDTH, state == State.DIGGING ? HEIGHT - 0.4F : HEIGHT);
            this.setScaleForAge(this.isChild());
        }
    }

    private static void animateWhen(AnimationState animation, boolean active, int ticks) {
        animation.stop();
        if (active) {
            animation.start(ticks);
        }
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.6F;
    }

    // --- digging ---

    private boolean canSniff() {
        return !this.tempted && !this.panic.isRunning() && !this.isInWater() && !this.isInLove() && this.onGround && !this.isRiding();
    }

    private boolean canDig() {
        return !this.panic.isRunning() && !this.tempted && !this.isChild() && !this.isInWater() && this.onGround && !this.isRiding()
                && this.canDig(this.getHeadBlock().down());
    }

    private boolean canDig(BlockPos pos) {
        ResourceLocation block = this.world.getBlockState(pos).getBlock().getRegistryName();
        if (block == null || !DIGGABLE.contains(block.getPath()) || this.exploredPositions.contains(pos)) {
            return false;
        }
        Path path = this.getNavigator().getPathToPos(pos.up());
        PathPoint end = path == null ? null : path.getFinalPathPoint();
        return end != null && Math.abs(end.x - pos.getX()) + Math.abs(end.y - pos.getY() - 1) + Math.abs(end.z - pos.getZ()) <= 1;
    }

    @Nullable
    private BlockPos findDigPosition() {
        for (int i = 0; i < 5; i++) {
            BlockPos pos = this.findGround(10 + 2 * i, 3);
            if (pos != null && this.world.getWorldBorder().contains(pos) && this.canDig(pos)) {
                return pos;
            }
        }
        return null;
    }

    /** A block at random that has room above it. */
    @Nullable
    private BlockPos findGround(int range, int height) {
        for (int i = 0; i < 10; i++) {
            BlockPos pos = new BlockPos(this).add(this.rand.nextInt(2 * range + 1) - range, this.rand.nextInt(2 * height + 1) - height, this.rand.nextInt(2 * range + 1) - range);
            for (int up = 0; up < 2 * height && this.world.getBlockState(pos).getMaterial().isSolid(); up++) {
                pos = pos.up();
            }
            if (!this.world.getBlockState(pos).getMaterial().isSolid() && this.world.getBlockState(pos.down()).isFullBlock()) {
                return pos.down();
            }
        }
        return null;
    }

    private Vec3d getHeadPosition() {
        return this.getPositionVector().add(Vec3d.fromPitchYaw(this.rotationPitch, this.rotationYaw).scale(2.25D));
    }

    private BlockPos getHeadBlock() {
        Vec3d head = this.getHeadPosition();
        return new BlockPos(head.x, this.posY + 0.2D, head.z);
    }

    private void rememberDugPosition() {
        this.exploredPositions.add(new BlockPos(this.posX, this.posY - 0.2D, this.posZ));
        while (this.exploredPositions.size() > REMEMBERED_POSITIONS) {
            this.exploredPositions.remove(0);
        }
    }

    private void dropSeed(WorldServer world) {
        BlockPos head = this.getHeadBlock();
        LootContext context = new LootContext.Builder(world).withLootedEntity(this).build();
        for (ItemStack stack : world.getLootTableManager().getLootTableFromLocation(DIGGING_LOOT).generateLootForPools(this.rand, context)) {
            EntityItem item = new EntityItem(world, head.getX(), head.getY(), head.getZ(), stack);
            item.setDefaultPickupDelay();
            world.spawnEntity(item);
        }
        this.playSound(ModSounds.SNIFFER_DROP_SEED, 1.0F, 1.0F);
    }

    private void showDiggingParticles() {
        BlockPos head = this.getHeadBlock();
        IBlockState ground = this.world.getBlockState(head.down());
        if (ground.getRenderType() == EnumBlockRenderType.INVISIBLE) {
            return;
        }
        for (int i = 0; i < 30; i++) {
            this.world.spawnParticle(EnumParticleTypes.BLOCK_CRACK, head.getX() + 0.5D, head.getY() - 0.15D, head.getZ() + 0.5D, 0.0D, 0.0D, 0.0D, Block.getStateId(ground));
        }
        if (this.ticksExisted % 10 == 0) {
            this.world.playSound(this.posX, this.posY, this.posZ, ground.getBlock().getSoundType(ground, this.world, head.down(), this).getHitSound(), this.getSoundCategory(), 0.5F, 0.5F, false);
        }
    }

    @Override
    public void onUpdate() {
        this.stateTicks++;
        if (this.digCooldown > 0) {
            this.digCooldown--;
        }
        if (this.getState() == State.DIGGING) {
            if (this.world.isRemote) {
                if (this.stateTicks > 34 && this.stateTicks < DROP_SEED_DELAY) {
                    this.showDiggingParticles();
                }
            } else if (this.stateTicks == DROP_SEED_DELAY) {
                this.dropSeed((WorldServer) this.world);
            }
        } else if (this.isSearching() && this.world.isRemote && this.ticksExisted % 20 == 0) {
            this.world.playSound(this.posX, this.posY, this.posZ, ModSounds.SNIFFER_SEARCHING, this.getSoundCategory(), 1.0F, 1.0F, false);
        }
        super.onUpdate();
    }

    @Override
    public void onDeath(DamageSource source) {
        this.transitionTo(State.IDLING);
        super.onDeath(source);
    }

    // --- an animal like the others ---

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.getItem() == ModItems.TORCHFLOWER_SEEDS;
    }

    @Override
    public boolean processInteract(EntityPlayer player, EnumHand hand) {
        boolean food = this.isBreedingItem(player.getHeldItem(hand));
        boolean child = this.isChild();
        boolean done = super.processInteract(player, hand);
        if (food && done && !this.world.isRemote) {
            if (child) {
                ModAdvancements.grant(player, "husbandry/feed_snifflet");
            }
            this.world.playSound(null, this.posX, this.posY, this.posZ, ModSounds.SNIFFER_EAT, SoundCategory.NEUTRAL, 1.0F, 0.8F + this.rand.nextFloat() * 0.4F);
        }
        return done;
    }

    private boolean isFreeToMate() {
        State state = this.getState();
        return state == State.IDLING || state == State.SCENTING || state == State.FEELING_HAPPY;
    }

    @Override
    public boolean canMateWith(EntityAnimal other) {
        return other instanceof EntitySniffer && this.isFreeToMate() && ((EntitySniffer) other).isFreeToMate() && super.canMateWith(other);
    }

    /** Two sniffers lay an egg instead of having a baby. A spawn egg used on a sniffer asks for the child of that sniffer alone. */
    @Nullable
    @Override
    public EntityAgeable createChild(EntityAgeable mate) {
        if (mate == this || !(mate instanceof EntitySniffer)) {
            return new EntitySniffer(this.world);
        }
        this.layEgg((EntitySniffer) mate);
        return null;
    }

    private void layEgg(EntitySniffer mate) {
        EntityItem egg = new EntityItem(this.world, this.posX, this.posY, this.posZ, new ItemStack(ModBlocks.SNIFFER_EGG));
        egg.setDefaultPickupDelay();
        EntityPlayerMP player = this.getLoveCause() != null ? this.getLoveCause() : mate.getLoveCause();
        if (player != null) {
            player.addStat(StatList.ANIMALS_BRED);
            CriteriaTriggers.BRED_ANIMALS.trigger(player, this, mate, null);
        }
        this.setGrowingAge(ADULT_REST);
        mate.setGrowingAge(ADULT_REST);
        this.resetInLove();
        mate.resetInLove();
        this.world.setEntityState(this, HEARTS_EVENT);
        if (this.world.getGameRules().getBoolean("doMobLoot")) {
            this.world.spawnEntity(new EntityXPOrb(this.world, this.posX, this.posY, this.posZ, this.rand.nextInt(7) + 1));
        }
        this.playSound(ModSounds.SNIFFER_EGG_PLOP, 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.2F + 0.5F);
        this.world.spawnEntity(egg);
    }

    /** A snifflet needs 40 minutes to grow, twice the time that the game gives to a new baby. */
    @Override
    public void setGrowingAge(int age) {
        super.setGrowingAge(age == BABY_AGE / 2 && this.ticksExisted == 0 ? BABY_AGE : age);
    }

    @Override
    protected void jump() {
        super.jump();
        if (this.moveHelper.getSpeed() > 0.0D && this.motionX * this.motionX + this.motionZ * this.motionZ < 0.01D) {
            this.moveRelative(0.0F, 0.0F, 1.0F, 0.1F);
        }
    }

    @Override
    public double getMountedYOffset() {
        return 1.8D;
    }

    @Override
    protected void playStepSound(BlockPos pos, Block block) {
        this.playSound(ModSounds.SNIFFER_STEP, 0.15F, 1.0F);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.canPlayDiggingSound() ? null : ModSounds.SNIFFER_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SNIFFER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SNIFFER_DEATH;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        NBTTagList explored = new NBTTagList();
        for (BlockPos pos : this.exploredPositions) {
            explored.appendTag(new NBTTagLong(pos.toLong()));
        }
        tag.setTag("ExploredPositions", explored);
        tag.setInteger("DigCooldown", this.digCooldown);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.exploredPositions.clear();
        NBTTagList explored = tag.getTagList("ExploredPositions", 4);
        for (int i = 0; i < explored.tagCount(); i++) {
            this.exploredPositions.add(BlockPos.fromLong(((NBTTagLong) explored.get(i)).getLong()));
        }
        this.digCooldown = tag.getInteger("DigCooldown");
    }

    // --- tasks ---

    /** Sniffs the air without looking for anything. */
    private final class Scenting extends IdleAI.Activity {
        private Scenting() {
            super(40, 80);
        }

        @Override
        public boolean start() {
            EntitySniffer.this.transitionTo(State.SCENTING);
            return true;
        }

        @Override
        public void stop(boolean finished) {
            EntitySniffer.this.transitionTo(State.IDLING);
        }
    }

    /** Smells the ground, then chooses the place to dig. */
    private final class Sniffing extends IdleAI.Activity {
        private Sniffing() {
            super(40, 80);
        }

        @Override
        public boolean start() {
            if (EntitySniffer.this.isChild() || EntitySniffer.this.digCooldown > 0 || !EntitySniffer.this.getNavigator().noPath()
                    || !EntitySniffer.this.canSniff()) {
                return false;
            }
            EntitySniffer.this.transitionTo(State.SNIFFING);
            return true;
        }

        @Override
        public boolean canContinue() {
            return EntitySniffer.this.canSniff();
        }

        @Override
        public void stop(boolean finished) {
            EntitySniffer.this.transitionTo(State.IDLING);
            if (finished) {
                EntitySniffer.this.digTarget = EntitySniffer.this.findDigPosition();
            }
        }
    }

    /** Walks to the chosen place with the nose on the ground. */
    private final class SearchAI extends EntityAIBase {
        private int ticks;

        private SearchAI() {
            this.setMutexBits(1 | 2 | 4);
        }

        @Override
        public boolean shouldExecute() {
            return EntitySniffer.this.digTarget != null && !EntitySniffer.this.readyToDig && EntitySniffer.this.canSniff();
        }

        @Override
        public void startExecuting() {
            this.ticks = 0;
            BlockPos target = EntitySniffer.this.digTarget;
            EntitySniffer.this.getNavigator().setPath(EntitySniffer.this.getNavigator().getPathToPos(target.up()), 1.25D);
            EntitySniffer.this.transitionTo(State.SEARCHING);
        }

        @Override
        public boolean shouldContinueExecuting() {
            return EntitySniffer.this.digTarget != null && this.ticks < 600 && EntitySniffer.this.canSniff() && !EntitySniffer.this.getNavigator().noPath();
        }

        @Override
        public void updateTask() {
            this.ticks++;
        }

        @Override
        public void resetTask() {
            EntitySniffer.this.getNavigator().clearPath();
            EntitySniffer.this.digTarget = null;
            EntitySniffer.this.readyToDig = EntitySniffer.this.canDig() && EntitySniffer.this.canSniff();
            if (!EntitySniffer.this.readyToDig) {
                EntitySniffer.this.transitionTo(State.IDLING);
            }
        }
    }

    /** Digs for 8 to 9 seconds, then stands up for 2 seconds. */
    private final class DigAI extends EntityAIBase {
        private int ticks;
        private int duration;
        private boolean rising;

        private DigAI() {
            this.setMutexBits(1 | 2 | 4);
        }

        @Override
        public boolean shouldExecute() {
            return EntitySniffer.this.readyToDig;
        }

        @Override
        public void startExecuting() {
            this.ticks = 0;
            this.rising = false;
            this.duration = 160 + EntitySniffer.this.rand.nextInt(21);
            EntitySniffer.this.getNavigator().clearPath();
            EntitySniffer.this.transitionTo(State.DIGGING);
        }

        @Override
        public boolean shouldContinueExecuting() {
            return EntitySniffer.this.readyToDig && (this.rising || EntitySniffer.this.canDig() && !EntitySniffer.this.isInLove());
        }

        @Override
        public void updateTask() {
            if (++this.ticks < this.duration || !EntitySniffer.this.readyToDig) {
                return;
            }
            if (this.rising) {
                EntitySniffer.this.rememberDugPosition();
                EntitySniffer.this.happy = true;
                EntitySniffer.this.readyToDig = false;
            } else {
                this.rising = true;
                this.duration += 40;
                EntitySniffer.this.digCooldown = DIG_COOLDOWN;
                EntitySniffer.this.transitionTo(State.RISING);
            }
        }

        @Override
        public void resetTask() {
            EntitySniffer.this.resetSniffing();
        }
    }

    /** Enjoys the found seed for 2 to 5 seconds. */
    private final class HappyAI extends EntityAIBase {
        private int ticks;

        private HappyAI() {
            this.setMutexBits(1);
        }

        @Override
        public boolean shouldExecute() {
            return EntitySniffer.this.happy;
        }

        @Override
        public void startExecuting() {
            this.ticks = 40 + EntitySniffer.this.rand.nextInt(61);
            EntitySniffer.this.transitionTo(State.FEELING_HAPPY);
        }

        @Override
        public boolean shouldContinueExecuting() {
            return this.ticks > 0;
        }

        @Override
        public void updateTask() {
            this.ticks--;
        }

        @Override
        public void resetTask() {
            EntitySniffer.this.happy = false;
            EntitySniffer.this.transitionTo(State.IDLING);
        }
    }
}
