package fr.frostbreker.onetwenty.worldgen.ruins;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.worldgen.ArchaeologyWorldGen;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraftforge.common.BiomeDictionary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * The 1.13+ ocean ruins (with their 1.20 archaeology) for 1.12.2, from the vanilla templates, pieces and structure
 * set. 1.12 has no warm oceans: an ocean ruin is warm when hot land (desert, savanna, mesa, jungle) lies within
 * 128 blocks, cold otherwise and always cold in frozen oceans. Drowned do not exist in 1.12, so their markers only
 * leave water.
 */
public final class OceanRuinsGen {
    private static final RuinStarts<Piece> STARTS = new RuinStarts<>(20, 8, 14357621);
    private static final int REACH = 3;
    private static final float LARGE_PROBABILITY = 0.3F;
    private static final float CLUSTER_PROBABILITY = 0.9F;
    private static final ResourceLocation CHEST_BIG = OneTwentyMod.id("chests/underwater_ruin_big");
    private static final ResourceLocation CHEST_SMALL = OneTwentyMod.id("chests/underwater_ruin_small");

    private static final String[] WARM = names("warm_", 1, 2, 3, 4, 5, 6, 7, 8);
    private static final String[] BRICK = names("brick_", 1, 2, 3, 4, 5, 6, 7, 8);
    private static final String[] CRACKED = names("cracked_", 1, 2, 3, 4, 5, 6, 7, 8);
    private static final String[] MOSSY = names("mossy_", 1, 2, 3, 4, 5, 6, 7, 8);
    private static final String[] BIG_BRICK = names("big_brick_", 1, 2, 3, 8);
    private static final String[] BIG_MOSSY = names("big_mossy_", 1, 2, 3, 8);
    private static final String[] BIG_CRACKED = names("big_cracked_", 1, 2, 3, 8);
    private static final String[] BIG_WARM = names("big_warm_", 4, 5, 6, 7);

    private OceanRuinsGen() {
    }

    private static String[] names(String prefix, int... numbers) {
        String[] names = new String[numbers.length];
        for (int i = 0; i < numbers.length; i++) names[i] = "onetwenty:underwater_ruin/" + prefix + numbers[i];
        return names;
    }

    public static void generate(World world, IChunkGenerator generator, int chunkX, int chunkZ, StructureBoundingBox chunkBox) {
        if (!TerrainSampler.supports(generator)) return;
        for (ChunkPos start : STARTS.startsNear(world, chunkX, chunkZ, REACH)) {
            for (Piece piece : STARTS.get(world, start, s -> assemble(world, generator, s))) {
                if (piece.box.intersectsWith(chunkBox)) piece.place(world, chunkBox);
            }
        }
    }

    // ---- Assembly (vanilla OceanRuinStructure and OceanRuinPieces#addPieces) ----

    private static List<Piece> assemble(World world, IChunkGenerator generator, ChunkPos start) {
        BiomeProvider biomes = world.getBiomeProvider();
        BlockPos center = new BlockPos((start.x << 4) + 7, 64, (start.z << 4) + 7);
        Biome biome = biomes.getBiome(center);
        if (!BiomeDictionary.hasType(biome, BiomeDictionary.Type.OCEAN)) return Collections.emptyList();
        boolean warm = !BiomeDictionary.hasType(biome, BiomeDictionary.Type.COLD) && !BiomeDictionary.hasType(biome, BiomeDictionary.Type.SNOWY)
                && nearHotLand(biomes, center);

        Random random = RuinStarts.featureRandom(world.getSeed(), start.x, start.z);
        BlockPos pos = new BlockPos(start.x << 4, 90, start.z << 4);
        Rotation rotation = Rotation.values()[random.nextInt(4)];
        List<Piece> pieces = new ArrayList<>();
        boolean large = random.nextFloat() <= LARGE_PROBABILITY;
        addPiece(pieces, pos, rotation, random, warm, large, large ? 0.9F : 0.8F);
        if (large && random.nextFloat() <= CLUSTER_PROBABILITY) addClusterRuins(pieces, random, rotation, pos, warm);
        for (Piece piece : pieces) piece.settle(world, generator);
        return pieces;
    }

