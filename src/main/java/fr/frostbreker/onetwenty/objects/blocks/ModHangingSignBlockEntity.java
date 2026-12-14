package fr.frostbreker.onetwenty.objects.blocks;

import net.minecraft.tileentity.TileEntityType;
import net.minecraft.tileentity.SignTileEntity;

public class ModHangingSignBlockEntity extends SignTileEntity {
    public ModHangingSignBlockEntity() {
        super();
    }

    @Override
    public TileEntityType<?> getType() {
        return ModBlockEntities.HANGING_SIGN_BLOCK_ENTITIES.get();
    }
}
