package fr.frostbreker.onetwenty.worldgen.ruins;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.worldgen.ArchaeologyWorldGen;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * The 1.20 trail ruins for 1.12.2: the vanilla templates and template pools, assembled with the vanilla jigsaw
 * algorithm (rigid pieces only, which is all the trail ruins use) and the vanilla structure set placement. The
 * ruins are not buried (no terrain adaptation in 1.12), and mud is replaced by the brick family.
 */
public final class TrailRuinsGen {
    private static final RuinStarts<Piece> STARTS = new RuinStarts<>(34, 8, 83469867);
    private static final String START_POOL = "onetwenty:trail_ruins/tower";
    private static final int MAX_DEPTH = 7;
    private static final int MAX_DISTANCE = 80;
    /** How far (in chunks) a piece can be from its start chunk. */
    private static final int REACH = 7;

    /** 1.12 counterparts of the 1.20 trail ruins biomes. */
    public static final Set<Biome> BIOMES = ImmutableSet.of(Biomes.TAIGA, Biomes.COLD_TAIGA, Biomes.REDWOOD_TAIGA,
            Biomes.MUTATED_REDWOOD_TAIGA, Biomes.MUTATED_BIRCH_FOREST, Biomes.JUNGLE);

    private static Map<String, Pool> pools;

    private TrailRuinsGen() {
    }

    public static void generate(World world, IChunkGenerator generator, int chunkX, int chunkZ, StructureBoundingBox chunkBox) {
        if (!TerrainSampler.supports(generator)) return;
        for (ChunkPos start : STARTS.startsNear(world, chunkX, chunkZ, REACH)) {
            for (Piece piece : STARTS.get(world, start, s -> assemble(world, generator, s))) {
                if (piece.box.intersectsWith(chunkBox)) piece.place(world, chunkBox);
            }
        }
    }

    // ---- Assembly (vanilla JigsawPlacement#addPieces, rigid projection) ----

    private static List<Piece> assemble(World world, IChunkGenerator generator, ChunkPos start) {
        Random random = RuinStarts.featureRandom(world.getSeed(), start.x, start.z);
        Rotation rotation = Rotation.values()[random.nextInt(4)];
        Pool startPool = pools().get(START_POOL);
        Element element = startPool.random(random);
        Piece root = new Piece(element, new BlockPos(start.x << 4, -15, start.z << 4), rotation);
        int centerX = (root.box.maxX + root.box.minX) / 2;
        int centerZ = (root.box.maxZ + root.box.minZ) / 2;
        // 1.12 biomes have no height, so the biome check can come before the terrain sampling.
        if (!BIOMES.contains(world.getBiomeProvider().getBiome(new BlockPos(centerX, 64, centerZ)))) return Collections.emptyList();
        int y = -15 + TerrainSampler.surface(world, generator, centerX, centerZ);
        root.move(y - (root.box.minY + 1));

        List<Piece> pieces = new ArrayList<>();
        pieces.add(root);
        Space outer = new Space(new StructureBoundingBox(centerX - MAX_DISTANCE, y - MAX_DISTANCE, centerZ - MAX_DISTANCE,
                centerX + MAX_DISTANCE, y + MAX_DISTANCE, centerZ + MAX_DISTANCE));
        outer.occupied.add(root.box);
        Deque<Object[]> placing = new ArrayDeque<>();
        placing.add(new Object[]{root, outer, 0});
        while (!placing.isEmpty()) {
            Object[] state = placing.removeFirst();
            tryPlacingChildren((Piece) state[0], (Space) state[1], (Integer) state[2], random, pieces, placing);
        }
        return pieces;
    }

    private static void tryPlacingChildren(Piece piece, Space outer, int depth, Random random, List<Piece> pieces, Deque<Object[]> placing) {
        StructureBoundingBox box = piece.box;
        int minY = box.minY;
        Space inner = null;
        jigsaws:
        for (RuinTemplate.Jigsaw jigsaw : piece.template.shuffledJigsaws(piece.pos, piece.rotation, random)) {
            EnumFacing front = jigsaw.front;
            BlockPos target = jigsaw.pos.offset(front);
            int jigsawY = jigsaw.pos.getY() - minY;
            Pool pool = pools().get(jigsaw.pool);
            if (pool == null) continue;
            Pool fallback = pools().get(pool.fallback);
            Space space;
            if (box.isVecInside(target)) {
                if (inner == null) inner = new Space(box);
                space = inner;
            } else {
                space = outer;
            }
            List<Element> candidates = new ArrayList<>();
            if (depth != MAX_DEPTH) candidates.addAll(pool.shuffled(random));
            if (fallback != null) candidates.addAll(fallback.shuffled(random));
            for (Element candidate : candidates) {
                RuinTemplate template = RuinTemplate.get(candidate.location);
                List<Rotation> rotations = new ArrayList<>(Arrays.asList(Rotation.values()));
                Collections.shuffle(rotations, random);
                for (Rotation rotation : rotations) {
                    for (RuinTemplate.Jigsaw other : template.shuffledJigsaws(BlockPos.ORIGIN, rotation, random)) {
                        if (!jigsaw.canAttach(other)) continue;
                        BlockPos offset = target.subtract(other.pos);
                        StructureBoundingBox childBox = template.box(offset, rotation);
                        int delta = jigsawY - other.pos.getY() + front.getYOffset();
                        int dy = minY + delta - childBox.minY;
                        childBox.offset(0, dy, 0);
                        if (!space.fits(childBox)) continue;
                        space.occupied.add(childBox);
                        Piece child = new Piece(candidate, offset.up(dy), rotation);
                        pieces.add(child);
                        if (depth + 1 <= MAX_DEPTH) placing.addLast(new Object[]{child, space, depth + 1});
                        continue jigsaws;
                    }
                }
            }
        }
    }

