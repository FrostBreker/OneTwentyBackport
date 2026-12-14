package fr.frostbreker.onetwenty.world.tree;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Random;

/**
 * An inclusive integer range sampled uniformly. Stands in for the 1.17+ IntProvider / UniformInt,
 * which do not exist in 1.16.5.
 */
public final class IntRange {
    public static final Codec<IntRange> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("min_inclusive").forGetter(IntRange::min),
            Codec.INT.fieldOf("max_inclusive").forGetter(IntRange::max)
    ).apply(instance, IntRange::of));

    private final int min;
    private final int max;

    private IntRange(int min, int max) {
        this.min = min;
        this.max = Math.max(min, max);
    }

    public static IntRange of(int min, int max) {
        return new IntRange(min, max);
    }

    public static IntRange constant(int value) {
        return new IntRange(value, value);
    }

    public int min() {
        return this.min;
    }

    public int max() {
        return this.max;
    }

    public int sample(Random random) {
        return this.min == this.max ? this.min : this.min + random.nextInt(this.max - this.min + 1);
    }
}
