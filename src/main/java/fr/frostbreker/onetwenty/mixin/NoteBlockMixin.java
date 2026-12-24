package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.events.ModNoteBlockEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A note block only plays with air above it: since 1.20 it also plays under the head of a mob. */
@Mixin(NoteBlock.class)
public abstract class NoteBlockMixin {
    @Inject(method = "playNote", at = @At("HEAD"), cancellable = true)
    private void onetwenty$playHead(net.minecraft.world.entity.Entity entity, Level level, BlockPos pos, CallbackInfo callback) {
        if (ModNoteBlockEvents.getMobHeadSound(level.getBlockState(pos.above()).getBlock()) != null) {
            level.blockEvent(pos, (NoteBlock) (Object) this, 0, 0);
            level.gameEvent(entity, net.minecraft.world.level.gameevent.GameEvent.NOTE_BLOCK_PLAY, pos);
            callback.cancel();
        }
    }
}
