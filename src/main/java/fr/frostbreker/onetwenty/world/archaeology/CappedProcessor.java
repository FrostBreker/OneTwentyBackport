package fr.frostbreker.onetwenty.world.archaeology;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.gen.feature.template.IStructureProcessorType;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.StructureProcessor;
import net.minecraft.world.gen.feature.template.Template;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Backport of the 1.20 {@code minecraft:capped} processor: runs its delegate on at most {@code limit} blocks of the
 * whole template, picked at random. Per block it does nothing; the capping runs once the template's blocks are all
 * processed (see StructureTemplateMixin), as vanilla's finalizeProcessing does.
 */
public class CappedProcessor extends StructureProcessor {
    public static final Codec<CappedProcessor> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            IStructureProcessorType.SINGLE_CODEC.fieldOf("delegate").forGetter(p -> p.delegate),
            Codec.intRange(1, 4096).fieldOf("limit").forGetter(p -> p.limit)
    ).apply(instance, CappedProcessor::new));

    private final StructureProcessor delegate;
    private final int limit;

    public CappedProcessor(StructureProcessor delegate, int limit) {
        this.delegate = delegate;
        this.limit = limit;
    }

    @Override
    protected IStructureProcessorType<?> getType() {
        return TrailRuins.CAPPED;
    }

    @Override
    public Template.BlockInfo processBlock(IWorldReader level, BlockPos offset, BlockPos pos, Template.BlockInfo original,
                                           Template.BlockInfo current, PlacementSettings settings) {
        return current;
    }

    public void finalizeProcessing(IWorld level, BlockPos offset, BlockPos pos, List<Template.BlockInfo> infos, PlacementSettings settings) {
        if (infos.isEmpty()) return;
        long seed = level instanceof ISeedReader ? ((ISeedReader) level).getSeed() : 0L;
        Random random = new Random(seed ^ MathHelper.getSeed(offset));
        int max = Math.min(this.limit, infos.size());
        List<Integer> order = new ArrayList<>(infos.size());
        for (int i = 0; i < infos.size(); i++) order.add(i);
        Collections.shuffle(order, random);
        int changed = 0;
        for (int i : order) {
            if (changed >= max) break;
            Template.BlockInfo current = infos.get(i);
            Template.BlockInfo result = this.delegate.processBlock(level, offset, pos, current, current, settings);
            if (result != null && result != current) {
                changed++;
                infos.set(i, result);
            }
        }
    }
}
