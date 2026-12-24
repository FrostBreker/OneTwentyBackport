package fr.frostbreker.onetwenty.objects.blocks.custom;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import fr.frostbreker.onetwenty.objects.blocks.PiglinHeadBlockEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.WallSkullBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;

import java.util.Map;

public class PiglinWallHeadBlock extends WallSkullBlock {
    private static final Map<Direction, VoxelShape> SHAPES = Maps.newEnumMap(ImmutableMap.of(
            Direction.NORTH, box(3.0D, 4.0D, 8.0D, 13.0D, 12.0D, 16.0D),
            Direction.SOUTH, box(3.0D, 4.0D, 0.0D, 13.0D, 12.0D, 8.0D),
            Direction.EAST, box(0.0D, 4.0D, 3.0D, 8.0D, 12.0D, 13.0D),
            Direction.WEST, box(8.0D, 4.0D, 3.0D, 16.0D, 12.0D, 13.0D)
    ));

    public PiglinWallHeadBlock(AbstractBlock.Properties properties) {
        super(PiglinHeadBlock.TYPE, properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public TileEntity newBlockEntity(IBlockReader level) {
        return new PiglinHeadBlockEntity();
    }
}
