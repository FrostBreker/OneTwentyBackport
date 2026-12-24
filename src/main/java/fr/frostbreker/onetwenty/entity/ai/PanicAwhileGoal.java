package fr.frostbreker.onetwenty.entity.ai;

import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;

import java.util.EnumSet;

/** Runs from place to place for 5 to 6 seconds after a hit, or to the nearest water when on fire. */
public class PanicAwhileGoal extends Goal {
    private final CreatureEntity mob;
    private final double speed;
    private int ticksLeft;
    private boolean running;

    public PanicAwhileGoal(CreatureEntity mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
    }

    public boolean isRunning() {
        return this.running;
    }

    @Override
    public boolean canUse() {
        return this.mob.getLastDamageSource() != null
                && (this.mob.getLastHurtByMob() != null || this.mob.isOnFire());
    }

    @Override
    public boolean canContinueToUse() {
        return this.ticksLeft > 0;
    }

    @Override
    public void start() {
        this.running = true;
        this.ticksLeft = 100 + this.mob.getRandom().nextInt(21);
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.running = false;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.ticksLeft--;
        if (!this.mob.getNavigation().isDone()) {
            return;
        }
        Vector3d target = this.mob.isOnFire() ? this.findWater() : null;
        if (target == null) {
            target = RandomPositionGenerator.getPos(this.mob, 5, 4);
        }
        if (target != null) {
            this.mob.getNavigation().moveTo(target.x, target.y, target.z, this.speed);
        }
    }

    private Vector3d findWater() {
        BlockPos center = this.mob.blockPosition();
        BlockPos best = null;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-5, -1, -5), center.offset(5, 1, 5))) {
            if (this.mob.level.getFluidState(pos).is(FluidTags.WATER) && (best == null || pos.distSqr(center) < best.distSqr(center))) {
                best = pos.immutable();
            }
        }
        return best == null ? null : Vector3d.atBottomCenterOf(best);
    }
}
