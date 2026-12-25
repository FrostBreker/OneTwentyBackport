package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.jukebox.JukeboxPlaying;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Random;

/** A jukebox gives a full redstone signal while it plays. */
@Mixin(JukeboxBlock.class)
public abstract class JukeboxBlockMixin extends ContainerBlock {
    private JukeboxBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, IBlockReader level, BlockPos pos, Direction side) {
        TileEntity entity = level.getBlockEntity(pos);
        return entity instanceof JukeboxPlaying && ((JukeboxPlaying) entity).onetwenty$isPlaying() ? 15 : 0;
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        TileEntity entity = level.getBlockEntity(pos);
        int next = entity instanceof JukeboxPlaying ? ((JukeboxPlaying) entity).onetwenty$playOn() : 0;
        if (next > 0) {
            level.getBlockTicks().scheduleTick(pos, this, next);
        }
    }
}
