package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.init.ModParticles;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Direction;
import java.util.Random;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;

public class CherryLeavesBlock extends LeavesBlock {
    public CherryLeavesBlock(AbstractBlock.Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        super.animateTick(state, level, pos, random);
        if (random.nextInt(10) == 0) {
            BlockPos belowPos = pos.below();
            BlockState belowState = level.getBlockState(belowPos);
            if (!isFaceFull(belowState.getCollisionShape(level, belowPos), Direction.UP)) {
                double x = (double) pos.getX() + random.nextDouble();
                double y = (double) pos.getY() - 0.05D;
                double z = (double) pos.getZ() + random.nextDouble();
                level.addParticle(ModParticles.CHERRY_LEAVES.get(), x, y, z, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    @Override
    public boolean isFlammable(BlockState state, IBlockReader world, BlockPos pos, Direction face) {
        return true;
    }

    @Override
    public int getFlammability(BlockState state, IBlockReader world, BlockPos pos, Direction face) {
        return 30;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, IBlockReader world, BlockPos pos, Direction face) {
        return 60;
    }
}
