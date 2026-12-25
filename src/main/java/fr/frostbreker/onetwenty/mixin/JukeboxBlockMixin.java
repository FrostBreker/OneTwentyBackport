package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.jukebox.JukeboxPlaying;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.JukeboxBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Random;

/** A jukebox gives a full redstone signal while it plays. */
@Mixin(JukeboxBlock.class)
public abstract class JukeboxBlockMixin extends BaseEntityBlock {
    private JukeboxBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        BlockEntity entity = level.getBlockEntity(pos);
        return entity instanceof JukeboxPlaying && ((JukeboxPlaying) entity).onetwenty$isPlaying() ? 15 : 0;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, Random random) {
        BlockEntity entity = level.getBlockEntity(pos);
        int next = entity instanceof JukeboxPlaying ? ((JukeboxPlaying) entity).onetwenty$playOn() : 0;
        if (next > 0) {
            level.scheduleTick(pos, this, next);
        }
    }
}
