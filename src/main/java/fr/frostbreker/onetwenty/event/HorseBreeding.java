package fr.frostbreker.onetwenty.event;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Random;

/** A foal is about as good as its parents, sometimes better than both: before, the average of a random horse pulled it down. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class HorseBreeding {
    private static final Random RANDOM = new Random();

    private HorseBreeding() {
    }

    @SubscribeEvent
    public static void onBirth(BabyEntitySpawnEvent event) {
        if (event.getParentA() instanceof AbstractHorse && event.getParentB() instanceof AbstractHorse && event.getChild() instanceof AbstractHorse) {
            inherit(event, "generic.maxHealth", 15.0D, 30.0D);
            inherit(event, "horse.jumpStrength", 0.4D, 1.0D);
            inherit(event, "generic.movementSpeed", 0.1125D, 0.3375D);
        }
    }

    private static void inherit(BabyEntitySpawnEvent event, String attribute, double min, double max) {
        IAttributeInstance child = event.getChild().getAttributeMap().getAttributeInstanceByName(attribute);
        IAttributeInstance a = event.getParentA().getAttributeMap().getAttributeInstanceByName(attribute);
        IAttributeInstance b = event.getParentB().getAttributeMap().getAttributeInstanceByName(attribute);
        if (child != null && a != null && b != null) {
            child.setBaseValue(mix(a.getBaseValue(), b.getBaseValue(), min, max, RANDOM));
        }
    }

    /** A value around the average of the parents. The more they differ, the wider it varies, and it turns back at the limits. */
    static double mix(double first, double second, double min, double max, Random random) {
        double a = MathHelper.clamp(first, min, max);
        double b = MathHelper.clamp(second, min, max);
        double spread = Math.abs(a - b) + 0.3D * (max - min);
        double luck = (random.nextDouble() + random.nextDouble() + random.nextDouble()) / 3.0D - 0.5D;
        double value = (a + b) / 2.0D + spread * luck;
        return value > max ? 2.0D * max - value : value < min ? 2.0D * min - value : value;
    }
}
