package fr.frostbreker.onetwenty.worldgen.ruins;

import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.function.Function;

/**
 * Vanilla random_spread structure placement (linear spread) and a per-world cache of the assembled structures,
 * so each structure is assembled once and every chunk it touches places its own part of it.
 */
final class RuinStarts<T> {
    private final int spacing, separation, salt;
    private final Map<World, Map<Long, List<T>>> cache = new WeakHashMap<>();

    RuinStarts(int spacing, int separation, int salt) {
        this.spacing = spacing;
        this.separation = separation;
        this.salt = salt;
    }

    /** Start chunks whose structure may reach the chunk (chunkX, chunkZ), at most {@code reach} chunks away. */
    List<ChunkPos> startsNear(World world, int chunkX, int chunkZ, int reach) {
        List<ChunkPos> starts = new ArrayList<>(4);
        long seed = world.getSeed();
        for (int rx = Math.floorDiv(chunkX - reach, this.spacing); rx <= Math.floorDiv(chunkX + reach, this.spacing); rx++) {
            for (int rz = Math.floorDiv(chunkZ - reach, this.spacing); rz <= Math.floorDiv(chunkZ + reach, this.spacing); rz++) {
                Random random = new Random(rx * 341873128712L + rz * 132897987541L + seed + this.salt);
                int sx = rx * this.spacing + random.nextInt(this.spacing - this.separation);
                int sz = rz * this.spacing + random.nextInt(this.spacing - this.separation);
                if (Math.abs(sx - chunkX) <= reach && Math.abs(sz - chunkZ) <= reach) starts.add(new ChunkPos(sx, sz));
            }
        }
        return starts;
    }

    synchronized List<T> get(World world, ChunkPos start, Function<ChunkPos, List<T>> assemble) {
        Map<Long, List<T>> map = this.cache.computeIfAbsent(world, w -> new LinkedHashMap<Long, List<T>>(16, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Long, List<T>> eldest) {
                return size() > 64;
            }
        });
        long key = ChunkPos.asLong(start.x, start.z);
        List<T> pieces = map.get(key);
        if (pieces == null) {
            pieces = assemble.apply(start);
            map.put(key, pieces);
        }
        return pieces;
    }

    /** The random a structure start uses (vanilla setLargeFeatureSeed). */
    static Random featureRandom(long seed, int chunkX, int chunkZ) {
        Random random = new Random(seed);
        long a = random.nextLong();
        long b = random.nextLong();
        random.setSeed(chunkX * a ^ chunkZ * b ^ seed);
        return random;
    }
}
