package fr.frostbreker.onetwenty.init;

import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.common.util.ForgeSoundType;

/** The block sounds that 1.20 added. */
public final class ModSoundTypes {
    public static final SoundType CHERRY_WOOD = of("cherry_wood");
    public static final SoundType CHERRY_LEAVES = of("cherry_leaves");
    public static final SoundType CHERRY_SAPLING = of("cherry_sapling");
    public static final SoundType PINK_PETALS = of("pink_petals");
    public static final SoundType BAMBOO_WOOD = of("bamboo_wood");
    public static final SoundType NETHER_WOOD = of("nether_wood");
    public static final SoundType HANGING_SIGN = of("hanging_sign");
    public static final SoundType CHERRY_WOOD_HANGING_SIGN = of("cherry_wood_hanging_sign");
    public static final SoundType BAMBOO_WOOD_HANGING_SIGN = of("bamboo_wood_hanging_sign");
    public static final SoundType NETHER_WOOD_HANGING_SIGN = of("nether_wood_hanging_sign");
    public static final SoundType CHISELED_BOOKSHELF = of("chiseled_bookshelf");
    public static final SoundType DECORATED_POT = of("decorated_pot");
    public static final SoundType SUSPICIOUS_SAND = of("suspicious_sand");
    public static final SoundType SUSPICIOUS_GRAVEL = of("suspicious_gravel");
    public static final SoundType DECORATED_POT_CRACKED = cracked();

    static {
        for (String wood : new String[]{"cherry_wood", "bamboo_wood", "nether_wood"}) {
            for (String sound : new String[]{"door.open", "door.close", "trapdoor.open", "trapdoor.close", "fence_gate.open", "fence_gate.close", "button.click_on", "button.click_off", "pressure_plate.click_on", "pressure_plate.click_off"}) {
                ModSounds.reg("block." + wood + "_" + sound);
            }
        }
    }

    private ModSoundTypes() {
    }

    /** Loads the class, so that its sounds are known before the game registers them. */
    static void init() {
    }

    private static SoundType of(String name) {
        String block = "block." + name + ".";
        return new ForgeSoundType(1.0F, 1.0F, ModSounds.reg(block + "break"), ModSounds.reg(block + "step"),
                ModSounds.reg(block + "place"), ModSounds.reg(block + "hit"), ModSounds.reg(block + "fall"));
    }

    /** A pot that shatters into its sherds. */
    private static SoundType cracked() {
        return new ForgeSoundType(1.0F, 1.0F, ModSounds.DECORATED_POT_SHATTER, DECORATED_POT::getStepSound,
                DECORATED_POT::getPlaceSound, DECORATED_POT::getHitSound, DECORATED_POT::getFallSound);
    }
}
