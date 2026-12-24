package fr.frostbreker.onetwenty.entity;

/** The clock of an animation: it knows since when the animation plays. */
public class AnimationState {
    private static final long STOPPED = Long.MAX_VALUE;
    private long lastTime = STOPPED;
    private long accumulatedTime;

    public void start(int tickCount) {
        this.lastTime = tickCount * 50L;
        this.accumulatedTime = 0L;
    }

    public void startIfStopped(int tickCount) {
        if (!this.isStarted()) {
            this.start(tickCount);
        }
    }

    public void stop() {
        this.lastTime = STOPPED;
    }

    public boolean isStarted() {
        return this.lastTime != STOPPED;
    }

    public void updateTime(float ageInTicks) {
        if (this.isStarted()) {
            long now = (long) (ageInTicks * 50.0F);
            this.accumulatedTime += now - this.lastTime;
            this.lastTime = now;
        }
    }

    public long getAccumulatedTime() {
        return this.accumulatedTime;
    }
}
