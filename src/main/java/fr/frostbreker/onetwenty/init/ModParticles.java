package fr.frostbreker.onetwenty.init;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.ParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, OneTwentyMod.MOD_ID);

    public static final RegistryObject<BasicParticleType> CHERRY_LEAVES =
            PARTICLE_TYPES.register("cherry_leaves", () -> new BasicParticleType(false));

    public static final RegistryObject<BasicParticleType> DUST_PLUME =
            PARTICLE_TYPES.register("dust_plume", () -> new BasicParticleType(false));

    public static void register(IEventBus eventBus) {
        PARTICLE_TYPES.register(eventBus);
    }
}
