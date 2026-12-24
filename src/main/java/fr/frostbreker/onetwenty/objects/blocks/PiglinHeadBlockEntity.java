package fr.frostbreker.onetwenty.objects.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Moves the ears while the head has a redstone signal. */
public class PiglinHeadBlockEntity extends SkullBlockEntity {
    private int ticks;
    private boolean moving;

    public PiglinHeadBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.PIGLIN_HEAD.get();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, PiglinHeadBlockEntity head) {
        head.moving = level.hasNeighborSignal(pos);
        if (head.moving) {
            head.ticks++;
        }
    }

    @Override
    public float getMouthAnimation(float partialTick) {
        return this.moving ? this.ticks + partialTick : this.ticks;
    }
}
