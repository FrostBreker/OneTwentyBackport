package fr.frostbreker.onetwenty.entity.ai;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;

/** Runs from place to place for 5 to 6 seconds after a hit, or to the nearest water when on fire. */
public class PanicAwhileAI extends EntityAIBase {
    private final EntityCreature mob;
    private final double speed;
    private int ticksLeft;
    private boolean running;

    public PanicAwhileAI(EntityCreature mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        this.setMutexBits(1 | 4);
    }

    public boolean isRunning() {
        return this.running;
    }

    @Override
    public boolean shouldExecute() {
        return this.mob.getLastDamageSource() != null && (this.mob.getRevengeTarget() != null || this.mob.isBurning());
    }

    @Override
    public boolean shouldContinueExecuting() {
        return this.ticksLeft > 0;
    }

    @Override
    public void startExecuting() {
        this.running = true;
        this.ticksLeft = 100 + this.mob.getRNG().nextInt(21);
        this.mob.getNavigator().clearPath();
    }

    @Override
    public void resetTask() {
        this.running = false;
        this.mob.getNavigator().clearPath();
    }

    @Override
    public void updateTask() {
        this.ticksLeft--;
        if (!this.mob.getNavigator().noPath()) {
            return;
        }
        Vec3d target = this.mob.isBurning() ? this.findWater() : null;
        if (target == null) {
            target = RandomPositionGenerator.findRandomTarget(this.mob, 5, 4);
        }
        if (target != null) {
            this.mob.getNavigator().tryMoveToXYZ(target.x, target.y, target.z, this.speed);
        }
    }

    @Nullable
    private Vec3d findWater() {
        BlockPos center = new BlockPos(this.mob);
        BlockPos best = null;
        for (BlockPos pos : BlockPos.getAllInBox(center.add(-5, -1, -5), center.add(5, 1, 5))) {
            if (this.mob.world.getBlockState(pos).getMaterial() == Material.WATER && (best == null || pos.distanceSq(center) < best.distanceSq(center))) {
                best = pos;
            }
        }
        return best == null ? null : new Vec3d(best.getX() + 0.5D, best.getY(), best.getZ() + 0.5D);
    }
}