    /** The free space a piece may grow into: a container minus the boxes already used. */
    private static final class Space {
        final StructureBoundingBox container;
        final List<StructureBoundingBox> occupied = new ArrayList<>();

        Space(StructureBoundingBox container) {
            this.container = container;
        }

        boolean fits(StructureBoundingBox box) {
            if (box.minX < container.minX || box.minY < container.minY || box.minZ < container.minZ
                    || box.maxX > container.maxX || box.maxY > container.maxY || box.maxZ > container.maxZ) return false;
            for (StructureBoundingBox used : occupied) {
                if (used.intersectsWith(box)) return false;
            }
            return true;
        }
    }

    // ---- Pieces and their processors ----

    private static final class Piece {
        final RuinTemplate template;
        final String processors;
        final Rotation rotation;
        BlockPos pos;
        StructureBoundingBox box;
        private Map<BlockPos, ResourceLocation> suspicious;

        Piece(Element element, BlockPos pos, Rotation rotation) {
            this.template = RuinTemplate.get(element.location);
            this.processors = element.processors;
            this.rotation = rotation;
            this.pos = pos;
            this.box = this.template.box(pos, rotation);
        }

        void move(int dy) {
            this.pos = this.pos.up(dy);
            this.box.offset(0, dy, 0);
        }

        /** The vanilla rule processor: gravel turns to dirt (20 %) or coarse dirt (10 %), seeded by the position. */
        IBlockState rule(IBlockState state, BlockPos pos) {
            if (state.getBlock() != Blocks.GRAVEL || "tower_top_archaeology".equals(this.processors)) return state;
            Random random = new Random(MathHelper.getPositionRandom(pos));
            if (random.nextFloat() < 0.2F) return Blocks.DIRT.getDefaultState();
            if (random.nextFloat() < 0.1F) return Blocks.DIRT.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.COARSE_DIRT);
            return state;
        }

        /** The capped processors: a few of the remaining gravel blocks become suspicious gravel. */
        private Map<BlockPos, ResourceLocation> suspicious(long seed) {
            if (this.suspicious == null) {
                List<BlockPos> gravel = new ArrayList<>();
                for (int i = 0; i < this.template.blockCount(); i++) {
                    BlockPos world = RuinTemplate.transform(this.template.localPos(i), this.rotation).add(this.pos);
                    if (rule(this.template.state(i, this.rotation), world).getBlock() == Blocks.GRAVEL) gravel.add(world);
                }
                Collections.shuffle(gravel, new Random(seed ^ this.pos.toLong()));
                int common = "houses_archaeology".equals(this.processors) ? 6 : 2;
                int rare = "houses_archaeology".equals(this.processors) ? 3 : 0;
                this.suspicious = new HashMap<>();
                for (int i = 0; i < gravel.size() && i < common + rare; i++) {
                    this.suspicious.put(gravel.get(i), i < common ? ArchaeologyWorldGen.TRAIL_RUINS_COMMON : ArchaeologyWorldGen.TRAIL_RUINS_RARE);
                }
            }
            return this.suspicious;
        }

        void place(World world, StructureBoundingBox chunkBox) {
            Map<BlockPos, ResourceLocation> suspicious = suspicious(world.getSeed());
            for (int i = 0; i < this.template.blockCount(); i++) {
                BlockPos pos = RuinTemplate.transform(this.template.localPos(i), this.rotation).add(this.pos);
                if (!chunkBox.isVecInside(pos) || pos.getY() < 1 || pos.getY() > 255) continue;
                ResourceLocation table = suspicious.get(pos);
                if (table != null) {
                    ArchaeologyWorldGen.place(world, pos, ModBlocks.SUSPICIOUS_GRAVEL, table);
                } else {
                    world.setBlockState(pos, rule(this.template.state(i, this.rotation), pos), 2);
                }
            }
        }
    }

    // ---- Template pools (baked from the vanilla 1.20 pools) ----

    private static final class Element {
        final String location, processors;
        final int weight;

        Element(String location, String processors, int weight) {
            this.location = location;
            this.processors = processors;
            this.weight = weight;
        }
    }

    private static final class Pool {
        final String fallback;
        final List<Element> raw = new ArrayList<>();

        Pool(String fallback) {
            this.fallback = fallback;
        }

        Element random(Random random) {
            return this.raw.get(random.nextInt(this.raw.size()));
        }

        List<Element> shuffled(Random random) {
            List<Element> list = new ArrayList<>(this.raw);
            Collections.shuffle(list, random);
            return list;
        }
    }

    private static synchronized Map<String, Pool> pools() {
        if (pools == null) {
            Map<String, Pool> map = new HashMap<>();
            try (InputStream in = TrailRuinsGen.class.getResourceAsStream("/assets/onetwenty/structures/trail_ruins/pools.json")) {
                JsonObject root = new JsonParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                    JsonObject json = entry.getValue().getAsJsonObject();
                    Pool pool = new Pool(json.get("fallback").getAsString());
                    for (JsonElement e : json.getAsJsonArray("elements")) {
                        JsonObject el = e.getAsJsonObject();
                        Element element = new Element(el.get("location").getAsString(), el.get("processors").getAsString(), el.get("weight").getAsInt());
                        for (int i = 0; i < element.weight; i++) pool.raw.add(element);
                    }
                    map.put(entry.getKey(), pool);
                }
            } catch (IOException | RuntimeException e) {
                throw new IllegalStateException("Unreadable trail ruins pools", e);
            }
            pools = map;
        }
        return pools;
    }
}
