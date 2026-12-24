package fr.frostbreker.onetwenty.mixin;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SculkSensorBlock.class)
public interface SculkSensorBlockAccessor {
    @Mutable
    @Accessor("VIBRATION_FREQUENCY_FOR_EVENT")
    static void onetwenty$setFrequencies(Object2IntMap<GameEvent> frequencies) {
        throw new AssertionError();
    }
}
