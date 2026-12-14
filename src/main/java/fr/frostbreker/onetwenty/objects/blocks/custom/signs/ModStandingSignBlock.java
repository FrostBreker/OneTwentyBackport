package fr.frostbreker.onetwenty.objects.blocks.custom.signs;

import fr.frostbreker.onetwenty.objects.blocks.ModSignBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.WoodType;

public class ModStandingSignBlock extends StandingSignBlock {
    public ModStandingSignBlock(Properties p_56990_, WoodType p_56991_) {
        super(p_56990_, p_56991_);
    }

    @Override
    public TileEntity newBlockEntity(net.minecraft.world.IBlockReader level) {
        return new ModSignBlockEntity();
    }
}
