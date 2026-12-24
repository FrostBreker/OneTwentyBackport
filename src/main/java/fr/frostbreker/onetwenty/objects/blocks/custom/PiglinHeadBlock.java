package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.objects.blocks.ModBlockEntities;
import fr.frostbreker.onetwenty.objects.blocks.PiglinHeadBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PiglinHeadBlock extends SkullBlock {
    /** The kind of skull, for the maps of the game that hold the models and the textures. */
    public static final SkullBlock.Type TYPE = new SkullBlock.Type() {
    };
    private static final VoxelShape PIGLIN_SHAPE = box(3.0D, 0.0D, 3.0D, 13.0D, 8.0D, 13.0D);

    public PiglinHeadBlock(BlockBehaviour.Properties properties) {
        super(TYPE, properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return PIGLIN_SHAPE;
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
