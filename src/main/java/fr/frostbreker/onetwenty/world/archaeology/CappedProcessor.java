package fr.frostbreker.onetwenty.world.archaeology;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Backport of the 1.20 {@code minecraft:capped} processor: runs its delegate on at most {@code limit} blocks of the
 * whole template, picked at random. Per block it does nothing; the capping runs once the template's blocks are all
 * processed (see StructureTemplateMixin), as vanilla's finalizeProcessing does.
 */
public class CappedProcessor extends StructureProcessor {
    public static final Codec<CappedProcessor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StructureProcessorType.SINGLE_CODEC.fieldOf("delegate").forGetter(p -> p.delegate),
            IntProvider.POSITIVE_CODEC.fieldOf("limit").forGetter(p -> p.limit)
    ).apply(instance, CappedProcessor::new));

    private final StructureProcessor delegate;
    private final IntProvider limit;

    public CappedProcessor(StructureProcessor delegate, IntProvider limit) {
        this.delegate = delegate;
        this.limit = limit;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return TrailRuins.CAPPED.get();
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos offset, BlockPos pos,
                                                             StructureTemplate.StructureBlockInfo original,
                                                             StructureTemplate.StructureBlockInfo current,
                                                             StructurePlaceSettings settings) {
        return current;
    }

    public void finalizeProcessing(LevelAccessor level, BlockPos offset, BlockPos pos,
                                   List<StructureTemplate.StructureBlockInfo> infos, StructurePlaceSettings settings) {
        if (this.limit.getMaxValue() == 0 || infos.isEmpty()) return;
        long seed = level instanceof WorldGenLevel worldGen ? worldGen.getSeed() : 0L;
        RandomSource random = RandomSource.create(seed).forkPositional().at(offset);
        int max = Math.min(this.limit.sample(random), infos.size());
        if (max < 1) return;
        List<Integer> order = new ArrayList<>(infos.size());
        for (int i = 0; i < infos.size(); i++) order.add(i);
        for (int i = order.size(); i > 1; i--) Collections.swap(order, i - 1, random.nextInt(i));
        int changed = 0;
        for (int i : order) {
            if (changed >= max) break;
            StructureTemplate.StructureBlockInfo current = infos.get(i);
            StructureTemplate.StructureBlockInfo result = this.delegate.processBlock(level, offset, pos, current, current, settings);
            if (result != null && result != current) {
                changed++;
                infos.set(i, result);
            }
        }
    }
}
