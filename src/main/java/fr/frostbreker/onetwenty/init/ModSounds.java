package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, OneTwentyMod.MOD_ID);

    static RegistryObject<SoundEvent> reg(String id) {
        return SOUND_EVENTS.register(id, () -> new SoundEvent(new ResourceLocation(OneTwentyMod.MOD_ID, id)));
    }

    public static final RegistryObject<SoundEvent> MUSIC_DISC_RELIC = reg("music_disc.relic");
    public static final RegistryObject<SoundEvent> SNIFFER_IDLE = reg("entity.sniffer.idle");
    public static final RegistryObject<SoundEvent> SNIFFER_HURT = reg("entity.sniffer.hurt");
    public static final RegistryObject<SoundEvent> SNIFFER_DEATH = reg("entity.sniffer.death");
    public static final RegistryObject<SoundEvent> SNIFFER_STEP = reg("entity.sniffer.step");
    public static final RegistryObject<SoundEvent> SNIFFER_SNIFFING = reg("entity.sniffer.sniffing");
    public static final RegistryObject<SoundEvent> SNIFFER_DIGGING = reg("entity.sniffer.digging");
    public static final RegistryObject<SoundEvent> SNIFFER_DIGGING_STOP = reg("entity.sniffer.digging_stop");
    public static final RegistryObject<SoundEvent> SNIFFER_DROP_SEED = reg("entity.sniffer.drop_seed");
    public static final RegistryObject<SoundEvent> SNIFFER_EAT = reg("entity.sniffer.eat");
    public static final RegistryObject<SoundEvent> SNIFFER_HAPPY = reg("entity.sniffer.happy");
    public static final RegistryObject<SoundEvent> SNIFFER_SCENTING = reg("entity.sniffer.scenting");
    public static final RegistryObject<SoundEvent> SNIFFER_SEARCHING = reg("entity.sniffer.searching");
    public static final RegistryObject<SoundEvent> SNIFFER_EGG_CRACK = reg("block.sniffer_egg.crack");
    public static final RegistryObject<SoundEvent> SNIFFER_EGG_HATCH = reg("block.sniffer_egg.hatch");
    public static final RegistryObject<SoundEvent> SNIFFER_EGG_PLOP = reg("block.sniffer_egg.plop");
    public static final RegistryObject<SoundEvent> CAMEL_AMBIENT = reg("entity.camel.ambient");
    public static final RegistryObject<SoundEvent> CAMEL_HURT = reg("entity.camel.hurt");
    public static final RegistryObject<SoundEvent> CAMEL_DEATH = reg("entity.camel.death");
    public static final RegistryObject<SoundEvent> CAMEL_STEP = reg("entity.camel.step");
    public static final RegistryObject<SoundEvent> CAMEL_STEP_SAND = reg("entity.camel.step_sand");
    public static final RegistryObject<SoundEvent> CAMEL_DASH_READY = reg("entity.camel.dash_ready");
    public static final RegistryObject<SoundEvent> CAMEL_EAT = reg("entity.camel.eat");
    public static final RegistryObject<SoundEvent> CAMEL_SADDLE = reg("entity.camel.saddle");
    public static final RegistryObject<SoundEvent> CAMEL_DASH = reg("entity.camel.dash");
    public static final RegistryObject<SoundEvent> CAMEL_SIT = reg("entity.camel.sit");
    public static final RegistryObject<SoundEvent> CAMEL_STAND = reg("entity.camel.stand");

    public static final RegistryObject<SoundEvent> CHISELED_BOOKSHELF_INSERT = reg("block.chiseled_bookshelf.insert");
    public static final RegistryObject<SoundEvent> CHISELED_BOOKSHELF_INSERT_ENCHANTED = reg("block.chiseled_bookshelf.insert.enchanted");
    public static final RegistryObject<SoundEvent> CHISELED_BOOKSHELF_PICKUP = reg("block.chiseled_bookshelf.pickup");
    public static final RegistryObject<SoundEvent> CHISELED_BOOKSHELF_PICKUP_ENCHANTED = reg("block.chiseled_bookshelf.pickup.enchanted");
    public static final RegistryObject<SoundEvent> DECORATED_POT_SHATTER = reg("block.decorated_pot.shatter");
    public static final RegistryObject<SoundEvent> DECORATED_POT_INSERT = reg("block.decorated_pot.insert");
    public static final RegistryObject<SoundEvent> DECORATED_POT_INSERT_FAIL = reg("block.decorated_pot.insert_fail");
    public static final RegistryObject<SoundEvent> DYE_USE = reg("item.dye.use");
    public static final RegistryObject<SoundEvent> INK_SAC_USE = reg("item.ink_sac.use");
    public static final RegistryObject<SoundEvent> GLOW_INK_SAC_USE = reg("item.glow_ink_sac.use");
    public static final RegistryObject<SoundEvent> HONEYCOMB_WAX_ON = reg("item.honeycomb.wax_on");
    public static final RegistryObject<SoundEvent> WAXED_SIGN_INTERACT_FAIL = reg("block.sign.waxed_interact_fail");
    public static final RegistryObject<SoundEvent> AMETHYST_BLOCK_RESONATE = reg("block.amethyst_block.resonate");
    public static final RegistryObject<SoundEvent> BRUSH_GENERIC = reg("item.brush.brushing.generic");
    public static final RegistryObject<SoundEvent> BRUSH_SAND = reg("item.brush.brushing.sand");
    public static final RegistryObject<SoundEvent> BRUSH_SAND_COMPLETED = reg("item.brush.brushing.sand.complete");
    public static final RegistryObject<SoundEvent> BRUSH_GRAVEL = reg("item.brush.brushing.gravel");
    public static final RegistryObject<SoundEvent> BRUSH_GRAVEL_COMPLETED = reg("item.brush.brushing.gravel.complete");
    public static final RegistryObject<SoundEvent> NOTE_BLOCK_IMITATE_ZOMBIE = reg("block.note_block.imitate.zombie");
    public static final RegistryObject<SoundEvent> NOTE_BLOCK_IMITATE_SKELETON = reg("block.note_block.imitate.skeleton");
    public static final RegistryObject<SoundEvent> NOTE_BLOCK_IMITATE_CREEPER = reg("block.note_block.imitate.creeper");
    public static final RegistryObject<SoundEvent> NOTE_BLOCK_IMITATE_WITHER_SKELETON = reg("block.note_block.imitate.wither_skeleton");
    public static final RegistryObject<SoundEvent> NOTE_BLOCK_IMITATE_ENDER_DRAGON = reg("block.note_block.imitate.ender_dragon");
    public static final RegistryObject<SoundEvent> NOTE_BLOCK_IMITATE_PIGLIN = reg("block.note_block.imitate.piglin");

    public static void register(IEventBus eventBus) {
        ModSoundTypes.init();
        SOUND_EVENTS.register(eventBus);
    }
}
