package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class ModSounds {
    private static final List<SoundEvent> ALL = new ArrayList<>();

    public static final SoundEvent MUSIC_DISC_RELIC = reg("music_disc.relic");
    public static final SoundEvent SNIFFER_IDLE = reg("entity.sniffer.idle");
    public static final SoundEvent SNIFFER_HURT = reg("entity.sniffer.hurt");
    public static final SoundEvent SNIFFER_DEATH = reg("entity.sniffer.death");
    public static final SoundEvent SNIFFER_STEP = reg("entity.sniffer.step");
    public static final SoundEvent SNIFFER_SNIFFING = reg("entity.sniffer.sniffing");
    public static final SoundEvent SNIFFER_DIGGING = reg("entity.sniffer.digging");
    public static final SoundEvent SNIFFER_EGG_CRACK = reg("block.sniffer_egg.crack");
    public static final SoundEvent SNIFFER_EGG_HATCH = reg("block.sniffer_egg.hatch");
    public static final SoundEvent SNIFFER_EGG_PLOP = reg("block.sniffer_egg.plop");
    public static final SoundEvent CAMEL_AMBIENT = reg("entity.camel.ambient");
    public static final SoundEvent CAMEL_HURT = reg("entity.camel.hurt");
    public static final SoundEvent CAMEL_DEATH = reg("entity.camel.death");
    public static final SoundEvent CAMEL_STEP = reg("entity.camel.step");
    public static final SoundEvent CAMEL_DASH = reg("entity.camel.dash");
    public static final SoundEvent CAMEL_SIT = reg("entity.camel.sit");
    public static final SoundEvent CAMEL_STAND = reg("entity.camel.stand");

    private ModSounds() {}

    private static SoundEvent reg(String path) {
        ResourceLocation id = OneTwentyMod.id(path);
        SoundEvent se = new SoundEvent(id).setRegistryName(id);
        ALL.add(se);
        return se;
    }

    @SubscribeEvent
    public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        event.getRegistry().registerAll(ALL.toArray(new SoundEvent[0]));
    }
}
