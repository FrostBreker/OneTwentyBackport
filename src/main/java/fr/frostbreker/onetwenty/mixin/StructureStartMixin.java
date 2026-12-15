package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.world.archaeology.Archaeology;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.structure.StructureManager;
import net.minecraft.world.gen.feature.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/** 1.20 archaeology: suspicious blocks in desert pyramids and ocean ruins, added once a structure is placed in a chunk. */
@Mixin(StructureStart.class)
public class StructureStartMixin {
    @Inject(method = "placeInChunk", at = @At("TAIL"))
    private void onetwenty$archaeology(ISeedReader level, StructureManager structureManager, ChunkGenerator generator,
                                       Random random, MutableBoundingBox box, ChunkPos chunkPos, CallbackInfo ci) {
        Archaeology.afterStructurePlaced((StructureStart<?>) (Object) this, level, box);
    }
}
