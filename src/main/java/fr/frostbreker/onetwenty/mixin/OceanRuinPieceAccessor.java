package fr.frostbreker.onetwenty.mixin;

import net.minecraft.world.gen.feature.structure.OceanRuinPieces;
import net.minecraft.world.gen.feature.structure.OceanRuinStructure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads whether an ocean ruin piece is the cold (gravel) or warm (sand) variant. */
@Mixin(OceanRuinPieces.Piece.class)
public interface OceanRuinPieceAccessor {
    @Accessor("biomeType")
    OceanRuinStructure.Type onetwenty$getBiomeType();
}
