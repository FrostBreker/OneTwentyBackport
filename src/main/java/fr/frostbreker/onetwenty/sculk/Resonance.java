package fr.frostbreker.onetwenty.sculk;

import fr.frostbreker.frostbackport.gameevent.WildGameEvent;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;

/** A block of amethyst beside a sculk sensor repeats the vibration that the sensor heard, with the same frequency. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class Resonance {
    /** The semitones of the sound for each frequency. */
    private static final int[] TONES = {0, 0, 2, 4, 6, 7, 9, 10, 12, 14, 15, 18, 19, 21, 22, 24};
    private static final WildGameEvent[] EVENTS = new WildGameEvent[TONES.length];
    private static final WildGameEvent MOUNT = new WildGameEvent(new ResourceLocation("minecraft", "entity_mount"), 16, 6);
    private static final WildGameEvent DISMOUNT = new WildGameEvent(new ResourceLocation("minecraft", "entity_dismount"), 16, 5);
    private static final ResourceLocation SENSOR = new ResourceLocation(WildUpdateSculk.MOD_ID, "sculk_sensor");
    @Nullable
    private static BlockPos lastSensor;
    private static long lastTime;

    static {
        for (int i = 1; i < EVENTS.length; i++) {
            EVENTS[i] = new WildGameEvent(new ResourceLocation("minecraft", "resonate_" + i), 16, i);
        }
    }

    private Resonance() {
    }

    /** A sensor at this place heard a vibration. */
    static void resonate(WorldServer world, BlockPos sensor, int frequency, @Nullable Entity cause) {
        if (frequency <= 0 || frequency >= EVENTS.length) {
            return;
        }
        for (EnumFacing side : EnumFacing.values()) {
            BlockPos pos = sensor.offset(side);
            IBlockState state = world.getBlockState(pos);
            ResourceLocation id = state.getBlock().getRegistryName();
            if (id != null && id.getPath().equals("amethyst_block")) {
                WildUpdateSculk.post(world, EVENTS[frequency], pos, cause, state);
                world.playSound(null, pos, ModSounds.AMETHYST_BLOCK_RESONATE, SoundCategory.BLOCKS, 1.0F, (float) Math.pow(2.0D, (TONES[frequency] - 12) / 12.0D));
            }
        }
    }

    /** The sensor of the Wild Update mod tells its neighbours that it is active. */
    @SubscribeEvent
    public static void onNotify(BlockEvent.NeighborNotifyEvent event) {
        World world = event.getWorld();
        BlockPos pos = event.getPos();
        if (world.isRemote || !SENSOR.equals(event.getState().getBlock().getRegistryName()) || !isActive(event.getState())
                || pos.equals(lastSensor) && world.getTotalWorldTime() == lastTime) {
            return;
        }
        lastSensor = pos.toImmutable();
        lastTime = world.getTotalWorldTime();
        TileEntity tile = world.getTileEntity(pos);
        if (tile != null) {
            resonate((WorldServer) world, pos, tile.writeToNBT(new NBTTagCompound()).getInteger("Freq"), null);
        }
    }

    private static boolean isActive(IBlockState state) {
        for (IProperty<?> property : state.getPropertyKeys()) {
            Comparable<?> value = state.getValue(property);
            if (property.getName().equals("sculk_sensor_phase") && value instanceof IStringSerializable) {
                return ((IStringSerializable) value).getName().equals("active");
            }
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMount(EntityMountEvent event) {
        Entity vehicle = event.getEntityBeingMounted();
        if (vehicle != null && vehicle.world instanceof WorldServer) {
            WildUpdateSculk.post((WorldServer) vehicle.world, event.isMounting() ? MOUNT : DISMOUNT, new BlockPos(vehicle), event.getEntityMounting(), null);
        }
    }
}
