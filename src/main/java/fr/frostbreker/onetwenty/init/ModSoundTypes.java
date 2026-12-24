package fr.frostbreker.onetwenty.init;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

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
    /** A pot that shatters into its sherds. */
    public static final SoundType DECORATED_POT_CRACKED = new SoundType(1.0F, 1.0F, ModSounds.DECORATED_POT_SHATTER, DECORATED_POT.getStepSound(),
            DECORATED_POT.getPlaceSound(), DECORATED_POT.getHitSound(), DECORATED_POT.getFallSound());
    public static final SoundType SUSPICIOUS_SAND = of("suspicious_sand");
    public static final SoundType SUSPICIOUS_GRAVEL = of("suspicious_gravel");

    static {
        for (String wood : new String[]{"cherry_wood", "bamboo_wood", "nether_wood"}) {
            for (String sound : new String[]{"door.open", "door.close", "trapdoor.open", "trapdoor.close", "fence_gate.open", "fence_gate.close",
                    "button.click_on", "button.click_off", "pressure_plate.click_on", "pressure_plate.click_off"}) {
                ModSounds.reg("block." + wood + "_" + sound);
            }
        }
    }

    private ModSoundTypes() {
    }

    /** Loads the class, so that its sounds are known before the game registers them. */
    static void init() {
    }

    /** Crimson and warped planks, and all that is made of them, have their own sound since 1.20. */
    public static void changeNetherWood() {
        for (Block block : ForgeRegistries.BLOCKS) {
            String path = String.valueOf(block.getRegistryName());
            if (block.getSoundType() == SoundType.WOOD && (path.startsWith("netherite:crimson_") || path.startsWith("netherite:warped_"))) {
                ObfuscationReflectionHelper.setPrivateValue(Block.class, block, NETHER_WOOD, "field_149762_H");
            }
        }
    }

    /** The sound of a wooden block with this name. */
    public static SoundType wood(String block) {
        return block.contains("bamboo") ? BAMBOO_WOOD : CHERRY_WOOD;
    }

    public static SoundType hangingSign(String block) {
        return block.startsWith("cherry") ? CHERRY_WOOD_HANGING_SIGN
                : block.startsWith("bamboo") ? BAMBOO_WOOD_HANGING_SIGN
                : block.startsWith("crimson") || block.startsWith("warped") ? NETHER_WOOD_HANGING_SIGN
                : HANGING_SIGN;
    }

    private static SoundType of(String name) {
        String block = "block." + name + ".";
        return new SoundType(1.0F, 1.0F, ModSounds.reg(block + "break"), ModSounds.reg(block + "step"),
                ModSounds.reg(block + "place"), ModSounds.reg(block + "hit"), ModSounds.reg(block + "fall"));
    }
}
