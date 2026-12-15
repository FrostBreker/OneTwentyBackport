package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.world.archaeology.Archaeology;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.20 archaeology: suspicious blocks in desert pyramids and ocean ruins, added once a structure is placed in a chunk. */
@Mixin(StructureStart.class)
public class StructureStartMixin {
    @Inject(method = "placeInChunk", at = @At("TAIL"))
    private void onetwenty$archaeology(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                       RandomSource random, BoundingBox box, ChunkPos chunkPos, CallbackInfo ci) {
        Archaeology.afterStructurePlaced((StructureStart) (Object) this, level, box);
    }
}
