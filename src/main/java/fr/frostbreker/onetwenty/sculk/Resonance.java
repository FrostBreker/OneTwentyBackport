package fr.frostbreker.onetwenty.sculk;

import fr.frostbreker.frostbackport.gameevent.WildGameEvent;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.state.Property;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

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
    public static void resonate(ServerWorld world, BlockPos sensor, int frequency, @Nullable Entity cause) {
        if (frequency <= 0 || frequency >= EVENTS.length) {
            return;
        }
        for (Direction side : Direction.values()) {
            BlockPos pos = sensor.relative(side);
            BlockState state = world.getBlockState(pos);
            ResourceLocation id = state.getBlock().getRegistryName();
            if (id != null && id.getPath().equals("amethyst_block")) {
                WildUpdateSculk.post(world, EVENTS[frequency], pos, cause, state);
                world.playSound(null, pos, ModSounds.AMETHYST_BLOCK_RESONATE.get(), SoundCategory.BLOCKS, 1.0F, (float) Math.pow(2.0D, (TONES[frequency] - 12) / 12.0D));
            }
        }
    }

    /** The sensor of the Wild Update mod tells its neighbours that it is active. */
    @SubscribeEvent
    public static void onNotify(BlockEvent.NeighborNotifyEvent event) {
        IWorld world = event.getWorld();
        BlockPos pos = event.getPos();
        if (world.isClientSide() || !SENSOR.equals(event.getState().getBlock().getRegistryName()) || !isActive(event.getState())
                || pos.equals(lastSensor) && ((World) world).getGameTime() == lastTime) {
            return;
        }
        lastSensor = pos.immutable();
        lastTime = ((World) world).getGameTime();
        TileEntity tile = world.getBlockEntity(pos);
        if (tile != null) {
            resonate((ServerWorld) world, pos, tile.save(new CompoundNBT()).getInt("last_vibration_frequency"), null);
        }
    }

    private static boolean isActive(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            Comparable<?> value = state.getValue(property);
            if (property.getName().equals("sculk_sensor_phase") && value instanceof IStringSerializable) {
                return ((IStringSerializable) value).getSerializedName().equals("active");
            }
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMount(EntityMountEvent event) {
        Entity vehicle = event.getEntityBeingMounted();
        // Riders also come with a chunk that is still being made or loaded: asking the world for a block there would freeze the game.
        if (vehicle != null && vehicle.level instanceof ServerWorld && vehicle.isAddedToWorld()) {
            WildUpdateSculk.post((ServerWorld) vehicle.level, event.isMounting() ? MOUNT : DISMOUNT, vehicle.blockPosition(), event.getEntityMounting(), null);
        }
    }
}
