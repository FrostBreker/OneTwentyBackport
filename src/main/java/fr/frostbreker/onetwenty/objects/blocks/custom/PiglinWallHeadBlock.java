package fr.frostbreker.onetwenty.objects.blocks.custom;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import fr.frostbreker.onetwenty.objects.blocks.ModBlockEntities;
import fr.frostbreker.onetwenty.objects.blocks.PiglinHeadBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

public class PiglinWallHeadBlock extends WallSkullBlock {
    private static final Map<Direction, VoxelShape> SHAPES = Maps.newEnumMap(ImmutableMap.of(
            Direction.NORTH, box(3.0D, 4.0D, 8.0D, 13.0D, 12.0D, 16.0D),
            Direction.SOUTH, box(3.0D, 4.0D, 0.0D, 13.0D, 12.0D, 8.0D),
            Direction.EAST, box(0.0D, 4.0D, 3.0D, 8.0D, 12.0D, 13.0D),
            Direction.WEST, box(8.0D, 4.0D, 3.0D, 16.0D, 12.0D, 13.0D)
    ));

    public PiglinWallHeadBlock(BlockBehaviour.Properties properties) {
        super(PiglinHeadBlock.TYPE, properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PiglinHeadBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? createTickerHelper(type, ModBlockEntities.PIGLIN_HEAD.get(), PiglinHeadBlockEntity::tick) : null;
    }
}
