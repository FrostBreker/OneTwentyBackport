package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModSounds {
    public static final SoundEvent MUSIC_DISC_RELIC = new SoundEvent(OneTwentyMod.id("music_disc.relic")).setRegistryName(OneTwentyMod.id("music_disc.relic"));

    private ModSounds() {}

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().register(MUSIC_DISC_RELIC);
    }
}
