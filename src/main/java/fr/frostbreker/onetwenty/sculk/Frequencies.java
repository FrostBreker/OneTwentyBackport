package fr.frostbreker.onetwenty.sculk;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSounds;
import fr.frostbreker.onetwenty.mixin.SculkSensorBlockAccessor;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * 1.20 grouped the vibrations again, so that each of the 15 frequencies has one meaning. A block of amethyst beside a
 * sculk sensor repeats the vibration that the sensor heard, with the same frequency.
 */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class Frequencies {
    private static final DeferredRegister<GameEvent> EVENTS = DeferredRegister.create(Registry.GAME_EVENT_REGISTRY, OneTwentyMod.MOD_ID);
    private static final RegistryObject<GameEvent> ENTITY_MOUNT = EVENTS.register("entity_mount", () -> new GameEvent("entity_mount", 16));
    private static final RegistryObject<GameEvent> ENTITY_DISMOUNT = EVENTS.register("entity_dismount", () -> new GameEvent("entity_dismount", 16));
    private static final List<RegistryObject<GameEvent>> RESONATE = new ArrayList<>();
    /** The semitones of the sound for each frequency. */
    private static final int[] TONES = {0, 0, 2, 4, 6, 7, 9, 10, 12, 14, 15, 18, 19, 21, 22, 24};

    static {
        for (int i = 1; i < TONES.length; i++) {
            String name = "resonate_" + i;
            RESONATE.add(EVENTS.register(name, () -> new GameEvent(name, 16)));
        }
    }

    private Frequencies() {
    }

    public static void register(IEventBus bus) {
        EVENTS.register(bus);
    }

    /** Replaces the frequencies of the game, for every sensor. */
    public static void apply() {
        Object2IntMap<GameEvent> map = new Object2IntOpenHashMap<>(SculkSensorBlock.VIBRATION_STRENGTH_FOR_EVENT);
        set(map, 1, GameEvent.STEP, GameEvent.SWIM, GameEvent.FLAP, GameEvent.MINECART_MOVING);
        set(map, 2, GameEvent.PROJECTILE_LAND, GameEvent.HIT_GROUND, GameEvent.SPLASH);
        set(map, 3, GameEvent.PROJECTILE_SHOOT, GameEvent.FISHING_ROD_CAST, GameEvent.FISHING_ROD_REEL_IN);
        set(map, 4, GameEvent.RAVAGER_ROAR, GameEvent.WOLF_SHAKING, GameEvent.ELYTRA_FREE_FALL);
        set(map, 5, GameEvent.EQUIP);
        set(map, 6, GameEvent.MOB_INTERACT, GameEvent.SHEAR);
        set(map, 7, GameEvent.ENTITY_DAMAGED);
        set(map, 8, GameEvent.DRINKING_FINISH, GameEvent.EAT);
        set(map, 9, GameEvent.CONTAINER_CLOSE, GameEvent.BLOCK_CLOSE, GameEvent.BLOCK_UNSWITCH, GameEvent.BLOCK_UNPRESS, GameEvent.BLOCK_DETACH, GameEvent.PISTON_CONTRACT, GameEvent.SHULKER_CLOSE);
        set(map, 10, GameEvent.CONTAINER_OPEN, GameEvent.BLOCK_OPEN, GameEvent.BLOCK_SWITCH, GameEvent.BLOCK_PRESS, GameEvent.BLOCK_ATTACH, GameEvent.PRIME_FUSE, GameEvent.RING_BELL, GameEvent.PISTON_EXTEND, GameEvent.SHULKER_OPEN, GameEvent.DISPENSE_FAIL);
        set(map, 11, GameEvent.BLOCK_CHANGE);
        set(map, 12, GameEvent.BLOCK_DESTROY, GameEvent.FLUID_PICKUP);
        set(map, 13, GameEvent.BLOCK_PLACE, GameEvent.FLUID_PLACE);
        set(map, 14, GameEvent.ENTITY_PLACE, GameEvent.LIGHTNING_STRIKE);
        set(map, 15, GameEvent.ENTITY_KILLED, GameEvent.EXPLODE);
        set(map, 5, ENTITY_DISMOUNT.get());
        set(map, 6, ENTITY_MOUNT.get());
        for (int i = 0; i < RESONATE.size(); i++) {
            set(map, i + 1, RESONATE.get(i).get());
        }
        SculkSensorBlockAccessor.onetwenty$setFrequencies(Object2IntMaps.unmodifiable(map));
    }

    private static void set(Object2IntMap<GameEvent> map, int frequency, GameEvent... events) {
        for (GameEvent event : events) {
            map.put(event, frequency);
        }
    }

    /** A sensor at this place heard a vibration. */
    public static void resonate(@Nullable Entity cause, Level level, BlockPos sensor, int frequency) {
        if (frequency <= 0 || frequency > RESONATE.size()) {
            return;
        }
        for (Direction side : Direction.values()) {
            BlockPos pos = sensor.relative(side);
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.AMETHYST_BLOCK)) {
                level.gameEvent(cause, RESONATE.get(frequency - 1).get(), pos);
                level.playSound(null, pos, ModSounds.AMETHYST_BLOCK_RESONATE.get(), SoundSource.BLOCKS, 1.0F, (float) Math.pow(2.0D, (TONES[frequency] - 12) / 12.0D));
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMount(EntityMountEvent event) {
        Entity vehicle = event.getEntityBeingMounted();
        // Riders also come with a chunk that is still being made or loaded: asking the level for a block there would freeze the game.
        if (vehicle != null && !vehicle.level.isClientSide && vehicle.isAddedToWorld()) {
            vehicle.level.gameEvent(event.getEntityMounting(), (event.isMounting() ? ENTITY_MOUNT : ENTITY_DISMOUNT).get(), vehicle.blockPosition());
        }
    }
}
