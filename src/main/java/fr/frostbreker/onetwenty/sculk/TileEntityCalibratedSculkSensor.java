package fr.frostbreker.onetwenty.sculk;

import fr.frostbreker.frostbackport.gameevent.GameEventDispatcher;
import fr.frostbreker.frostbackport.gameevent.GameEventListener;
import fr.frostbreker.frostbackport.gameevent.WildGameEvent;
import fr.frostbreker.frostbackport.gameevent.WildGameEvents;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import javax.annotation.Nullable;

/** Hears the vibrations within 16 blocks. */
public class TileEntityCalibratedSculkSensor extends TileEntity implements GameEventListener, ITickable {
    private static final int RANGE = 16;
    private int power;
    private int lastFrequency;
    /** The vibration on its way: it covers one block per tick. */
    private int travelTicks;
    private int travellingFrequency;
    private int travellingPower;
    @Nullable
    private Entity cause;

    int getPower() {
        return this.power;
    }

    int getLastFrequency() {
        return this.lastFrequency;
    }

    @Override
    public void onLoad() {
        if (this.world instanceof WorldServer) {
            GameEventDispatcher.register((WorldServer) this.world, this);
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        this.stopListening();
    }

    @Override
    public void onChunkUnload() {
        super.onChunkUnload();
        this.stopListening();
    }

    private void stopListening() {
        if (this.world instanceof WorldServer) {
            GameEventDispatcher.unregister((WorldServer) this.world, this);
        }
    }

    /** Keep the listener when only the phase changes. */
    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public BlockPos getListenerPos() {
        return this.pos;
    }

    @Override
    public int getListenerRadius() {
        return RANGE;
    }

    private boolean lets(int frequency, IBlockState state) {
        int filter = BlockCalibratedSculkSensor.getBackSignal(this.world, this.pos, state);
        return filter == 0 || filter == frequency;
    }

    @Override
    public boolean handleGameEvent(WorldServer world, WildGameEvent event, BlockPos source, @Nullable Entity cause, @Nullable IBlockState affected) {
        IBlockState state = world.getBlockState(this.pos);
        int frequency = event.getVibrationFrequency();
        if (this.isInvalid() || this.travellingFrequency > 0 || frequency <= 0 || !BlockCalibratedSculkSensor.canActivate(state) || !this.lets(frequency, state)
                || source.equals(this.pos) && (event == WildGameEvents.BLOCK_PLACE || event == WildGameEvents.BLOCK_DESTROY)) {
            return false;
        }
        Vec3d from = new Vec3d(source).add(0.5D, 0.5D, 0.5D);
        Vec3d to = new Vec3d(this.pos).add(0.5D, 0.5D, 0.5D);
        if (this.isMuffled(world, from, to)) {
            return false;
        }
        double distance = from.distanceTo(to);
        this.cause = cause;
        this.travellingFrequency = frequency;
        this.travellingPower = Math.max(1, 15 - MathHelper.floor(distance / RANGE * 15.0D));
        this.travelTicks = MathHelper.floor(distance);
        this.markDirty();
        return true;
    }

    /** Wool between the source and the sensor stops the vibration. */
    private boolean isMuffled(World world, Vec3d from, Vec3d to) {
        int steps = MathHelper.ceil(from.distanceTo(to) * 2.0D);
        for (int i = 1; i < steps; i++) {
            BlockPos pos = new BlockPos(from.add(to.subtract(from).scale((double) i / steps)));
            if (!pos.equals(this.pos) && world.getBlockState(pos).getBlock() == Blocks.WOOL) {
                return true;
            }
        }
        return false;
    }

    /** Steps on the sensor itself, at full strength. */
    void onStep(WorldServer world, Entity entity) {
        int frequency = WildGameEvents.STEP.getVibrationFrequency();
        if (this.lets(frequency, world.getBlockState(this.pos))) {
            this.activate(world, frequency, 15, entity);
        }
    }

    private void activate(WorldServer world, int frequency, int strength, @Nullable Entity cause) {
        IBlockState state = world.getBlockState(this.pos);
        if (BlockCalibratedSculkSensor.canActivate(state)) {
            this.lastFrequency = frequency;
            this.power = strength;
            this.markDirty();
            ((BlockCalibratedSculkSensor) state.getBlock()).activate(world, this.pos, state, frequency, cause);
        }
    }

    @Override
    public void update() {
        if (this.world.isRemote || this.travellingFrequency <= 0 || this.travelTicks-- > 0) {
            return;
        }
        int frequency = this.travellingFrequency;
        Entity source = this.cause;
        this.travellingFrequency = 0;
        this.cause = null;
        this.activate((WorldServer) this.world, frequency, this.travellingPower, source);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        this.power = tag.getInteger("power");
        this.lastFrequency = tag.getInteger("last_vibration_frequency");
        this.travelTicks = tag.getInteger("travel_ticks");
        this.travellingFrequency = tag.getInteger("travelling_frequency");
        this.travellingPower = tag.getInteger("travelling_power");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        tag.setInteger("power", this.power);
        tag.setInteger("last_vibration_frequency", this.lastFrequency);
        tag.setInteger("travel_ticks", this.travelTicks);
        tag.setInteger("travelling_frequency", this.travellingFrequency);
        tag.setInteger("travelling_power", this.travellingPower);
        return super.writeToNBT(tag);
    }
}
