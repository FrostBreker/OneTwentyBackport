package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.jukebox.JukeboxPlaying;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A jukebox tells its neighbors when it starts and stops, and shows notes while it plays. */
@Mixin(JukeboxBlockEntity.class)
public abstract class JukeboxBlockEntityMixin extends BlockEntity implements JukeboxPlaying {
    @Shadow
    private boolean isPlaying;
    @Shadow
    private long tickCount;
    @Shadow
    private long recordStartedTick;

    private JukeboxBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public boolean onetwenty$isPlaying() {
        return this.isPlaying;
    }

    @Override
    public void onetwenty$tellNeighbors() {
        if (this.level != null && !this.level.isClientSide) {
            this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
        }
    }

    @Inject(method = {"playRecord", "clearContent"}, at = @At("TAIL"))
    private void onetwenty$changed(CallbackInfo callback) {
        this.onetwenty$tellNeighbors();
    }

    /** One second of silence follows the last note. */
    @Inject(method = "recordShouldStopPlaying", at = @At("HEAD"), cancellable = true)
    private static void onetwenty$waitASecond(JukeboxBlockEntity jukebox, RecordItem disc, CallbackInfoReturnable<Boolean> callback) {
        JukeboxBlockEntityMixin self = (JukeboxBlockEntityMixin) (Object) jukebox;
        callback.setReturnValue(self.tickCount >= self.recordStartedTick + disc.getLengthInTicks() + 20L);
    }

    @Inject(method = "playRecordTick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/entity/JukeboxBlockEntity;isPlaying:Z", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
    private static void onetwenty$stopped(Level level, BlockPos pos, BlockState state, JukeboxBlockEntity jukebox, CallbackInfo callback) {
        level.levelEvent(1010, pos, 0);
        ((JukeboxPlaying) jukebox).onetwenty$tellNeighbors();
        jukebox.setChanged();
    }

    @Inject(method = "playRecordTick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/entity/JukeboxBlockEntity;ticksSinceLastEvent:I", opcode = Opcodes.PUTFIELD, ordinal = 1))
    private static void onetwenty$note(Level level, BlockPos pos, BlockState state, JukeboxBlockEntity jukebox, CallbackInfo callback) {
        if (level instanceof ServerLevel) {
            ((ServerLevel) level).sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 0, level.random.nextInt(4) / 24.0D, 0.0D, 0.0D, 1.0D);
        }
    }
}
