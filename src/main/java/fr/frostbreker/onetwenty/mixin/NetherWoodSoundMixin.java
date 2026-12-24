package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.init.ModSoundTypes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Crimson and warped planks, and all that is made of them, have their own sound since 1.20. */
@Mixin(Block.class)
public abstract class NetherWoodSoundMixin {
    @Unique
    private Boolean onetwenty$netherWood;

    @Inject(method = "getSoundType(Lnet/minecraft/block/BlockState;)Lnet/minecraft/block/SoundType;", at = @At("RETURN"), cancellable = true)
    private void onetwenty$netherWoodSound(BlockState state, CallbackInfoReturnable<SoundType> callback) {
        if (callback.getReturnValue() != SoundType.WOOD) {
            return;
        }
        if (this.onetwenty$netherWood == null) {
            String path = String.valueOf(ForgeRegistries.BLOCKS.getKey((Block) (Object) this));
            this.onetwenty$netherWood = path.startsWith("minecraft:crimson_") || path.startsWith("minecraft:warped_");
        }
        if (this.onetwenty$netherWood) {
            callback.setReturnValue(ModSoundTypes.NETHER_WOOD);
        }
    }
}
