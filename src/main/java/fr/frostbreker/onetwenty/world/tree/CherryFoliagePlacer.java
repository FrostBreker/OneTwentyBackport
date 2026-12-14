package fr.frostbreker.onetwenty.world.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.LeavesBlock;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.gen.IWorldGenerationReader;
import net.minecraft.world.gen.feature.BaseTreeFeatureConfig;
import net.minecraft.world.gen.feature.FeatureSpread;
import net.minecraft.world.gen.feature.TreeFeature;
import net.minecraft.world.gen.foliageplacer.FoliagePlacer;
import net.minecraft.world.gen.foliageplacer.FoliagePlacerType;

import java.util.Random;
import java.util.Set;

/** The 1.20 cherry canopy: wide layered leaves with hanging leaves below. */
public class CherryFoliagePlacer extends FoliagePlacer {
    public static final Codec<CherryFoliagePlacer> CODEC = RecordCodecBuilder.create(instance ->
            foliagePlacerParts(instance)
                    .and(instance.group(
                            IntRange.CODEC.fieldOf("height").forGetter(p -> p.height),
                            Codec.floatRange(0.0F, 1.0F).fieldOf("wide_bottom_layer_hole_chance").forGetter(p -> p.wideBottomLayerHoleChance),
                            Codec.floatRange(0.0F, 1.0F).fieldOf("corner_hole_chance").forGetter(p -> p.cornerHoleChance),
                            Codec.floatRange(0.0F, 1.0F).fieldOf("hanging_leaves_chance").forGetter(p -> p.hangingLeavesChance),
                            Codec.floatRange(0.0F, 1.0F).fieldOf("hanging_leaves_extension_chance").forGetter(p -> p.hangingLeavesExtensionChance)
                    ))
                    .apply(instance, CherryFoliagePlacer::new)
    );

    private final IntRange height;
    private final float wideBottomLayerHoleChance;
    private final float cornerHoleChance;
    private final float hangingLeavesChance;
    private final float hangingLeavesExtensionChance;

    public CherryFoliagePlacer(FeatureSpread radius, FeatureSpread offset, IntRange height,
                               float wideBottomLayerHoleChance, float cornerHoleChance,
                               float hangingLeavesChance, float hangingLeavesExtensionChance) {
        super(radius, offset);
        this.height = height;
        this.wideBottomLayerHoleChance = wideBottomLayerHoleChance;
        this.cornerHoleChance = cornerHoleChance;
        this.hangingLeavesChance = hangingLeavesChance;
        this.hangingLeavesExtensionChance = hangingLeavesExtensionChance;
    }

    @Override
    protected FoliagePlacerType<?> type() {
        return ModFoliagePlacerTypes.CHERRY_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(IWorldGenerationReader level, Random random, BaseTreeFeatureConfig config,
                                 int maxFreeTreeHeight, Foliage attachment, int foliageHeight, int foliageRadius,
                                 Set<BlockPos> leaves, int offset, MutableBoundingBox box) {
        boolean doubleTrunk = attachment.doubleTrunk();
        BlockPos topPos = attachment.foliagePos().above(offset);
        int radius = foliageRadius + attachment.radiusOffset() - 1;
        this.placeLeavesRow(level, random, config, topPos, radius - 2, leaves, foliageHeight - 3, doubleTrunk, box);
        this.placeLeavesRow(level, random, config, topPos, radius - 1, leaves, foliageHeight - 4, doubleTrunk, box);

        for (int y = foliageHeight - 5; y >= 0; y--) {
            this.placeLeavesRow(level, random, config, topPos, radius, leaves, y, doubleTrunk, box);
        }

        this.placeLeavesRowWithHangingLeavesBelow(level, random, config, topPos, radius, -1, doubleTrunk, leaves, box);
        this.placeLeavesRowWithHangingLeavesBelow(level, random, config, topPos, radius - 1, -2, doubleTrunk, leaves, box);
    }

    private void placeLeavesRowWithHangingLeavesBelow(IWorldGenerationReader level, Random random,
                                                      BaseTreeFeatureConfig config, BlockPos pos, int range,
                                                      int localY, boolean large, Set<BlockPos> leaves,
                                                      MutableBoundingBox box) {
        this.placeLeavesRow(level, random, config, pos, range, leaves, localY, large, box);
        int extra = large ? 1 : 0;
        BlockPos.Mutable mutablePos = new BlockPos.Mutable();

        for (Direction dir : Direction.Plane.HORIZONTAL) {
            Direction cw = dir.getClockWise();
            int maxAlong = cw.getAxisDirection() == Direction.AxisDirection.POSITIVE ? range + extra : range;
            mutablePos.setWithOffset(pos, 0, localY - 1, 0).move(cw, maxAlong).move(dir, -range);
            for (int step = -range; step < range + extra; step++) {
                boolean hasLeafAbove = level.isStateAtPosition(mutablePos.above(), state -> state.getBlock() instanceof LeavesBlock);
                if (hasLeafAbove && random.nextFloat() < this.hangingLeavesChance) {
                    tryPlaceLeaf(level, random, config, mutablePos, leaves, box);
                    if (random.nextFloat() < this.hangingLeavesExtensionChance) {
                        tryPlaceLeaf(level, random, config, mutablePos.below(), leaves, box);
                    }
                }
                mutablePos.move(dir);
            }
        }
    }

    /** 1.16.5 has no FoliagePlacer.tryPlaceLeaf: same logic as one cell of placeLeavesRow. */
    private static void tryPlaceLeaf(IWorldGenerationReader level, Random random, BaseTreeFeatureConfig config,
                                     BlockPos pos, Set<BlockPos> leaves, MutableBoundingBox box) {
        if (TreeFeature.validTreePos(level, pos)) {
            level.setBlock(pos, config.leavesProvider.getState(random, pos), 19);
            box.expand(new MutableBoundingBox(pos, pos));
            leaves.add(pos.immutable());
        }
    }

    @Override
    public int foliageHeight(Random random, int height, BaseTreeFeatureConfig config) {
        return this.height.sample(random);
    }

    @Override
    protected boolean shouldSkipLocation(Random random, int localX, int localY, int localZ, int range, boolean large) {
        if (localY == -1 && (localX == range || localZ == range) && random.nextFloat() < this.wideBottomLayerHoleChance) {
            return true;
        }
        boolean isCorner = localX == range && localZ == range;
        boolean wide = range > 2;
        if (wide) {
            return isCorner || localX + localZ > range * 2 - 2 && random.nextFloat() < this.cornerHoleChance;
        }
        return isCorner && random.nextFloat() < this.cornerHoleChance;
    }
}
