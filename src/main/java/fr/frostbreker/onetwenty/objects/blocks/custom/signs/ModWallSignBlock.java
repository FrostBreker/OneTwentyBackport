package fr.frostbreker.onetwenty.objects.blocks.custom.signs;

import fr.frostbreker.onetwenty.objects.blocks.ModSignBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.WallSignBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.WoodType;

public class ModWallSignBlock extends WallSignBlock {
    public ModWallSignBlock(Properties p_58068_, WoodType p_58069_) {
        super(p_58068_, p_58069_);
    }

    @Override
    public TileEntity newBlockEntity(net.minecraft.world.IBlockReader level) {
        return new ModSignBlockEntity();
    }
}
