package fr.frostbreker.onetwenty.entity.ai;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * What an animal does when nothing else happens: one activity after another, drawn at random by weight, like the
 * idle part of the brains of 1.20.
 */
public class IdleGoal extends Goal {
    protected final PathfinderMob mob;
    private final double speed;
    private final List<Activity> activities = new ArrayList<>();
    private Activity current;
    private int ticksLeft;
    private Player lookTarget;
    private Vec3 lookSide;
    private int lookTicks;

    public IdleGoal(PathfinderMob mob, double speed) {
        this.mob = mob;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    /** Adds an activity that can be drawn {@code weight} times as often as one of weight 1. */
    public IdleGoal add(int weight, Activity activity) {
        for (int i = 0; i < weight; i++) {
            this.activities.add(activity);
        }
        return this;
    }

    public IdleGoal addStroll(int weight) {
        return this.add(weight, new Activity(0, 0) {
            @Override
            public boolean start() {
                Vec3 pos = IdleGoal.this.isWalking() || !IdleGoal.this.canWalk() ? null : LandRandomPos.getPos(IdleGoal.this.mob, 10, 7);
                return pos != null && IdleGoal.this.mob.getNavigation().moveTo(pos.x, pos.y, pos.z, IdleGoal.this.speed);
            }
        });
    }

    public IdleGoal addWalkToLookTarget(int weight) {
        return this.add(weight, new Activity(0, 0) {
            @Override
            public boolean start() {
                Player target = IdleGoal.this.lookTarget;
                return target != null && !IdleGoal.this.isWalking() && IdleGoal.this.canWalk() && IdleGoal.this.mob.distanceToSqr(target) > 9.0D
                        && IdleGoal.this.mob.getNavigation().moveTo(target, IdleGoal.this.speed);
            }
        });
    }

    public IdleGoal addLookAtPlayer(int weight) {
        return this.add(weight, new Activity(0, 0) {
            @Override
            public boolean start() {
                IdleGoal.this.lookAtPlayer();
                return IdleGoal.this.lookTarget != null;
            }
        });
    }

    /** Turns the head to a random side. */
    public IdleGoal addLookAround(int weight) {
        return this.add(weight, new Activity(0, 0) {
            @Override
            public boolean start() {
                if (IdleGoal.this.lookTicks > 0) {
                    return false;
                }
                double angle = IdleGoal.this.mob.getRandom().nextDouble() * Math.PI * 2.0D;
                IdleGoal.this.lookSide = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
                IdleGoal.this.lookTicks = 45 + IdleGoal.this.mob.getRandom().nextInt(46);
                return true;
            }
        });
    }

    public IdleGoal addNothing(int weight, int minTicks, int maxTicks) {
        return this.add(weight, new Activity(minTicks, maxTicks) {
            @Override
            public boolean start() {
                return true;
            }
        });
    }

    public boolean isWalking() {
        return !this.mob.getNavigation().isDone();
    }

    protected boolean canWalk() {
        return true;
    }

    private void lookAtPlayer() {
        Player player = this.mob.level.getNearestPlayer(this.mob, 6.0D);
        if (player != null && this.lookTarget == null) {
            this.lookSide = null;
            this.lookTarget = player;
            this.lookTicks = 45 + this.mob.getRandom().nextInt(46);
        }
    }

    @Override
    public boolean canUse() {
        return true;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void stop() {
        if (this.current != null) {
            this.current.stop(false);
            this.current = null;
        }
        this.lookTarget = null;
        this.lookSide = null;
        this.lookTicks = 0;
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.lookTicks > 0) {
            this.lookTicks--;
        }
        if (this.lookTicks <= 0 || this.lookTarget != null && (!this.lookTarget.isAlive() || this.mob.distanceToSqr(this.lookTarget) > 100.0D)) {
            this.lookTarget = null;
            this.lookSide = null;
        } else if (this.lookTarget != null) {
            this.mob.getLookControl().setLookAt(this.lookTarget, this.mob.getMaxHeadYRot(), this.mob.getMaxHeadXRot());
        } else if (this.lookSide != null) {
            this.mob.getLookControl().setLookAt(this.mob.getX() + this.lookSide.x, this.mob.getEyeY(), this.mob.getZ() + this.lookSide.z);
        }
        if (this.current != null) {
            if (!this.current.canContinue()) {
                this.end(false);
            } else if (--this.ticksLeft <= 0) {
                this.end(true);
            }
            return;
        }
        List<Activity> left = new ArrayList<>(this.activities);
        while (!left.isEmpty()) {
            Activity next = left.get(this.mob.getRandom().nextInt(left.size()));
            if (next.start()) {
                if (next.maxTicks > 0) {
                    this.current = next;
                    this.ticksLeft = next.minTicks + this.mob.getRandom().nextInt(next.maxTicks - next.minTicks + 1);
                }
                return;
            }
            left.removeIf(activity -> activity == next);
        }
    }

    private void end(boolean finished) {
        Activity ended = this.current;
        this.current = null;
        ended.stop(finished);
    }

    /** One thing to do. With no duration it only starts something, such as a walk. */
    public abstract static class Activity {
        private final int minTicks;
        private final int maxTicks;

        protected Activity(int minTicks, int maxTicks) {
            this.minTicks = minTicks;
            this.maxTicks = maxTicks;
        }

        /** Returns false when the animal cannot do that now. */
        public abstract boolean start();

        public boolean canContinue() {
            return true;
        }

        /** @param finished true when the activity lasted its whole time */
        public void stop(boolean finished) {
        }
    }
}
