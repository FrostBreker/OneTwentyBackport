package fr.frostbreker.onetwenty.worldgen.ruins;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.gen.structure.StructureBoundingBox;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * A 1.20 structure template baked for 1.12.2 by the build tooling: the palette already uses 1.12 block names,
 * jigsaw blocks are replaced by their final state and kept aside as {@link Jigsaw} connectors, and structure block
 * data markers are kept as {@link Marker}s. Rotation follows vanilla (pivot at the template origin, no mirror).
 */
public final class RuinTemplate {
    private static final Map<String, RuinTemplate> CACHE = new HashMap<>();

    public final String location;
    public final int sizeX, sizeY, sizeZ;
    private final BlockPos[] positions;
    private final IBlockState[] states;
    private final List<Jigsaw> jigsaws = new ArrayList<>();
    private final List<Marker> markers = new ArrayList<>();

    /** @param location for example {@code onetwenty:trail_ruins/tower/tower_1} */
    public static synchronized RuinTemplate get(String location) {
        return CACHE.computeIfAbsent(location, RuinTemplate::load);
    }

    private static RuinTemplate load(String location) {
        String[] parts = location.split(":", 2);
        String path = "/assets/" + parts[0] + "/structures/" + parts[1] + ".nbt";
        try (InputStream in = RuinTemplate.class.getResourceAsStream(path)) {
            if (in == null) throw new IllegalStateException("Missing structure template " + path);
            return new RuinTemplate(location, CompressedStreamTools.readCompressed(in));
        } catch (IOException e) {
            throw new IllegalStateException("Unreadable structure template " + path, e);
        }
    }

    private RuinTemplate(String location, NBTTagCompound tag) {
        this.location = location;
        NBTTagList size = tag.getTagList("size", 3);
        this.sizeX = size.getIntAt(0);
        this.sizeY = size.getIntAt(1);
        this.sizeZ = size.getIntAt(2);
        NBTTagList palette = tag.getTagList("palette", 10);
        IBlockState[] paletteStates = new IBlockState[palette.tagCount()];
        for (int i = 0; i < paletteStates.length; i++) {
            paletteStates[i] = NBTUtil.readBlockState(palette.getCompoundTagAt(i));
        }
        NBTTagList blocks = tag.getTagList("blocks", 10);
        this.positions = new BlockPos[blocks.tagCount()];
        this.states = new IBlockState[blocks.tagCount()];
        for (int i = 0; i < blocks.tagCount(); i++) {
            NBTTagCompound block = blocks.getCompoundTagAt(i);
            this.positions[i] = pos(block.getTagList("pos", 3));
            this.states[i] = paletteStates[block.getInteger("state")];
        }
        NBTTagList jigsawList = tag.getTagList("jigsaws", 10);
        for (int i = 0; i < jigsawList.tagCount(); i++) {
            NBTTagCompound j = jigsawList.getCompoundTagAt(i);
            EnumFacing front = EnumFacing.byName(j.getString("front"));
            String joint = j.getString("joint");
            boolean rollable = joint.isEmpty() ? front.getAxis().isVertical() : "rollable".equals(joint);
            this.jigsaws.add(new Jigsaw(pos(j.getTagList("pos", 3)), front, EnumFacing.byName(j.getString("top")),
                    j.getString("name"), j.getString("target"), j.getString("pool"), rollable));
        }
        NBTTagList markerList = tag.getTagList("markers", 10);
        for (int i = 0; i < markerList.tagCount(); i++) {
            NBTTagCompound m = markerList.getCompoundTagAt(i);
            this.markers.add(new Marker(pos(m.getTagList("pos", 3)), m.getString("marker")));
        }
    }

    private static BlockPos pos(NBTTagList list) {
        return new BlockPos(list.getIntAt(0), list.getIntAt(1), list.getIntAt(2));
    }

    public int blockCount() {
        return this.positions.length;
    }

    public BlockPos localPos(int index) {
        return this.positions[index];
    }

    public IBlockState state(int index, Rotation rotation) {
        return this.states[index].withRotation(rotation);
    }

    /** Vanilla StructureTemplate#transform with the pivot at the origin and no mirror. */
    public static BlockPos transform(BlockPos local, Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_90: return new BlockPos(-local.getZ(), local.getY(), local.getX());
            case CLOCKWISE_180: return new BlockPos(-local.getX(), local.getY(), -local.getZ());
            case COUNTERCLOCKWISE_90: return new BlockPos(local.getZ(), local.getY(), -local.getX());
            default: return local;
        }
    }

    public StructureBoundingBox box(BlockPos origin, Rotation rotation) {
        BlockPos a = transform(BlockPos.ORIGIN, rotation).add(origin);
        BlockPos b = transform(new BlockPos(this.sizeX - 1, this.sizeY - 1, this.sizeZ - 1), rotation).add(origin);
        return new StructureBoundingBox(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()),
                Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
    }

    /** Vanilla getShuffledJigsawBlocks: the connectors placed at origin with rotation, shuffled. */
    public List<Jigsaw> shuffledJigsaws(BlockPos origin, Rotation rotation, Random random) {
        List<Jigsaw> list = new ArrayList<>(this.jigsaws.size());
        for (Jigsaw j : this.jigsaws) {
            list.add(new Jigsaw(transform(j.pos, rotation).add(origin), rotation.rotate(j.front), rotation.rotate(j.top),
                    j.name, j.target, j.pool, j.rollable));
        }
        Collections.shuffle(list, random);
        return list;
    }

    public List<Marker> markers() {
        return this.markers;
    }

    public static final class Jigsaw {
        public final BlockPos pos;
        public final EnumFacing front, top;
        public final String name, target, pool;
        public final boolean rollable;

        Jigsaw(BlockPos pos, EnumFacing front, EnumFacing top, String name, String target, String pool, boolean rollable) {
            this.pos = pos;
            this.front = front;
            this.top = top;
            this.name = name;
            this.target = target;
            this.pool = pool;
            this.rollable = rollable;
        }

        /** Vanilla JigsawBlock#canAttach. */
        public boolean canAttach(Jigsaw other) {
            return this.front == other.front.getOpposite() && (this.rollable || this.top == other.top) && this.target.equals(other.name);
        }
    }

    public static final class Marker {
        public final BlockPos pos;
        public final String name;

        Marker(BlockPos pos, String name) {
            this.pos = pos;
            this.name = name;
        }
    }
}
