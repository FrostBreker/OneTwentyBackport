package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.world.archaeology.ArchaeologyPyramid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.ScatteredFeaturePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.structures.DesertPyramidPiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Adds the 1.20 archaeology cellar under the desert pyramid (DesertPyramidPiece#addCellar). */
@Mixin(DesertPyramidPiece.class)
public abstract class DesertPyramidPieceMixin extends ScatteredFeaturePiece implements ArchaeologyPyramid {
    @Unique
    private final List<BlockPos> onetwenty$sandPositions = new ArrayList<>();
    @Unique
    private BlockPos onetwenty$roofPos = BlockPos.ZERO;

    protected DesertPyramidPieceMixin(StructurePieceType type, int x, int y, int z, int width, int height, int depth, Direction direction) {
        super(type, x, y, z, width, height, depth, direction);
    }

    @Override
    public List<BlockPos> onetwenty$getSandPositions() {
        return this.onetwenty$sandPositions;
    }

    @Override
    public BlockPos onetwenty$getRoofPos() {
        return this.onetwenty$roofPos;
    }

    @Inject(method = "postProcess", at = @At("TAIL"))
    private void onetwenty$addCellar(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                                     RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pivot, CallbackInfo ci) {
        if (this.heightPosition < 0) return;
        this.onetwenty$sandPositions.clear();
        this.onetwenty$addCellarStairs(level, box);
        this.onetwenty$addCellarRoom(level, box);
    }

    @Unique
    private void onetwenty$addCellarStairs(WorldGenLevel level, BoundingBox box) {
        int x = 16, y = -4, z = 13;
        BlockState stairs = Blocks.SANDSTONE_STAIRS.defaultBlockState().rotate(Rotation.COUNTERCLOCKWISE_90);
        this.placeBlock(level, stairs, 13, -1, 17, box);
        this.placeBlock(level, stairs, 14, -2, 17, box);
        this.placeBlock(level, stairs, 15, -3, 17, box);
        BlockState sand = Blocks.SAND.defaultBlockState();
        BlockState sandstone = Blocks.SANDSTONE.defaultBlockState();
        boolean flip = level.getRandom().nextBoolean();
        this.placeBlock(level, sand, x - 4, y + 4, z + 4, box);
        this.placeBlock(level, sand, x - 3, y + 4, z + 4, box);
        this.placeBlock(level, sand, x - 2, y + 4, z + 4, box);
        this.placeBlock(level, sand, x - 1, y + 4, z + 4, box);
        this.placeBlock(level, sand, x, y + 4, z + 4, box);
        this.placeBlock(level, sand, x - 2, y + 3, z + 4, box);
        this.placeBlock(level, flip ? sand : sandstone, x - 1, y + 3, z + 4, box);
        this.placeBlock(level, !flip ? sand : sandstone, x, y + 3, z + 4, box);
        this.placeBlock(level, sand, x - 1, y + 2, z + 4, box);
        this.placeBlock(level, sandstone, x, y + 2, z + 4, box);
        this.placeBlock(level, sand, x, y + 1, z + 4, box);
    }

    @Unique
    private void onetwenty$addCellarRoom(WorldGenLevel level, BoundingBox box) {
        int x = 16, y = -4, z = 13;
        BlockState cut = Blocks.CUT_SANDSTONE.defaultBlockState();
        BlockState chiseled = Blocks.CHISELED_SANDSTONE.defaultBlockState();
        this.generateBox(level, box, x - 3, y + 1, z - 3, x - 3, y + 1, z + 2, cut, cut, true);
        this.generateBox(level, box, x + 3, y + 1, z - 3, x + 3, y + 1, z + 2, cut, cut, true);
        this.generateBox(level, box, x - 3, y + 1, z - 3, x + 3, y + 1, z - 2, cut, cut, true);
        this.generateBox(level, box, x - 3, y + 1, z + 3, x + 3, y + 1, z + 3, cut, cut, true);
        this.generateBox(level, box, x - 3, y + 2, z - 3, x - 3, y + 2, z + 2, chiseled, chiseled, true);
        this.generateBox(level, box, x + 3, y + 2, z - 3, x + 3, y + 2, z + 2, chiseled, chiseled, true);
        this.generateBox(level, box, x - 3, y + 2, z - 3, x + 3, y + 2, z - 2, chiseled, chiseled, true);
        this.generateBox(level, box, x - 3, y + 2, z + 3, x + 3, y + 2, z + 3, chiseled, chiseled, true);
        this.generateBox(level, box, x - 3, -1, z - 3, x - 3, -1, z + 2, cut, cut, true);
        this.generateBox(level, box, x + 3, -1, z - 3, x + 3, -1, z + 2, cut, cut, true);
        this.generateBox(level, box, x - 3, -1, z - 3, x + 3, -1, z - 2, cut, cut, true);
        this.generateBox(level, box, x - 3, -1, z + 3, x + 3, -1, z + 3, cut, cut, true);
        for (int sy = y + 1; sy <= y + 3; sy++) {
            for (int sx = x - 2; sx <= x + 2; sx++) {
                for (int sz = z - 2; sz <= z + 2; sz++) {
                    this.onetwenty$placeSand(sx, sy, sz);
                }
            }
        }
        this.onetwenty$placeCollapsedRoof(level, box, x - 2, y + 4, z - 2, x + 2, z + 2);
        BlockState orange = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        BlockState blue = Blocks.BLUE_TERRACOTTA.defaultBlockState();
        this.placeBlock(level, blue, x, y, z, box);
        this.placeBlock(level, orange, x + 1, y, z - 1, box);
        this.placeBlock(level, orange, x + 1, y, z + 1, box);
        this.placeBlock(level, orange, x - 1, y, z - 1, box);
        this.placeBlock(level, orange, x - 1, y, z + 1, box);
        this.placeBlock(level, orange, x + 2, y, z, box);
        this.placeBlock(level, orange, x - 2, y, z, box);
        this.placeBlock(level, orange, x, y, z + 2, box);
        this.placeBlock(level, orange, x, y, z - 2, box);
        this.placeBlock(level, orange, x + 3, y, z, box);
        this.onetwenty$placeSand(x + 3, y + 1, z);
        this.onetwenty$placeSand(x + 3, y + 2, z);
        this.placeBlock(level, cut, x + 4, y + 1, z, box);
        this.placeBlock(level, chiseled, x + 4, y + 2, z, box);
        this.placeBlock(level, orange, x - 3, y, z, box);
        this.onetwenty$placeSand(x - 3, y + 1, z);
        this.onetwenty$placeSand(x - 3, y + 2, z);
        this.placeBlock(level, cut, x - 4, y + 1, z, box);
        this.placeBlock(level, chiseled, x - 4, y + 2, z, box);
        this.placeBlock(level, orange, x, y, z + 3, box);
        this.onetwenty$placeSand(x, y + 1, z + 3);
        this.onetwenty$placeSand(x, y + 2, z + 3);
        this.placeBlock(level, orange, x, y, z - 3, box);
        this.onetwenty$placeSand(x, y + 1, z - 3);
        this.onetwenty$placeSand(x, y + 2, z - 3);
        this.placeBlock(level, cut, x, y + 1, z - 4, box);
        this.placeBlock(level, chiseled, x, -2, z - 4, box);
    }

    @Unique
    private void onetwenty$placeSand(int x, int y, int z) {
        this.onetwenty$sandPositions.add(new BlockPos(this.getWorldX(x, z), this.getWorldY(y), this.getWorldZ(x, z)));
    }

    @Unique
    private void onetwenty$placeCollapsedRoof(WorldGenLevel level, BoundingBox box, int x0, int y, int z0, int x1, int z1) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                BlockState state = level.getRandom().nextFloat() < 0.33F ? Blocks.SANDSTONE.defaultBlockState() : Blocks.SAND.defaultBlockState();
                this.placeBlock(level, state, x, y, z, box);
            }
        }
        BlockPos corner = new BlockPos(this.getWorldX(x0, z0), this.getWorldY(y), this.getWorldZ(x0, z0));
        Random random = new Random(level.getSeed() ^ corner.asLong());
        int rx = x0 + random.nextInt(x1 - x0 + 1);
        int rz = z0 + random.nextInt(z1 - z0 + 1);
        this.onetwenty$roofPos = new BlockPos(this.getWorldX(rx, rz), this.getWorldY(y), this.getWorldZ(rx, rz));
    }
}
