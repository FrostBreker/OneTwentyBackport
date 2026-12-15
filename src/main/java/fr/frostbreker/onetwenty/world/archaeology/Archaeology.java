package fr.frostbreker.onetwenty.world.archaeology;

import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.objects.blocks.SuspiciousBlockEntity;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.OceanRuinConfiguration;
import net.minecraft.world.level.levelgen.structure.OceanRuinFeature;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.Random;

/**
 * Places suspicious sand and gravel inside structures, with the vanilla 1.20 archaeology loot tables.
 * Positions are derived from the world seed and the structure, so every chunk of a structure agrees on them.
 */
public final class Archaeology {
    public static final ResourceLocation DESERT_PYRAMID = table("desert_pyramid");
    public static final ResourceLocation DESERT_WELL = table("desert_well");
    public static final ResourceLocation OCEAN_RUIN_COLD = table("ocean_ruin_cold");
    public static final ResourceLocation OCEAN_RUIN_WARM = table("ocean_ruin_warm");
    public static final ResourceLocation TRAIL_RUINS_COMMON = table("trail_ruins_common");
    public static final ResourceLocation TRAIL_RUINS_RARE = table("trail_ruins_rare");

    private Archaeology() {}

    private static ResourceLocation table(String name) {
        return new ResourceLocation(Reference.MODID, "archaeology/" + name);
    }

    /** Puts a suspicious block at {@code pos} and gives it a loot table (vanilla seeds it with the position). */
    public static void place(WorldGenLevel level, BlockPos pos, Block suspicious, ResourceLocation lootTable) {
        level.setBlock(pos, suspicious.defaultBlockState(), 2);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof SuspiciousBlockEntity suspiciousBe) {
            suspiciousBe.setLootTable(lootTable, pos.asLong());
        }
    }

    /** Called after a structure start has placed its pieces in one chunk. */
    public static void afterStructurePlaced(StructureStart start, WorldGenLevel level, BoundingBox chunkBox) {
        if (start.getPieces().isEmpty()) return;
        var configured = start.getFeature();
        if (configured.feature == StructureFeature.DESERT_PYRAMID) {
            desertPyramid(start, level, chunkBox);
        } else if (configured.feature == StructureFeature.OCEAN_RUIN && configured.config instanceof OceanRuinConfiguration ruin) {
            oceanRuin(start, level, chunkBox, ruin.biomeTemp == OceanRuinFeature.Type.COLD);
        }
    }

    /**
     * Vanilla 1.20 DesertPyramidStructure#afterPlace: 5-7 of the cellar sand positions become suspicious sand, the
     * others plain sand, plus one suspicious sand in the collapsed cellar roof.
     */
    static void desertPyramid(StructureStart start, WorldGenLevel level, BoundingBox chunkBox) {
        java.util.Set<BlockPos> positions = new java.util.TreeSet<>();
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof ArchaeologyPyramid pyramid) {
                positions.addAll(pyramid.onetwenty$getSandPositions());
                placeIfInside(level, chunkBox, pyramid.onetwenty$getRoofPos(), DESERT_PYRAMID);
            }
        }
        if (positions.isEmpty()) return;
        java.util.List<BlockPos> list = new java.util.ArrayList<>(positions);
        BoundingBox whole = start.getBoundingBox();
        Random random = new Random(level.getSeed() ^ whole.getCenter().asLong());
        java.util.Collections.shuffle(list, random);
        int count = Math.min(list.size(), 5 + random.nextInt(3));
        for (BlockPos pos : list) {
            if (count > 0) {
                count--;
                placeIfInside(level, chunkBox, pos, DESERT_PYRAMID);
            } else if (chunkBox.isInside(pos)) {
                level.setBlock(pos, Blocks.SAND.defaultBlockState(), 2);
            }
        }
    }

    private static void placeIfInside(WorldGenLevel level, BoundingBox chunkBox, BlockPos pos, ResourceLocation loot) {
        if (chunkBox.isInside(pos) && !BlockPos.ZERO.equals(pos)) {
            place(level, pos, ModBlocks.SUSPICIOUS_SAND.get(), loot);
        }
    }

    /** Vanilla caps the archaeology processor of each ruin piece at 5 blocks: gravel (cold) or sand (warm). */
    static void oceanRuin(StructureStart start, WorldGenLevel level, BoundingBox chunkBox, boolean cold) {
        Block match = cold ? Blocks.GRAVEL : Blocks.SAND;
        Block suspicious = cold ? ModBlocks.SUSPICIOUS_GRAVEL.get() : ModBlocks.SUSPICIOUS_SAND.get();
        ResourceLocation loot = cold ? OCEAN_RUIN_COLD : OCEAN_RUIN_WARM;
        for (StructurePiece piece : start.getPieces()) {
            BoundingBox box = piece.getBoundingBox();
            Random random = new Random(level.getSeed() ^ BlockPos.asLong(box.minX(), box.minY(), box.minZ()) * 31L);
            for (int i = 0; i < 5; i++) {
                int x = box.minX() + random.nextInt(box.getXSpan());
                int z = box.minZ() + random.nextInt(box.getZSpan());
                if (x < chunkBox.minX() || x > chunkBox.maxX() || z < chunkBox.minZ() || z > chunkBox.maxZ()) continue;
                for (int y = box.maxY(); y >= box.minY() - 3; y--) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (level.getBlockState(pos).is(match)) {
                        place(level, pos, suspicious, loot);
                        break;
                    }
                }
            }
        }
    }

    /** Vanilla 1.20 desert well: one suspicious sand 1 block and one 2 blocks under the water (centre or a side). */
    public static void desertWell(WorldGenLevel level, BlockPos origin, Random random) {
        BlockPos center = origin.above();
        while (level.isEmptyBlock(center) && center.getY() > level.getMinBuildHeight() + 2) center = center.below();
        if (!level.getBlockState(center).is(Blocks.WATER)) return;
        BlockPos[] spots = {center, center.east(), center.south(), center.west(), center.north()};
        place(level, spots[random.nextInt(spots.length)].below(1), ModBlocks.SUSPICIOUS_SAND.get(), DESERT_WELL);
        place(level, spots[random.nextInt(spots.length)].below(2), ModBlocks.SUSPICIOUS_SAND.get(), DESERT_WELL);
    }
}
