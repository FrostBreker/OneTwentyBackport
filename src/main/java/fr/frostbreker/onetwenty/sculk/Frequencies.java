package fr.frostbreker.onetwenty.sculk;

import fr.frostbreker.frostbackport.gameevent.WildGameEvent;
import fr.frostbreker.frostbackport.gameevent.WildGameEvents;
import fr.frostbreker.onetwenty.OneTwentyMod;

import java.lang.reflect.Field;

/** 1.20 grouped the vibrations again, so that each of the 15 frequencies has one meaning. */
public final class Frequencies {
    private Frequencies() {
    }

    /** Gives the shared events their frequency of 1.20, for every sensor. */
    public static void apply() {
        set(1, WildGameEvents.STEP, WildGameEvents.SWIM, WildGameEvents.FLAP);
        set(2, WildGameEvents.PROJECTILE_LAND, WildGameEvents.HIT_GROUND, WildGameEvents.SPLASH);
        set(3, WildGameEvents.ITEM_INTERACT_FINISH, WildGameEvents.PROJECTILE_SHOOT, WildGameEvents.INSTRUMENT_PLAY);
        set(4, WildGameEvents.ENTITY_ROAR, WildGameEvents.ENTITY_SHAKE, WildGameEvents.ELYTRA_GLIDE);
        set(5, WildGameEvents.EQUIP);
        set(6, WildGameEvents.ENTITY_INTERACT, WildGameEvents.SHEAR);
        set(7, WildGameEvents.ENTITY_DAMAGE);
        set(8, WildGameEvents.DRINK, WildGameEvents.EAT);
        set(9, WildGameEvents.CONTAINER_CLOSE, WildGameEvents.BLOCK_CLOSE, WildGameEvents.BLOCK_DEACTIVATE, WildGameEvents.BLOCK_DETACH, WildGameEvents.PISTON_CONTRACT);
        set(10, WildGameEvents.CONTAINER_OPEN, WildGameEvents.BLOCK_OPEN, WildGameEvents.BLOCK_ACTIVATE, WildGameEvents.BLOCK_ATTACH, WildGameEvents.PRIME_FUSE,
                WildGameEvents.NOTE_BLOCK_PLAY, WildGameEvents.PISTON_EXTEND, WildGameEvents.DISPENSE_FAIL);
        set(11, WildGameEvents.BLOCK_CHANGE);
        set(12, WildGameEvents.BLOCK_DESTROY, WildGameEvents.FLUID_PICKUP);
        set(13, WildGameEvents.BLOCK_PLACE, WildGameEvents.FLUID_PLACE);
        set(14, WildGameEvents.ENTITY_PLACE, WildGameEvents.LIGHTNING_STRIKE, WildGameEvents.TELEPORT);
        set(15, WildGameEvents.ENTITY_DIE, WildGameEvents.EXPLODE);
    }

    private static void set(int frequency, WildGameEvent... events) {
        try {
            Field field = WildGameEvent.class.getDeclaredField("vibrationFrequency");
            field.setAccessible(true);
            for (WildGameEvent event : events) {
                field.setInt(event, frequency);
            }
        } catch (ReflectiveOperationException e) {
            OneTwentyMod.LOGGER.warn("The vibrations keep their frequencies of 1.19", e);
        }
    }
}
