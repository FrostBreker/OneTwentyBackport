package fr.frostbreker.onetwenty.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntitySuspicious;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.worldgen.ruins.OceanRuinsGen;
import fr.frostbreker.onetwenty.worldgen.ruins.TrailRuinsGen;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenDesertWells;
import net.minecraft.world.gen.structure.MapGenStructureData;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.fml.common.IWorldGenerator;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

/**
 * 1.20 archaeology for 1.12.2, with the vanilla loot tables: suspicious sand in desert wells and in the 1.20 desert
 * pyramid cellar, the trail ruins ({@link TrailRuinsGen}) and the 1.13+ ocean ruins ({@link OceanRuinsGen}).
 */
public class ArchaeologyWorldGen implements IWorldGenerator {
    public static final ResourceLocation DESERT_PYRAMID = table("desert_pyramid");
    public static final ResourceLocation DESERT_WELL = table("desert_well");
    public static final ResourceLocation TRAIL_RUINS_COMMON = table("trail_ruins_common");
    public static final ResourceLocation TRAIL_RUINS_RARE = table("trail_ruins_rare");
    public static final ResourceLocation OCEAN_RUIN_WARM = table("ocean_ruin_warm");
    public static final ResourceLocation OCEAN_RUIN_COLD = table("ocean_ruin_cold");

    private static ResourceLocation table(String name) {
        return OneTwentyMod.id("archaeology/" + name);
    }

    private static boolean enabled(World world) {
        return world.provider.getDimension() == 0 && BackportCapabilities.isFeatureEnabled("onetwenty:archaeology");
    }

    public static void place(World world, BlockPos pos, Block suspicious, ResourceLocation lootTable) {
        world.setBlockState(pos, suspicious.getDefaultState(), 2);
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntitySuspicious) {
            ((TileEntitySuspicious) te).setLootTable(lootTable, pos.toLong());
        }
    }

    // ---- Trail ruins and ocean ruins, from the vanilla templates ----

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (!enabled(world) || !world.getWorldInfo().isMapFeaturesEnabled()) return;
        int minX = chunkX * 16 + 8;
        int minZ = chunkZ * 16 + 8;
        // The same box the vanilla structures use when this chunk populates.
        StructureBoundingBox chunkBox = new StructureBoundingBox(minX, 0, minZ, minX + 15, 255, minZ + 15);
        TrailRuinsGen.generate(world, chunkGenerator, chunkX, chunkZ, chunkBox);
        OceanRuinsGen.generate(world, chunkGenerator, chunkX, chunkZ, chunkBox);
    }

    // ---- Desert well: vanilla chance and position, then two suspicious sand under the water ----

    @SubscribeEvent
    public void onDecorate(DecorateBiomeEvent.Decorate event) {
        if (event.getType() != DecorateBiomeEvent.Decorate.EventType.DESERT_WELL || event.getResult() == Event.Result.DENY) return;
        World world = event.getWorld();
        if (!enabled(world)) return;
        event.setResult(Event.Result.DENY);
        Random rand = event.getRand();
        if (rand.nextInt(1000) != 0) return;
        BlockPos base = new BlockPos(event.getChunkPos().getXStart(), 0, event.getChunkPos().getZStart());
        BlockPos pos = world.getHeight(base.add(rand.nextInt(16) + 8, 0, rand.nextInt(16) + 8)).up();
        if (new WorldGenDesertWells().generate(world, rand, pos)) {
            BlockPos center = pos;
            while (world.isAirBlock(center) && center.getY() > 2) center = center.down();
            if (world.getBlockState(center).getBlock() != Blocks.WATER) return;
            BlockPos[] spots = {center, center.east(), center.south(), center.west(), center.north()};
            place(world, spots[rand.nextInt(spots.length)].down(1), ModBlocks.SUSPICIOUS_SAND, DESERT_WELL);
            place(world, spots[rand.nextInt(spots.length)].down(2), ModBlocks.SUSPICIOUS_SAND, DESERT_WELL);
        }
    }

    // ---- Desert pyramid: the 1.20 cellar under the pyramid, then vanilla's choice of suspicious sand ----

    @SubscribeEvent
    public void onPopulate(PopulateChunkEvent.Post event) {
        World world = event.getWorld();
        if (!enabled(world)) return;
        int minX = event.getChunkX() * 16 + 8;
        int minZ = event.getChunkZ() * 16 + 8;
        // The same box the vanilla structures use when this chunk populates.
        StructureBoundingBox chunkBox = new StructureBoundingBox(minX, minZ, minX + 15, minZ + 15);
        MapGenStructureData data = (MapGenStructureData) world.getPerWorldStorage().getOrLoadData(MapGenStructureData.class, "Temple");
        if (data == null) return;
        NBTTagCompound features = data.getTagCompound();
        for (String key : features.getKeySet()) {
            NBTTagCompound start = features.getCompoundTag(key);
            NBTTagList children = start.getTagList("Children", 10);
            for (int i = 0; i < children.tagCount(); i++) {
                NBTTagCompound child = children.getCompoundTagAt(i);
                if (!"TeDP".equals(child.getString("id"))) continue;
                StructureBoundingBox pyramid = new StructureBoundingBox(child.getIntArray("BB"));
                if (!pyramid.intersectsWith(chunkBox)) continue;
                int o = child.getInteger("O");
                desertPyramid(world, new PyramidCellar(pyramid, o < 0 ? EnumFacing.NORTH : EnumFacing.byHorizontalIndex(o)), chunkBox, event.getRand());
            }
        }
    }

    /** Vanilla 1.20 DesertPyramidStructure#afterPlace, seeded by the pyramid so every chunk agrees. */
    private static void desertPyramid(World world, PyramidCellar cellar, StructureBoundingBox chunkBox, Random random) {
        cellar.addComponentParts(world, random, chunkBox);
        BlockPos roof = cellar.getRoofPos();
        if (chunkBox.isVecInside(roof)) place(world, roof, ModBlocks.SUSPICIOUS_SAND, DESERT_PYRAMID);
        List<BlockPos> positions = new ArrayList<>(new TreeSet<>(cellar.getSandPositions()));
        StructureBoundingBox box = cellar.getBoundingBox();
        Random selection = new Random(world.getSeed() ^ new BlockPos((box.minX + box.maxX) / 2, (box.minY + box.maxY) / 2, (box.minZ + box.maxZ) / 2).toLong());
        Collections.shuffle(positions, selection);
        int count = Math.min(positions.size(), 5 + selection.nextInt(3));
        for (BlockPos pos : positions) {
            boolean suspicious = count-- > 0;
            if (!chunkBox.isVecInside(pos)) continue;
            if (suspicious) {
                place(world, pos, ModBlocks.SUSPICIOUS_SAND, DESERT_PYRAMID);
            } else {
                world.setBlockState(pos, Blocks.SAND.getDefaultState(), 2);
            }
        }
    }
}
