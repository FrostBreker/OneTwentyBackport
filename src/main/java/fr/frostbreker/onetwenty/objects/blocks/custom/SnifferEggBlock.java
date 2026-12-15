package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import fr.frostbreker.onetwenty.entity.custom.SnifferEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.MathHelper;
import java.util.Random;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.state.IntegerProperty;
import net.minecraft.pathfinding.PathType;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;

public class SnifferEggBlock extends Block {
    public static final IntegerProperty HATCH = BlockStateProperties.HATCH;
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 2.0D, 15.0D, 16.0D, 14.0D);
    private static final int REGULAR_HATCH_TIME_TICKS = 24000;
    private static final int BOOSTED_HATCH_TIME_TICKS = 12000;

    public SnifferEggBlock(AbstractBlock.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HATCH, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(HATCH);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    private static final net.minecraft.util.ResourceLocation CAC_MOSS = new net.minecraft.util.ResourceLocation("cavesandcliffs", "moss_block");

    /**
     * Vanilla: an egg on a Moss Block hatches twice as fast. 1.16.5 has no Moss Block, so this uses
     * the one from Caves &amp; Cliffs Backport when it is installed.
     */
    public static boolean hatchBoost(IBlockReader level, BlockPos pos) {
        net.minecraft.block.Block below = level.getBlockState(pos.below()).getBlock();
        return CAC_MOSS.equals(below.getRegistryName());
    }

    @Override
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean isMoving) {
        boolean boosted = hatchBoost(level, pos);
        int hatchTime = boosted ? BOOSTED_HATCH_TIME_TICKS : REGULAR_HATCH_TIME_TICKS;
        int stageTicks = hatchTime / 3;
        level.getBlockTicks().scheduleTick(pos, this, stageTicks + level.random.nextInt(300));
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        int hatch = state.getValue(HATCH);
        if (hatch < 2) {
            level.playSound(null, pos, fr.frostbreker.onetwenty.init.ModSounds.SNIFFER_EGG_CRACK.get(), SoundCategory.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
            level.setBlock(pos, state.setValue(HATCH, hatch + 1), 2);
            int hatchTime = hatchBoost(level, pos) ? BOOSTED_HATCH_TIME_TICKS : REGULAR_HATCH_TIME_TICKS;
            level.getBlockTicks().scheduleTick(pos, this, hatchTime / 3 + random.nextInt(300));
        } else {
            level.playSound(null, pos, fr.frostbreker.onetwenty.init.ModSounds.SNIFFER_EGG_HATCH.get(), SoundCategory.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
            level.destroyBlock(pos, false);
            SnifferEntity sniffer = ModEntityTypes.SNIFFER.get().create(level);
            if (sniffer != null) {
                Vector3d center = Vector3d.atBottomCenterOf(pos);
                sniffer.setBaby(true);
                sniffer.moveTo(center.x(), center.y(), center.z(), MathHelper.wrapDegrees(level.random.nextFloat() * 360.0F), 0.0F);
                level.addFreshEntity(sniffer);
            }
        }
    }

    @Override
    public boolean isPathfindable(BlockState state, IBlockReader level, BlockPos pos, PathType type) {
        return false;
    }
}
