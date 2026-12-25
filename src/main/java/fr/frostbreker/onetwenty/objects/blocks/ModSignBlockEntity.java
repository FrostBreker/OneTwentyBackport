package fr.frostbreker.onetwenty.objects.blocks;

import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.math.AxisAlignedBB;

public class ModSignBlockEntity extends SignTileEntity {
    public ModSignBlockEntity() {
        super();
    }

    @Override
    public TileEntityType<?> getType() {
        return ModBlockEntities.SIGN_BLOCK_ENTITIES.get();
    }

    /** The game takes the shape of collisions, which a sign does not have: then it may vanish when the player looks along an axis. */
    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(this.worldPosition);
    }
}
