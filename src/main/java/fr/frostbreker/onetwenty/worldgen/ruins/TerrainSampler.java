package fr.frostbreker.onetwenty.worldgen.ruins;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.ChunkGeneratorOverworld;
import net.minecraft.world.gen.IChunkGenerator;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The 1.12 counterpart of the 1.20 worldgen heightmaps (WORLD_SURFACE_WG and OCEAN_FLOOR_WG): it runs the overworld
 * noise for a chunk into a scratch primer, so a structure can read the terrain height of a chunk that does not exist
 * yet without generating it. The result only depends on the seed, so every chunk of a structure agrees on it.
 */
final class TerrainSampler {
    private static final Map<World, Map<Long, int[]>> CACHE = new WeakHashMap<>();

    private TerrainSampler() {
    }

    static boolean supports(IChunkGenerator generator) {
        return generator instanceof ChunkGeneratorOverworld;
    }

    /** First free height above the top non-air block (WORLD_SURFACE_WG). */
    static int surface(World world, IChunkGenerator generator, int x, int z) {
        return heights(world, generator, x >> 4, z >> 4)[(z & 15) << 4 | (x & 15)];
    }

    /** First free height above the top block that is neither air nor water (OCEAN_FLOOR_WG). */
    static int floor(World world, IChunkGenerator generator, int x, int z) {
        return heights(world, generator, x >> 4, z >> 4)[256 + ((z & 15) << 4 | (x & 15))];
    }

    private static synchronized int[] heights(World world, IChunkGenerator generator, int chunkX, int chunkZ) {
        Map<Long, int[]> cache = CACHE.computeIfAbsent(world, w -> new LinkedHashMap<Long, int[]>(64, 0.75F, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<Long, int[]> eldest) {
                return size() > 256;
            }
        });
        long key = ChunkPos.asLong(chunkX, chunkZ);
        int[] heights = cache.get(key);
        if (heights == null) {
            ChunkPrimer primer = new ChunkPrimer();
            ((ChunkGeneratorOverworld) generator).setBlocksInChunk(chunkX, chunkZ, primer);
            heights = new int[512];
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    int surface = 0, floor = 0;
                    for (int y = 255; y >= 0; y--) {
                        IBlockState state = primer.getBlockState(x, y, z);
                        Material material = state.getMaterial();
                        if (material == Material.AIR) continue;
                        if (surface == 0) surface = y + 1;
                        if (material != Material.WATER) {
                            floor = y + 1;
                            break;
                        }
                    }
                    heights[z << 4 | x] = surface;
                    heights[256 + (z << 4 | x)] = floor;
                }
            }
            cache.put(key, heights);
        }
        return heights;
    }
}
