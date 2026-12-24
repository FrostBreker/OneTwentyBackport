package fr.frostbreker.onetwenty.block.tile;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;

/** Counts how long the ears have been moving. Only the client needs it. */
public class TileEntityPiglinHead extends TileEntity implements ITickable {
    private int ticks;
    private boolean moving;

    @Override
    public void update() {
        if (this.world.isRemote) {
            this.moving = this.world.isBlockPowered(this.pos);
            if (this.moving) {
                this.ticks++;
            }
        }
    }

    public float getAnimation(float partialTicks) {
        return this.moving ? this.ticks + partialTicks : this.ticks;
    }
}
