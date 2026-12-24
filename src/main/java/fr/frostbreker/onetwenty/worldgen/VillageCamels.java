package fr.frostbreker.onetwenty.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.EntityCamel;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.MapGenStructureData;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** One camel stands in each village of the desert. It never spawns anywhere else. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class VillageCamels {
    private static final int DESERT = 1;

    private VillageCamels() {
    }

    @SubscribeEvent
    public static void onPopulate(PopulateChunkEvent.Post event) {
        World world = event.getWorld();
        MapGenStructureData data = world.isRemote || world.provider.getDimension() != 0 || !BackportCapabilities.isFeatureEnabled("onetwenty:camel") ? null
                : (MapGenStructureData) world.getPerWorldStorage().getOrLoadData(MapGenStructureData.class, "Village");
        String key = MapGenStructureData.formatChunkCoords(event.getChunkX(), event.getChunkZ());
        if (data == null || !data.getTagCompound().hasKey(key, 10)) {
            return;
        }
        NBTTagCompound village = data.getTagCompound().getCompoundTag(key);
        NBTTagList pieces = village.getTagList("Children", 10);
        // The well comes first, in the middle of the village. A start without enough houses is not a village.
        NBTTagCompound well = pieces.getCompoundTagAt(0);
        if (!village.getBoolean("Valid") || well.getByte("Type") != DESERT || well.getBoolean("Zombie")) {
            return;
        }
        StructureBoundingBox box = new StructureBoundingBox(well.getIntArray("BB"));
        BlockPos pos = world.getTopSolidOrLiquidBlock(new BlockPos(box.maxX + 2, 0, box.maxZ + 2));
        EntityCamel camel = new EntityCamel(world);
        camel.setLocationAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, event.getRand().nextFloat() * 360.0F, 0.0F);
        camel.onInitialSpawn(world.getDifficultyForLocation(pos), null);
        camel.enablePersistence();
        world.spawnEntity(camel);
    }
}
