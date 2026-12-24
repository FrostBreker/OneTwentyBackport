package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.objects.blocks.PiglinHeadBlockEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.SkullBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;

public class PiglinHeadBlock extends SkullBlock {
    /** The kind of skull, for the maps of the game that hold the models and the textures. */
    public static final SkullBlock.ISkullType TYPE = new SkullBlock.ISkullType() {
    };
    private static final VoxelShape PIGLIN_SHAPE = box(3.0D, 0.0D, 3.0D, 13.0D, 8.0D, 13.0D);

    public PiglinHeadBlock(AbstractBlock.Properties properties) {
        super(TYPE, properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return PIGLIN_SHAPE;
    }

    @Override
    public TileEntity newBlockEntity(IBlockReader level) {
        return new PiglinHeadBlockEntity();
    }
}
