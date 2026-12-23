package fr.frostbreker.onetwenty.objects.blocks;

import fr.frostbreker.onetwenty.objects.blocks.custom.CalibratedSculkSensorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;

import javax.annotation.Nullable;

/** Sculk sensor that hears one frequency only: the strength of the redstone signal at its back. */
public class CalibratedSculkSensorBlockEntity extends SculkSensorBlockEntity {
    public CalibratedSculkSensorBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    /** The vanilla constructor sets the vanilla type, which refuses the calibrated block. */
    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.CALIBRATED_SCULK_SENSOR.get();
    }

    /** True when the back receives no signal, or a signal of exactly the frequency of the event. */
    public boolean accepts(Level level, GameEvent event) {
        int filter = CalibratedSculkSensorBlock.getBackSignal(level, this.worldPosition, this.getBlockState());
        return filter == 0 || filter == SculkSensorBlock.VIBRATION_STRENGTH_FOR_EVENT.getInt(event);
    }

    @Override
    public boolean shouldListen(Level level, GameEventListener listener, BlockPos pos, GameEvent event, @Nullable Entity entity) {
        return this.accepts(level, event) && super.shouldListen(level, listener, pos, event, entity);
    }

    @Override
    public void onSignalReceive(Level level, GameEventListener listener, GameEvent event, int distance) {
        CalibratedSculkSensorBlock.shortenActivation(level, this.worldPosition, this.getBlockState());
        super.onSignalReceive(level, listener, event, distance);
    }
}
