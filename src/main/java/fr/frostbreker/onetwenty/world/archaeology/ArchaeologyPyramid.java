package fr.frostbreker.onetwenty.world.archaeology;

import net.minecraft.util.math.BlockPos;

import java.util.List;

/** Added to the desert pyramid piece: where its 1.20 cellar may hold suspicious sand. */
public interface ArchaeologyPyramid {
    List<BlockPos> onetwenty$getSandPositions();

    BlockPos onetwenty$getRoofPos();
}
