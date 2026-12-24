package fr.frostbreker.onetwenty.objects.blocks;

import net.minecraft.tileentity.SkullTileEntity;
import net.minecraft.tileentity.TileEntityType;

/** Moves the ears while the head has a redstone signal. */
public class PiglinHeadBlockEntity extends SkullTileEntity {
    private int ticks;
    private boolean moving;

    @Override
    public TileEntityType<?> getType() {
        return ModBlockEntities.PIGLIN_HEAD.get();
    }

    @Override
    public void tick() {
        this.moving = this.level != null && this.level.isClientSide && this.level.hasNeighborSignal(this.worldPosition);
        if (this.moving) {
            this.ticks++;
        }
    }

    @Override
    public float getMouthAnimation(float partialTick) {
        return this.moving ? this.ticks + partialTick : this.ticks;
    }
}
