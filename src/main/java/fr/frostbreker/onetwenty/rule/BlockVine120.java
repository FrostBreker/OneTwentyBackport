package fr.frostbreker.onetwenty.rule;

import net.minecraft.block.BlockVine;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** The vines of the game, which stand still when the game rule says so. They take the place of the usual ones. */
public class BlockVine120 extends BlockVine {
    public BlockVine120() {
        this.setHardness(0.2F);
        this.setSoundType(SoundType.PLANT);
        this.setTranslationKey("vine");
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (WorldRules.allows(world, WorldRules.VINES_SPREAD)) {
            super.updateTick(world, pos, state, random);
        }
    }
}
