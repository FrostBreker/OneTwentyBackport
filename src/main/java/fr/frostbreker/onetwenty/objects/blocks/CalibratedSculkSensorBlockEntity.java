package fr.frostbreker.onetwenty.objects.blocks;

import fr.frostbreker.frostbackport.gameevent.GameEventDispatcher;
import fr.frostbreker.frostbackport.gameevent.GameEventListener;
import fr.frostbreker.frostbackport.gameevent.WildGameEvent;
import fr.frostbreker.frostbackport.gameevent.WildGameEvents;
import fr.frostbreker.onetwenty.objects.blocks.custom.CalibratedSculkSensorBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tags.BlockTags;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;

/** Hears the vibrations within 16 blocks, or only those of one frequency when a redstone signal enters by the back. */
public class CalibratedSculkSensorBlockEntity extends TileEntity implements GameEventListener, ITickableTileEntity {
    private static final int RANGE = 16;
    private int lastVibrationFrequency;
    /** The vibration on its way: it covers one block per tick. */
    private int travelTicks;
    private int travellingFrequency;
    private int travellingPower;
    @Nullable
    private Entity cause;

    public CalibratedSculkSensorBlockEntity() {
        super(ModBlockEntities.CALIBRATED_SCULK_SENSOR.get());
    }

    public int getLastVibrationFrequency() {
        return this.lastVibrationFrequency;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerWorld) {
            GameEventDispatcher.register((ServerWorld) this.level, this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.stopListening();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        this.stopListening();
    }

    private void stopListening() {
        if (this.level instanceof ServerWorld) {
            GameEventDispatcher.unregister((ServerWorld) this.level, this);
        }
    }

    @Override
    public BlockPos getListenerPos() {
        return this.worldPosition;
    }

    @Override
    public int getListenerRadius() {
        return RANGE;
    }

    @Override
    public boolean handleGameEvent(ServerWorld level, WildGameEvent event, BlockPos pos, @Nullable Entity source, @Nullable BlockState affectedState) {
        BlockState state = this.getBlockState();
        int frequency = event.getVibrationFrequency();
        if (this.travellingFrequency > 0 || frequency <= 0 || !(state.getBlock() instanceof CalibratedSculkSensorBlock)
                || state.getValue(CalibratedSculkSensorBlock.PHASE) != CalibratedSculkSensorBlock.Phase.INACTIVE) {
            return false;
        }
        int filter = CalibratedSculkSensorBlock.getBackSignal(level, this.worldPosition, state);
        if (filter != 0 && filter != frequency) {
            return false;
        }
        if (pos.equals(this.worldPosition) && (event == WildGameEvents.BLOCK_PLACE || event == WildGameEvents.BLOCK_DESTROY)) {
            return false;
        }
        if (source != null && (source.isSpectator() || source.isSteppingCarefully() && WildGameEvents.IGNORE_VIBRATIONS_SNEAKING.contains(event))) {
            return false;
        }
        if (affectedState != null && (affectedState.is(BlockTags.WOOL) || affectedState.is(BlockTags.CARPETS))) {
            return false;
        }
        Vector3d from = Vector3d.atCenterOf(pos);
        Vector3d to = Vector3d.atCenterOf(this.worldPosition);
        if (this.isMuffled(level, from, to)) {
            return false;
        }
        this.cause = source;
        this.travellingFrequency = frequency;
        this.travellingPower = Math.max(1, 15 - MathHelper.floor(from.distanceTo(to) / RANGE * 15.0D));
        this.travelTicks = MathHelper.floor(from.distanceTo(to));
        this.setChanged();
        return true;
    }

    @Override
    public void tick() {
        if (this.level == null || this.level.isClientSide || this.travellingFrequency <= 0 || this.travelTicks-- > 0) {
            return;
        }
        this.lastVibrationFrequency = this.travellingFrequency;
        this.travellingFrequency = 0;
        this.setChanged();
        BlockState state = this.getBlockState();
        if (state.getBlock() instanceof CalibratedSculkSensorBlock
                && state.getValue(CalibratedSculkSensorBlock.PHASE) == CalibratedSculkSensorBlock.Phase.INACTIVE) {
            ((CalibratedSculkSensorBlock) state.getBlock()).activate(this.level, this.worldPosition, state, this.travellingPower, this.lastVibrationFrequency, this.cause);
            this.cause = null;
        }
    }

    /** Wool between the source and the sensor stops the vibration. */
    private boolean isMuffled(ServerWorld level, Vector3d from, Vector3d to) {
        int steps = MathHelper.ceil(from.distanceTo(to) * 2.0D);
        for (int i = 1; i < steps; i++) {
            BlockPos pos = new BlockPos(from.add(to.subtract(from).scale((double) i / steps)));
            if (!pos.equals(this.worldPosition) && level.getBlockState(pos).is(BlockTags.WOOL)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.lastVibrationFrequency = tag.getInt("last_vibration_frequency");
        this.travelTicks = tag.getInt("travel_ticks");
        this.travellingFrequency = tag.getInt("travelling_frequency");
        this.travellingPower = tag.getInt("travelling_power");
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        tag.putInt("last_vibration_frequency", this.lastVibrationFrequency);
        tag.putInt("travel_ticks", this.travelTicks);
        tag.putInt("travelling_frequency", this.travellingFrequency);
        tag.putInt("travelling_power", this.travellingPower);
        return super.save(tag);
    }
}
