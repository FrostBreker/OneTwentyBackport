package fr.frostbreker.onetwenty.world.archaeology;

import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.mixin.OceanRuinPieceAccessor;
import fr.frostbreker.onetwenty.objects.blocks.SuspiciousBlockEntity;
import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.feature.structure.OceanRuinPieces;
import net.minecraft.world.gen.feature.structure.OceanRuinStructure;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraft.world.gen.feature.structure.StructurePiece;
import net.minecraft.world.gen.feature.structure.StructureStart;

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
    public static void place(ISeedReader level, BlockPos pos, Block suspicious, ResourceLocation lootTable) {
        level.setBlock(pos, suspicious.defaultBlockState(), 2);
        TileEntity be = level.getBlockEntity(pos);
        if (be instanceof SuspiciousBlockEntity) {
            ((SuspiciousBlockEntity) be).setLootTable(lootTable, pos.asLong());
        }
    }

    /** Called after a structure start has placed its pieces in one chunk. */
    public static void afterStructurePlaced(StructureStart<?> start, ISeedReader level, MutableBoundingBox chunkBox) {
        if (start.getPieces().isEmpty()) return;
        Structure<?> feature = start.getFeature();
        if (feature == Structure.DESERT_PYRAMID) {
            desertPyramid(start, level, chunkBox);
        } else if (feature == Structure.OCEAN_RUIN) {
            oceanRuin(start, level, chunkBox);
        }
    }

    /**
     * Vanilla 1.20 DesertPyramidStructure#afterPlace: 5-7 of the cellar sand positions become suspicious sand, the
     * others plain sand, plus one suspicious sand in the collapsed cellar roof.
     */
    static void desertPyramid(StructureStart<?> start, ISeedReader level, MutableBoundingBox chunkBox) {
        java.util.Set<BlockPos> positions = new java.util.TreeSet<>();
        for (StructurePiece piece : start.getPieces()) {
            if (piece instanceof ArchaeologyPyramid) {
                ArchaeologyPyramid pyramid = (ArchaeologyPyramid) piece;
                positions.addAll(pyramid.onetwenty$getSandPositions());
                placeIfInside(level, chunkBox, pyramid.onetwenty$getRoofPos(), DESERT_PYRAMID);
            }
        }
        if (positions.isEmpty()) return;
        java.util.List<BlockPos> list = new java.util.ArrayList<>(positions);
        MutableBoundingBox whole = start.getBoundingBox();
        Random random = new Random(level.getSeed() ^ new BlockPos(whole.getCenter()).asLong());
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

    private static void placeIfInside(ISeedReader level, MutableBoundingBox chunkBox, BlockPos pos, ResourceLocation loot) {
        if (chunkBox.isInside(pos) && !BlockPos.ZERO.equals(pos)) {
            place(level, pos, ModBlocks.SUSPICIOUS_SAND.get(), loot);
        }
    }

    /** Vanilla caps the archaeology processor of each ruin piece at 5 blocks: gravel (cold) or sand (warm). */
    static void oceanRuin(StructureStart<?> start, ISeedReader level, MutableBoundingBox chunkBox) {
        for (StructurePiece piece : start.getPieces()) {
            if (!(piece instanceof OceanRuinPieces.Piece)) continue;
            boolean cold = ((OceanRuinPieceAccessor) piece).onetwenty$getBiomeType() == OceanRuinStructure.Type.COLD;
            Block match = cold ? Blocks.GRAVEL : Blocks.SAND;
            Block suspicious = cold ? ModBlocks.SUSPICIOUS_GRAVEL.get() : ModBlocks.SUSPICIOUS_SAND.get();
            ResourceLocation loot = cold ? OCEAN_RUIN_COLD : OCEAN_RUIN_WARM;
            MutableBoundingBox box = piece.getBoundingBox();
            Random random = new Random(level.getSeed() ^ BlockPos.asLong(box.x0, box.y0, box.z0) * 31L);
            for (int i = 0; i < 5; i++) {
                int x = box.x0 + random.nextInt(box.getXSpan());
                int z = box.z0 + random.nextInt(box.getZSpan());
                if (x < chunkBox.x0 || x > chunkBox.x1 || z < chunkBox.z0 || z > chunkBox.z1) continue;
                for (int y = box.y1; y >= box.y0 - 3; y--) {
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
    public static void desertWell(ISeedReader level, BlockPos origin, Random random) {
        BlockPos center = origin.above();
        while (level.isEmptyBlock(center) && center.getY() > 2) center = center.below();
        if (!level.getBlockState(center).is(Blocks.WATER)) return;
        BlockPos[] spots = {center, center.east(), center.south(), center.west(), center.north()};
        place(level, spots[random.nextInt(spots.length)].below(1), ModBlocks.SUSPICIOUS_SAND.get(), DESERT_WELL);
        place(level, spots[random.nextInt(spots.length)].below(2), ModBlocks.SUSPICIOUS_SAND.get(), DESERT_WELL);
    }
}
