package fr.frostbreker.onetwenty.objects.blocks;

import net.minecraft.tileentity.TileEntityType;
import net.minecraft.tileentity.SignTileEntity;

public class ModSignBlockEntity extends SignTileEntity {
    public ModSignBlockEntity() {
        super();
    }

    @Override
    public TileEntityType<?> getType() {
        return ModBlockEntities.SIGN_BLOCK_ENTITIES.get();
    }
}
