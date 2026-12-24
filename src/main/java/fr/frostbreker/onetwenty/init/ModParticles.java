package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, OneTwentyMod.MOD_ID);

    public static final RegistryObject<SimpleParticleType> CHERRY_LEAVES =
            PARTICLE_TYPES.register("cherry_leaves", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> DUST_PLUME =
            PARTICLE_TYPES.register("dust_plume", () -> new SimpleParticleType(false));

    public static void register(IEventBus eventBus) {
        PARTICLE_TYPES.register(eventBus);
    }
}
