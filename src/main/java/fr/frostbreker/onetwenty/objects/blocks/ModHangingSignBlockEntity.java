package fr.frostbreker.onetwenty.objects.blocks;

import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.math.AxisAlignedBB;

public class ModHangingSignBlockEntity extends SignTileEntity {
    public ModHangingSignBlockEntity() {
        super();
    }

    @Override
    public TileEntityType<?> getType() {
        return ModBlockEntities.HANGING_SIGN_BLOCK_ENTITIES.get();
    }

    /** The game takes the shape of collisions, which a sign does not have: then it may vanish when the player looks along an axis. */
    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return new AxisAlignedBB(this.worldPosition);
    }
}
