package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.jukebox.JukeboxPlaying;
import fr.frostbreker.onetwenty.jukebox.SongLengths;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.JukeboxTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.world.server.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A jukebox knows when its song ends, tells its neighbors when it starts and stops, and shows notes while it plays. */
@Mixin(JukeboxTileEntity.class)
public abstract class JukeboxBlockEntityMixin extends TileEntity implements JukeboxPlaying {
    /** The game time of the end of the song, 0 when nothing plays. */
    @Unique
    private long onetwenty$end;

    private JukeboxBlockEntityMixin(TileEntityType<?> type) {
        super(type);
    }

    @Shadow
    public abstract ItemStack getRecord();

    @Override
    public boolean onetwenty$isPlaying() {
        return this.onetwenty$end > 0L && !this.getRecord().isEmpty();
    }

    @Override
    public int onetwenty$playOn() {
        if (!this.onetwenty$isPlaying()) {
            return 0;
        }
        long left = this.onetwenty$end - this.level.getGameTime();
        if (left <= 0L) {
            this.onetwenty$end = 0L;
            this.level.levelEvent(1010, this.worldPosition, 0);
            this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
            this.setChanged();
            return 0;
        }
        ((ServerWorld) this.level).sendParticles(ParticleTypes.NOTE, this.worldPosition.getX() + 0.5D, this.worldPosition.getY() + 1.2D, this.worldPosition.getZ() + 0.5D,
                0, this.level.random.nextInt(4) / 24.0D, 0.0D, 0.0D, 1.0D);
        return (int) Math.min(20L, left);
    }

    /** One second of silence follows the last note. */
    @Inject(method = "setRecord", at = @At("TAIL"))
    private void onetwenty$start(ItemStack disc, CallbackInfo callback) {
        if (this.level instanceof ServerWorld) {
            this.onetwenty$end = disc.isEmpty() ? 0L : this.level.getGameTime() + SongLengths.ticks(disc) + 20L;
            this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
            if (!disc.isEmpty()) {
                this.level.getBlockTicks().scheduleTick(this.worldPosition, this.getBlockState().getBlock(), 20);
            }
        }
    }

    @Inject(method = "load", at = @At("TAIL"))
    private void onetwenty$load(BlockState state, CompoundNBT tag, CallbackInfo callback) {
        this.onetwenty$end = tag.getLong("onetwenty:song_end");
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void onetwenty$save(CompoundNBT tag, CallbackInfoReturnable<CompoundNBT> callback) {
        tag.putLong("onetwenty:song_end", this.onetwenty$end);
    }
}
