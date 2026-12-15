package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.world.archaeology.ArchaeologyPyramid;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.feature.structure.StructureManager;
import net.minecraft.world.ISeedReader;
import net.minecraft.block.Blocks;
import net.minecraft.util.Rotation;
import net.minecraft.block.BlockState;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.gen.feature.structure.ScatteredStructurePiece;
import net.minecraft.world.gen.feature.structure.IStructurePieceType;
import net.minecraft.world.gen.feature.structure.DesertPyramidPiece;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Adds the 1.20 archaeology cellar under the desert pyramid (DesertPyramidPiece#addCellar). */
@Mixin(DesertPyramidPiece.class)
public abstract class DesertPyramidPieceMixin extends ScatteredStructurePiece implements ArchaeologyPyramid {
    @Unique
    private final List<BlockPos> onetwenty$sandPositions = new ArrayList<>();
    @Unique
    private BlockPos onetwenty$roofPos = BlockPos.ZERO;

    protected DesertPyramidPieceMixin(IStructurePieceType type, Random random, int x, int y, int z, int width, int height, int depth) {
        super(type, random, x, y, z, width, height, depth);
    }

    @Override
    public List<BlockPos> onetwenty$getSandPositions() {
        return this.onetwenty$sandPositions;
    }

    @Override
    public BlockPos onetwenty$getRoofPos() {
        return this.onetwenty$roofPos;
    }

    @Inject(method = "postProcess", at = @At("RETURN"))
    private void onetwenty$addCellar(ISeedReader level, StructureManager structureManager, ChunkGenerator generator,
                                     Random random, MutableBoundingBox box, ChunkPos chunkPos, BlockPos pivot,
                                     CallbackInfoReturnable<Boolean> cir) {
        this.onetwenty$sandPositions.clear();
        this.onetwenty$addCellarStairs(level, box);
        this.onetwenty$addCellarRoom(level, box);
    }

    @Unique
    private void onetwenty$addCellarStairs(ISeedReader level, MutableBoundingBox box) {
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
    private void onetwenty$addCellarRoom(ISeedReader level, MutableBoundingBox box) {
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
    private void onetwenty$placeCollapsedRoof(ISeedReader level, MutableBoundingBox box, int x0, int y, int z0, int x1, int z1) {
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
