package fr.frostbreker.onetwenty.mixin;

import com.mojang.serialization.Codec;
import net.minecraft.world.gen.trunkplacer.AbstractTrunkPlacer;
import net.minecraft.world.gen.trunkplacer.TrunkPlacerType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(TrunkPlacerType.class)
public interface TrunkPlacerTypeInvoker {
    @Invoker("<init>")
    static <P extends AbstractTrunkPlacer> TrunkPlacerType<P> onetwenty$create(Codec<P> codec) {
        throw new AssertionError();
    }
}
