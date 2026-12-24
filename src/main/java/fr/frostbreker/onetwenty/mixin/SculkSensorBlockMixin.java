package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.sculk.Frequencies;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Amethyst repeats what the sensor hears. The sensor stays active for 30 ticks and rests for 10 since 1.20. */
@Mixin(SculkSensorBlock.class)
public abstract class SculkSensorBlockMixin {
    @Inject(method = "activate", at = @At("TAIL"))
    private static void onetwenty$resonate(Entity cause, Level level, BlockPos pos, BlockState state, int power, CallbackInfo info) {
        if (level.getBlockEntity(pos) instanceof SculkSensorBlockEntity sensor) {
            Frequencies.resonate(cause, level, pos, sensor.getLastVibrationFrequency());
        }
    }

    @ModifyConstant(method = "activate", constant = @Constant(intValue = 40))
    private static int onetwenty$activeTicks(int ticks) {
        return 30;
    }

    @ModifyConstant(method = "deactivate", constant = @Constant(intValue = 1))
    private static int onetwenty$cooldownTicks(int ticks) {
        return 10;
    }
}
