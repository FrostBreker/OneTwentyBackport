package fr.frostbreker.onetwenty.world.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MutableBoundingBox;
import net.minecraft.world.gen.IWorldGenerationReader;
import net.minecraft.world.gen.feature.BaseTreeFeatureConfig;
import net.minecraft.world.gen.feature.TreeFeature;
import net.minecraft.world.gen.foliageplacer.FoliagePlacer;
import net.minecraft.world.gen.trunkplacer.AbstractTrunkPlacer;
import net.minecraft.world.gen.trunkplacer.TrunkPlacerType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;

/** The 1.20 cherry trunk: a short trunk with one to three curved branches. */
public class CherryTrunkPlacer extends AbstractTrunkPlacer {
    private static final Codec<IntRange> BRANCH_START_CODEC = IntRange.CODEC.flatXmap(
            range -> range.max() - range.min() < 1
                    ? DataResult.error("Need at least 2 blocks variation for the branch starts to fit both branches")
                    : DataResult.success(range),
            DataResult::success
    );

    public static final Codec<CherryTrunkPlacer> CODEC = RecordCodecBuilder.create(instance ->
            trunkPlacerParts(instance)
                    .and(instance.group(
                            IntRange.CODEC.fieldOf("branch_count").forGetter(p -> p.branchCount),
                            IntRange.CODEC.fieldOf("branch_horizontal_length").forGetter(p -> p.branchHorizontalLength),
                            BRANCH_START_CODEC.fieldOf("branch_start_offset_from_top").forGetter(p -> p.branchStartOffsetFromTop),
                            IntRange.CODEC.fieldOf("branch_end_offset_from_top").forGetter(p -> p.branchEndOffsetFromTop)
                    ))
                    .apply(instance, CherryTrunkPlacer::new)
    );

    private final IntRange branchCount;
    private final IntRange branchHorizontalLength;
    private final IntRange branchStartOffsetFromTop;
    private final IntRange secondBranchStartOffsetFromTop;
    private final IntRange branchEndOffsetFromTop;

    public CherryTrunkPlacer(int baseHeight, int heightRandA, int heightRandB,
                             IntRange branchCount, IntRange branchHorizontalLength,
                             IntRange branchStartOffsetFromTop, IntRange branchEndOffsetFromTop) {
        super(baseHeight, heightRandA, heightRandB);
        this.branchCount = branchCount;
        this.branchHorizontalLength = branchHorizontalLength;
        this.branchStartOffsetFromTop = branchStartOffsetFromTop;
        this.secondBranchStartOffsetFromTop = IntRange.of(branchStartOffsetFromTop.min(),
                Math.max(branchStartOffsetFromTop.min(), branchStartOffsetFromTop.max() - 1));
        this.branchEndOffsetFromTop = branchEndOffsetFromTop;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTrunkPlacerTypes.CHERRY_TRUNK_PLACER;
    }

    @Override
    public List<FoliagePlacer.Foliage> placeTrunk(IWorldGenerationReader level, Random random, int freeTreeHeight,
                                                  BlockPos pos, Set<BlockPos> logs, MutableBoundingBox box,
                                                  BaseTreeFeatureConfig config) {
        setDirtAt(level, pos.below());
        int firstBranchHeight = Math.max(0, freeTreeHeight - 1 + this.branchStartOffsetFromTop.sample(random));
        int secondBranchHeight = Math.max(0, freeTreeHeight - 1 + this.secondBranchStartOffsetFromTop.sample(random));
        if (secondBranchHeight >= firstBranchHeight) {
            secondBranchHeight++;
        }

        int branches = this.branchCount.sample(random);
        boolean hasThreeBranches = branches == 3;
        boolean hasTwoOrMoreBranches = branches >= 2;
        int trunkHeight;
        if (hasThreeBranches) {
            trunkHeight = freeTreeHeight;
        } else if (hasTwoOrMoreBranches) {
            trunkHeight = Math.max(firstBranchHeight, secondBranchHeight) + 1;
        } else {
            trunkHeight = firstBranchHeight + 1;
        }

        for (int y = 0; y < trunkHeight; y++) {
            placeLog(level, random, pos.above(y), logs, box, config);
        }

        List<FoliagePlacer.Foliage> attachments = new ArrayList<>();
        if (hasThreeBranches) {
            attachments.add(new FoliagePlacer.Foliage(pos.above(trunkHeight), 0, false));
        }

        BlockPos.Mutable mutablePos = new BlockPos.Mutable();
        Direction firstDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Function<BlockState, BlockState> axisSetter = state -> state.hasProperty(RotatedPillarBlock.AXIS)
                ? state.setValue(RotatedPillarBlock.AXIS, firstDirection.getAxis())
                : state;
        attachments.add(this.generateBranch(level, random, freeTreeHeight, pos, logs, box, config, axisSetter,
                firstDirection, firstBranchHeight, firstBranchHeight < trunkHeight - 1, mutablePos));

        if (hasTwoOrMoreBranches) {
            attachments.add(this.generateBranch(level, random, freeTreeHeight, pos, logs, box, config, axisSetter,
                    firstDirection.getOpposite(), secondBranchHeight, secondBranchHeight < trunkHeight - 1, mutablePos));
        }

        return attachments;
    }

    private FoliagePlacer.Foliage generateBranch(IWorldGenerationReader level, Random random, int freeTreeHeight,
                                                 BlockPos pos, Set<BlockPos> logs, MutableBoundingBox box,
                                                 BaseTreeFeatureConfig config,
                                                 Function<BlockState, BlockState> axisSetter,
                                                 Direction direction, int branchStartHeight, boolean hasTrunkAbove,
                                                 BlockPos.Mutable mutablePos) {
        mutablePos.set(pos).move(Direction.UP, branchStartHeight);
        int branchEndY = freeTreeHeight - 1 + this.branchEndOffsetFromTop.sample(random);
        boolean horizontalExtra = hasTrunkAbove || branchEndY < branchStartHeight;
        int horizLength = this.branchHorizontalLength.sample(random) + (horizontalExtra ? 1 : 0);
        BlockPos endPos = pos.relative(direction, horizLength).above(branchEndY);
        int horizSteps = horizontalExtra ? 2 : 1;

        for (int i = 0; i < horizSteps; i++) {
            placeLog(level, random, mutablePos.move(direction), logs, box, config, axisSetter);
        }

        Direction verticalDir = endPos.getY() > mutablePos.getY() ? Direction.UP : Direction.DOWN;
        while (true) {
            int dist = mutablePos.distManhattan(endPos);
            if (dist == 0) {
                return new FoliagePlacer.Foliage(endPos.above(), 0, false);
            }
            float verticalChance = (float) Math.abs(endPos.getY() - mutablePos.getY()) / (float) dist;
            boolean moveVertically = random.nextFloat() < verticalChance;
            mutablePos.move(moveVertically ? verticalDir : direction);
            placeLog(level, random, mutablePos, logs, box, config, moveVertically ? Function.identity() : axisSetter);
        }
    }

    /** 1.16.5 placeLog cannot rotate the log, so branches use this copy that applies the axis. */
    private static void placeLog(IWorldGenerationReader level, Random random, BlockPos pos, Set<BlockPos> logs,
                                 MutableBoundingBox box, BaseTreeFeatureConfig config,
                                 Function<BlockState, BlockState> stateModifier) {
        if (TreeFeature.validTreePos(level, pos)) {
            setBlock(level, pos, stateModifier.apply(config.trunkProvider.getState(random, pos)), box);
            logs.add(pos.immutable());
        }
    }
}
