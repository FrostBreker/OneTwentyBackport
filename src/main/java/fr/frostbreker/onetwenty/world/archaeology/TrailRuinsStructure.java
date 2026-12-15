package fr.frostbreker.onetwenty.world.archaeology;

import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.util.registry.DynamicRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.GenerationStage;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.gen.feature.jigsaw.JigsawManager;
import net.minecraft.world.gen.feature.jigsaw.JigsawPattern;
import net.minecraft.world.gen.feature.structure.AbstractVillagePiece;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.structure.StructureStart;
import net.minecraft.world.gen.feature.structure.VillageConfig;
import net.minecraft.world.gen.feature.template.TemplateManager;

/**
 * 1.20 trail ruins as a 1.16.5 jigsaw structure: start pool onetwenty:trail_ruins/tower, size 7, start 15 blocks under
 * the surface (WORLD_SURFACE_WG), no expansion hack, underground structures step. 1.16 has no "bury" adaptation.
 */
public class TrailRuinsStructure extends Structure<NoFeatureConfig> {
    private static final ResourceLocation START_POOL = new ResourceLocation(Reference.MODID, "trail_ruins/tower");

    public TrailRuinsStructure() {
        super(NoFeatureConfig.CODEC);
    }

    @Override
    public GenerationStage.Decoration step() {
        return GenerationStage.Decoration.UNDERGROUND_STRUCTURES;
    }

    @Override
    public IStartFactory<NoFeatureConfig> getStartFactory() {
        return Start::new;
    }

    public static class Start extends StructureStart<NoFeatureConfig> {
        public Start(Structure<NoFeatureConfig> structure, int chunkX, int chunkZ, MutableBoundingBox box, int references, long seed) {
            super(structure, chunkX, chunkZ, box, references, seed);
        }

        @Override
        public void generatePieces(DynamicRegistries registries, ChunkGenerator generator, TemplateManager templates,
                                   int chunkX, int chunkZ, Biome biome, NoFeatureConfig config) {
            JigsawPattern pool = registries.registryOrThrow(Registry.TEMPLATE_POOL_REGISTRY).get(START_POOL);
            if (pool == null) return;
            BlockPos start = new BlockPos(chunkX * 16, -15, chunkZ * 16);
            JigsawManager.addPieces(registries, new VillageConfig(() -> pool, 7), AbstractVillagePiece::new, generator, templates,
                    start, this.pieces, this.random, false, true);
            this.calculateBoundingBox();
        }
    }
}
