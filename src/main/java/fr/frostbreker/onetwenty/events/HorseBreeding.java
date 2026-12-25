package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

/** A foal is about as good as its parents, sometimes better than both: before, the average of a random horse pulled it down. */
@Mod.EventBusSubscriber(modid = Reference.MODID)
public final class HorseBreeding {
    private static final Random RANDOM = new Random();

    private HorseBreeding() {
    }

    @SubscribeEvent
    public static void onBirth(BabyEntitySpawnEvent event) {
        if (event.getParentA() instanceof AbstractHorse && event.getParentB() instanceof AbstractHorse && event.getChild() instanceof AbstractHorse) {
            inherit(event, Attributes.MAX_HEALTH, 15.0D, 30.0D);
            inherit(event, Attributes.JUMP_STRENGTH, 0.4D, 1.0D);
            inherit(event, Attributes.MOVEMENT_SPEED, 0.1125D, 0.3375D);
        }
    }

    private static void inherit(BabyEntitySpawnEvent event, Attribute attribute, double min, double max) {
        double value = mix(value(event.getParentA(), attribute), value(event.getParentB(), attribute), min, max, RANDOM);
        event.getChild().getAttribute(attribute).setBaseValue(value);
    }

    private static double value(LivingEntity parent, Attribute attribute) {
        return parent.getAttributeBaseValue(attribute);
    }

    /** A value around the average of the parents. The more they differ, the wider it varies, and it turns back at the limits. */
    static double mix(double first, double second, double min, double max, Random random) {
        double a = Mth.clamp(first, min, max);
        double b = Mth.clamp(second, min, max);
        double spread = Math.abs(a - b) + 0.3D * (max - min);
        double luck = (random.nextDouble() + random.nextDouble() + random.nextDouble()) / 3.0D - 0.5D;
        double value = (a + b) / 2.0D + spread * luck;
        return value > max ? 2.0D * max - value : value < min ? 2.0D * min - value : value;
    }
}
