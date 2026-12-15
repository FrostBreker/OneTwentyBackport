package fr.frostbreker.onetwenty.world.archaeology;

import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.JigsawFeature;
import net.minecraft.world.level.levelgen.feature.configurations.JigsawConfiguration;

/**
 * 1.20 trail ruins as a 1.18.2 jigsaw structure: start 15 blocks under the surface (start_height -15 projected to
 * WORLD_SURFACE_WG), no expansion hack, underground structures step. 1.18 has no "bury" terrain adaptation.
 */
public class TrailRuinsFeature extends JigsawFeature {
    public TrailRuinsFeature() {
        super(JigsawConfiguration.CODEC, -15, false, true, context -> true);
    }

    @Override
    public GenerationStep.Decoration step() {
        return GenerationStep.Decoration.UNDERGROUND_STRUCTURES;
    }
}
