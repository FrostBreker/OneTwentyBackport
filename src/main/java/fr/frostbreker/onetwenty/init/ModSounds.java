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

    private static RegistryObject<SoundEvent> reg(String id) {
        return SOUND_EVENTS.register(id, () -> new SoundEvent(new ResourceLocation(OneTwentyMod.MOD_ID, id)));
    }

    public static final RegistryObject<SoundEvent> MUSIC_DISC_RELIC = reg("music_disc.relic");
    public static final RegistryObject<SoundEvent> SNIFFER_IDLE = reg("entity.sniffer.idle");
    public static final RegistryObject<SoundEvent> SNIFFER_HURT = reg("entity.sniffer.hurt");
    public static final RegistryObject<SoundEvent> SNIFFER_DEATH = reg("entity.sniffer.death");
    public static final RegistryObject<SoundEvent> SNIFFER_STEP = reg("entity.sniffer.step");
    public static final RegistryObject<SoundEvent> SNIFFER_SNIFFING = reg("entity.sniffer.sniffing");
    public static final RegistryObject<SoundEvent> SNIFFER_DIGGING = reg("entity.sniffer.digging");
    public static final RegistryObject<SoundEvent> SNIFFER_EGG_CRACK = reg("block.sniffer_egg.crack");
    public static final RegistryObject<SoundEvent> SNIFFER_EGG_HATCH = reg("block.sniffer_egg.hatch");
    public static final RegistryObject<SoundEvent> SNIFFER_EGG_PLOP = reg("block.sniffer_egg.plop");
    public static final RegistryObject<SoundEvent> CAMEL_AMBIENT = reg("entity.camel.ambient");
    public static final RegistryObject<SoundEvent> CAMEL_HURT = reg("entity.camel.hurt");
    public static final RegistryObject<SoundEvent> CAMEL_DEATH = reg("entity.camel.death");
    public static final RegistryObject<SoundEvent> CAMEL_STEP = reg("entity.camel.step");
    public static final RegistryObject<SoundEvent> CAMEL_DASH = reg("entity.camel.dash");
    public static final RegistryObject<SoundEvent> CAMEL_SIT = reg("entity.camel.sit");
    public static final RegistryObject<SoundEvent> CAMEL_STAND = reg("entity.camel.stand");

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
