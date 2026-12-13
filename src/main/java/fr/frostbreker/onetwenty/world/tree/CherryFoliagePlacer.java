package fr.frostbreker.onetwenty.world.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;

import java.util.function.BiConsumer;

public class CherryFoliagePlacer extends FoliagePlacer {
    public static final Codec<CherryFoliagePlacer> CODEC = RecordCodecBuilder.create(instance ->
            foliagePlacerParts(instance)
                    .and(instance.group(
                            IntProvider.codec(4, 16).fieldOf("height").forGetter(p -> p.height),
                            Codec.floatRange(0.0F, 1.0F).fieldOf("wide_bottom_layer_hole_chance").forGetter(p -> p.wideBottomLayerHoleChance),
                            Codec.floatRange(0.0F, 1.0F).fieldOf("corner_hole_chance").forGetter(p -> p.cornerHoleChance),
                            Codec.floatRange(0.0F, 1.0F).fieldOf("hanging_leaves_chance").forGetter(p -> p.hangingLeavesChance),
                            Codec.floatRange(0.0F, 1.0F).fieldOf("hanging_leaves_extension_chance").forGetter(p -> p.hangingLeavesExtensionChance)
                    ))
                    .apply(instance, CherryFoliagePlacer::new)
    );

    private final IntProvider height;
    private final float wideBottomLayerHoleChance;
    private final float cornerHoleChance;
    private final float hangingLeavesChance;
    private final float hangingLeavesExtensionChance;

    public CherryFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider height,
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
    protected void createFoliage(LevelSimulatedReader level,
                                 BiConsumer<BlockPos, BlockState> blockSetter,
                                 RandomSource random,
                                 TreeConfiguration config,
                                 int maxFreeTreeHeight,
                                 FoliageAttachment attachment,
                                 int foliageHeight,
                                 int foliageRadius,
                                 int offset) {
        boolean doubleTrunk = attachment.doubleTrunk();
        BlockPos topPos = attachment.pos().above(offset);
        int radius = foliageRadius + attachment.radiusOffset() - 1;
        this.placeLeavesRow(level, blockSetter, random, config, topPos, radius - 2, foliageHeight - 3, doubleTrunk);
        this.placeLeavesRow(level, blockSetter, random, config, topPos, radius - 1, foliageHeight - 4, doubleTrunk);

        for (int y = foliageHeight - 5; y >= 0; y--) {
            this.placeLeavesRow(level, blockSetter, random, config, topPos, radius, y, doubleTrunk);
        }

        this.placeLeavesRowWithHangingLeavesBelow(level, blockSetter, random, config, topPos, radius, -1, doubleTrunk, this.hangingLeavesChance, this.hangingLeavesExtensionChance);
        this.placeLeavesRowWithHangingLeavesBelow(level, blockSetter, random, config, topPos, radius - 1, -2, doubleTrunk, this.hangingLeavesChance, this.hangingLeavesExtensionChance);
    }

    private void placeLeavesRowWithHangingLeavesBelow(LevelSimulatedReader level,
                                                      BiConsumer<BlockPos, BlockState> blockSetter,
                                                      RandomSource random,
                                                      TreeConfiguration config,
                                                      BlockPos pos,
                                                      int range,
                                                      int localY,
                                                      boolean large,
                                                      float hangingChance,
                                                      float extensionChance) {
        this.placeLeavesRow(level, blockSetter, random, config, pos, range, localY, large);
        int extra = large ? 1 : 0;
        BlockPos layerPos = pos.below();
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            net.minecraft.core.Direction cw = dir.getClockWise();
            int maxAlong = cw.getAxisDirection() == net.minecraft.core.Direction.AxisDirection.POSITIVE ? range + extra : range;
            mutablePos.setWithOffset(pos, 0, localY - 1, 0).move(cw, maxAlong).move(dir, -range);
            for (int step = -range; step < range + extra; step++) {
                boolean hasLeafAbove = level.isStateAtPosition(mutablePos.above(), state -> state.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock);
                if (hasLeafAbove && random.nextFloat() < hangingChance) {
                    tryPlaceLeaf(level, blockSetter, random, config, mutablePos);
                    if (random.nextFloat() < extensionChance) {
                        tryPlaceLeaf(level, blockSetter, random, config, mutablePos.below());
                    }
                }
                mutablePos.move(dir);
            }
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return this.height.sample(random);
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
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