    private static boolean nearHotLand(BiomeProvider biomes, BlockPos center) {
        for (int radius = 64; radius <= 128; radius += 64) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) continue;
                    if (BiomeDictionary.hasType(biomes.getBiome(center.add(dx * radius, 0, dz * radius)), BiomeDictionary.Type.HOT)) return true;
                }
            }
        }
        return false;
    }

    private static void addClusterRuins(List<Piece> pieces, Random random, Rotation rotation, BlockPos pos, boolean warm) {
        BlockPos start = new BlockPos(pos.getX(), 90, pos.getZ());
        BlockPos corner = RuinTemplate.transform(new BlockPos(15, 0, 15), rotation).add(start);
        StructureBoundingBox main = box(start, corner);
        BlockPos min = new BlockPos(Math.min(start.getX(), corner.getX()), start.getY(), Math.min(start.getZ(), corner.getZ()));
        List<BlockPos> positions = allPositions(random, min);
        int count = MathHelper.getInt(random, 4, 8);
        for (int i = 0; i < count; i++) {
            if (positions.isEmpty()) continue;
            BlockPos p = positions.remove(random.nextInt(positions.size()));
            Rotation r = Rotation.values()[random.nextInt(4)];
            BlockPos c = RuinTemplate.transform(new BlockPos(5, 0, 6), r).add(p);
            if (!box(p, c).intersectsWith(main)) addPiece(pieces, p, r, random, warm, false, 0.8F);
        }
    }

    private static StructureBoundingBox box(BlockPos a, BlockPos b) {
        return new StructureBoundingBox(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()),
                Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
    }

    private static List<BlockPos> allPositions(Random random, BlockPos pos) {
        List<BlockPos> list = new ArrayList<>();
        list.add(pos.add(-16 + MathHelper.getInt(random, 1, 8), 0, 16 + MathHelper.getInt(random, 1, 7)));
        list.add(pos.add(-16 + MathHelper.getInt(random, 1, 8), 0, MathHelper.getInt(random, 1, 7)));
        list.add(pos.add(-16 + MathHelper.getInt(random, 1, 8), 0, -16 + MathHelper.getInt(random, 4, 8)));
        list.add(pos.add(MathHelper.getInt(random, 1, 7), 0, 16 + MathHelper.getInt(random, 1, 7)));
        list.add(pos.add(MathHelper.getInt(random, 1, 7), 0, -16 + MathHelper.getInt(random, 4, 6)));
        list.add(pos.add(16 + MathHelper.getInt(random, 1, 7), 0, 16 + MathHelper.getInt(random, 3, 8)));
        list.add(pos.add(16 + MathHelper.getInt(random, 1, 7), 0, MathHelper.getInt(random, 1, 7)));
        list.add(pos.add(16 + MathHelper.getInt(random, 1, 7), 0, -16 + MathHelper.getInt(random, 4, 8)));
        return list;
    }

    private static void addPiece(List<Piece> pieces, BlockPos pos, Rotation rotation, Random random, boolean warm, boolean large, float integrity) {
        if (warm) {
            String[] set = large ? BIG_WARM : WARM;
            pieces.add(new Piece(set[random.nextInt(set.length)], pos, rotation, integrity, true, large));
        } else {
            String[] bricks = large ? BIG_BRICK : BRICK;
            String[] cracked = large ? BIG_CRACKED : CRACKED;
            String[] mossy = large ? BIG_MOSSY : MOSSY;
            int i = random.nextInt(bricks.length);
            pieces.add(new Piece(bricks[i], pos, rotation, integrity, false, large));
            pieces.add(new Piece(cracked[i], pos, rotation, 0.7F, false, large));
            pieces.add(new Piece(mossy[i], pos, rotation, 0.5F, false, large));
        }
    }

    // ---- Pieces (vanilla OceanRuinPieces.OceanRuinPiece) ----

    private static final class Piece {
        final RuinTemplate template;
        final Rotation rotation;
        final float integrity;
        final boolean warm, large;
        BlockPos pos;
        StructureBoundingBox box;
        private Set<BlockPos> suspicious;

        Piece(String location, BlockPos pos, Rotation rotation, float integrity, boolean warm, boolean large) {
            this.template = RuinTemplate.get(location);
            this.pos = pos;
            this.rotation = rotation;
            this.integrity = integrity;
            this.warm = warm;
            this.large = large;
            this.box = this.template.box(pos, rotation);
        }

        /** Vanilla postProcess: drop the piece on the ocean floor, lower if most of it would hang over a dip. */
        void settle(World world, IChunkGenerator generator) {
            int x = this.pos.getX(), z = this.pos.getZ();
            int y = TerrainSampler.floor(world, generator, x, z);
            BlockPos corner = RuinTemplate.transform(new BlockPos(this.template.sizeX - 1, 0, this.template.sizeZ - 1), this.rotation).add(x, y, z);
            int start = y - 1;
            int lowest = 512;
            int below = 0;
            for (int cx = Math.min(x, corner.getX()); cx <= Math.max(x, corner.getX()); cx++) {
                for (int cz = Math.min(z, corner.getZ()); cz <= Math.max(z, corner.getZ()); cz++) {
                    int h = Math.min(start, TerrainSampler.floor(world, generator, cx, cz) - 1);
                    lowest = Math.min(lowest, h);
                    if (h < start - 2) below++;
                }
            }
            if (start - lowest > 2 && below > Math.abs(x - corner.getX()) - 2) y = lowest + 1;
            this.pos = new BlockPos(x, y, z);
            this.box = this.template.box(this.pos, this.rotation);
        }

        private boolean survives(BlockPos pos) {
            return new Random(MathHelper.getPositionRandom(pos)).nextFloat() <= this.integrity;
        }

        /** The capped archaeology processor: 5 of the sand (warm) or gravel (cold) blocks become suspicious. */
        private Set<BlockPos> suspicious(long seed) {
            if (this.suspicious == null) {
                Block match = this.warm ? Blocks.SAND : Blocks.GRAVEL;
                List<BlockPos> candidates = new ArrayList<>();
                for (int i = 0; i < this.template.blockCount(); i++) {
                    BlockPos world = RuinTemplate.transform(this.template.localPos(i), this.rotation).add(this.pos);
                    if (this.template.state(i, this.rotation).getBlock() == match && survives(world)) candidates.add(world);
                }
                Collections.shuffle(candidates, new Random(seed ^ this.pos.toLong() ^ this.template.location.hashCode()));
                this.suspicious = new HashSet<>(candidates.subList(0, Math.min(5, candidates.size())));
            }
            return this.suspicious;
        }

        void place(World world, StructureBoundingBox chunkBox) {
            Set<BlockPos> suspicious = suspicious(world.getSeed());
            for (int i = 0; i < this.template.blockCount(); i++) {
                BlockPos pos = RuinTemplate.transform(this.template.localPos(i), this.rotation).add(this.pos);
                if (!chunkBox.isVecInside(pos) || pos.getY() < 1 || pos.getY() > 255 || !survives(pos)) continue;
                if (suspicious.contains(pos)) {
                    ArchaeologyWorldGen.place(world, pos, this.warm ? ModBlocks.SUSPICIOUS_SAND : ModBlocks.SUSPICIOUS_GRAVEL,
                            this.warm ? ArchaeologyWorldGen.OCEAN_RUIN_WARM : ArchaeologyWorldGen.OCEAN_RUIN_COLD);
                } else {
                    IBlockState state = this.template.state(i, this.rotation);
                    world.setBlockState(pos, state, 2);
                }
            }
            for (RuinTemplate.Marker marker : this.template.markers()) {
                BlockPos pos = RuinTemplate.transform(marker.pos, this.rotation).add(this.pos);
                if (!chunkBox.isVecInside(pos)) continue;
                if ("chest".equals(marker.name)) {
                    world.setBlockState(pos, Blocks.CHEST.getDefaultState(), 2);
                    TileEntity te = world.getTileEntity(pos);
                    if (te instanceof TileEntityChest) {
                        ((TileEntityChest) te).setLootTable(this.large ? CHEST_BIG : CHEST_SMALL, MathHelper.getPositionRandom(pos) ^ world.getSeed());
                    }
                } else if ("drowned".equals(marker.name)) {
                    world.setBlockState(pos, pos.getY() > world.getSeaLevel() ? Blocks.AIR.getDefaultState() : Blocks.WATER.getDefaultState(), 2);
                }
            }
        }
    }
}
