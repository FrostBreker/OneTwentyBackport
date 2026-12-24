package fr.frostbreker.onetwenty.block.tile;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntitySign;

/** The text of a hanging sign, and whether both its chains meet in the middle of the block above. */
public class TileEntityHangingSign extends TileEntitySign {
    private boolean attached;

    public boolean isAttached() {
        return this.attached;
    }

    public void setAttached(boolean attached) {
        this.attached = attached;
        this.markDirty();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.attached = tag.getBoolean("attached");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setBoolean("attached", this.attached);
        return tag;
    }
}
