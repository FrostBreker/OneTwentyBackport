package fr.frostbreker.onetwenty.world.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class CherryTrunkPlacer extends TrunkPlacer {
    private static final Codec<UniformInt> BRANCH_START_CODEC = UniformInt.CODEC.flatXmap(
            uniformInt -> uniformInt.getMaxValue() - uniformInt.getMinValue() < 1
                    ? DataResult.error(() -> "Need at least 2 blocks variation for the branch starts to fit both branches")
                    : DataResult.success(uniformInt),
            DataResult::success
    );

    public static final Codec<CherryTrunkPlacer> CODEC = RecordCodecBuilder.create(instance ->
            trunkPlacerParts(instance)
                    .and(instance.group(
                            IntProvider.codec(1, 3).fieldOf("branch_count").forGetter(p -> p.branchCount),
                            IntProvider.codec(2, 16).fieldOf("branch_horizontal_length").forGetter(p -> p.branchHorizontalLength),
                            IntProvider.codec(-16, 0).fieldOf("branch_start_offset_from_top").forGetter(p -> p.branchStartOffsetFromTop),
                            IntProvider.codec(-16, 16).fieldOf("branch_end_offset_from_top").forGetter(p -> p.branchEndOffsetFromTop)
                    ))
                    .apply(instance, (baseHeight, heightRandA, heightRandB, branchCount, branchHorizLen, branchStartOffset, branchEndOffset) ->
                            new CherryTrunkPlacer(baseHeight, heightRandA, heightRandB, branchCount, branchHorizLen,
                                    UniformInt.of(branchStartOffset.getMinValue(), branchStartOffset.getMaxValue()), branchEndOffset))
    );

    private final IntProvider branchCount;
    private final IntProvider branchHorizontalLength;
    private final UniformInt branchStartOffsetFromTop;
    private final UniformInt secondBranchStartOffsetFromTop;
    private final IntProvider branchEndOffsetFromTop;

    public CherryTrunkPlacer(int baseHeight, int heightRandA, int heightRandB,
                             IntProvider branchCount, IntProvider branchHorizontalLength,
                             UniformInt branchStartOffsetFromTop, IntProvider branchEndOffsetFromTop) {
        super(baseHeight, heightRandA, heightRandB);
        this.branchCount = branchCount;
        this.branchHorizontalLength = branchHorizontalLength;
        this.branchStartOffsetFromTop = branchStartOffsetFromTop;
        this.secondBranchStartOffsetFromTop = UniformInt.of(branchStartOffsetFromTop.getMinValue(), Math.max(branchStartOffsetFromTop.getMinValue(), branchStartOffsetFromTop.getMaxValue() - 1));
        this.branchEndOffsetFromTop = branchEndOffsetFromTop;
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTrunkPlacerTypes.CHERRY_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level,
                                                            BiConsumer<BlockPos, BlockState> blockSetter,
                                                            RandomSource random,
                                                            int freeTreeHeight,
                                                            BlockPos pos,
                                                            TreeConfiguration config) {
        setDirtAt(level, blockSetter, random, pos.below(), config);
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
            this.placeLog(level, blockSetter, random, pos.above(y), config);
        }

        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        if (hasThreeBranches) {
            attachments.add(new FoliagePlacer.FoliageAttachment(pos.above(trunkHeight), 0, false));
        }

        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        Direction firstDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        Function<BlockState, BlockState> axisSetter = state -> state.hasProperty(RotatedPillarBlock.AXIS)
                ? state.setValue(RotatedPillarBlock.AXIS, firstDirection.getAxis())
                : state;
        attachments.add(this.generateBranch(level, blockSetter, random, freeTreeHeight, pos, config, axisSetter, firstDirection, firstBranchHeight, firstBranchHeight < trunkHeight - 1, mutablePos));

        if (hasTwoOrMoreBranches) {
            attachments.add(this.generateBranch(level, blockSetter, random, freeTreeHeight, pos, config, axisSetter, firstDirection.getOpposite(), secondBranchHeight, secondBranchHeight < trunkHeight - 1, mutablePos));
        }

        return attachments;
    }

    private FoliagePlacer.FoliageAttachment generateBranch(LevelSimulatedReader level,
                                                           BiConsumer<BlockPos, BlockState> blockSetter,
                                                           RandomSource random,
                                                           int freeTreeHeight,
                                                           BlockPos pos,
                                                           TreeConfiguration config,
                                                           Function<BlockState, BlockState> axisSetter,
                                                           Direction direction,
                                                           int branchStartHeight,
                                                           boolean hasTrunkAbove,
                                                           BlockPos.MutableBlockPos mutablePos) {
        mutablePos.set(pos).move(Direction.UP, branchStartHeight);
        int branchEndY = freeTreeHeight - 1 + this.branchEndOffsetFromTop.sample(random);
        boolean horizontalExtra = hasTrunkAbove || branchEndY < branchStartHeight;
        int horizLength = this.branchHorizontalLength.sample(random) + (horizontalExtra ? 1 : 0);
        BlockPos endPos = pos.relative(direction, horizLength).above(branchEndY);
        int horizSteps = horizontalExtra ? 2 : 1;

        for (int i = 0; i < horizSteps; i++) {
            this.placeLog(level, blockSetter, random, mutablePos.move(direction), config, axisSetter);
        }

        Direction verticalDir = endPos.getY() > mutablePos.getY() ? Direction.UP : Direction.DOWN;
        while (true) {
            int dist = mutablePos.distManhattan(endPos);
            if (dist == 0) {
                return new FoliagePlacer.FoliageAttachment(endPos.above(), 0, false);
            }
            float verticalChance = (float) Math.abs(endPos.getY() - mutablePos.getY()) / (float) dist;
            boolean moveVertically = random.nextFloat() < verticalChance;
            mutablePos.move(moveVertically ? verticalDir : direction);
            this.placeLog(level, blockSetter, random, mutablePos, config, moveVertically ? Function.identity() : axisSetter);
        }
    }
}
