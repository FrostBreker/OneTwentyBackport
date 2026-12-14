package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, OneTwentyMod.MOD_ID);

    public static final RegistryObject<SoundEvent> MUSIC_DISC_RELIC =
            SOUND_EVENTS.register("music_disc.relic",
                    () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(OneTwentyMod.MOD_ID, "music_disc.relic")));

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
