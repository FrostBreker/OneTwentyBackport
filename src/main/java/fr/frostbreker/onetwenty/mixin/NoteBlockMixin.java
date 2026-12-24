package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.events.ModNoteBlockEvents;
import net.minecraft.block.NoteBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A note block only plays with air above it: since 1.20 it also plays under the head of a mob. */
@Mixin(NoteBlock.class)
public abstract class NoteBlockMixin {
    @Inject(method = "playNote", at = @At("HEAD"), cancellable = true)
    private void onetwenty$playHead(World level, BlockPos pos, CallbackInfo callback) {
        if (ModNoteBlockEvents.getMobHeadSound(level.getBlockState(pos.above()).getBlock()) != null) {
            level.blockEvent(pos, (NoteBlock) (Object) this, 0, 0);
            callback.cancel();
        }
    }
}
