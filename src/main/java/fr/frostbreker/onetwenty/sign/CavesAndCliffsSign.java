package fr.frostbreker.onetwenty.sign;

import net.minecraft.item.ItemStack;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.tileentity.SignTileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.lang.reflect.Method;

/** The Caves and Cliffs mod brings the glow ink sac, and keeps the glow of the front. This mod can do without it. */
public final class CavesAndCliffsSign {
    private static final String MOD_ID = "cavesandcliffs";
    @Nullable
    private static final Method IS_GLOWING = find("cavesandcliffs$isGlowing");
    @Nullable
    private static final Method SET_GLOWING = find("cavesandcliffs$setGlowing", boolean.class);

    private CavesAndCliffsSign() {
    }

    @Nullable
    private static Method find(String name, Class<?>... parameters) {
        if (!ModList.get().isLoaded(MOD_ID)) {
            return null;
        }
        try {
            return Class.forName("fr.frostbreker.cavesandcliffs.block.GlowingSign").getMethod(name, parameters);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    public static boolean isGlowing(SignTileEntity sign) {
        try {
            return IS_GLOWING != null && (Boolean) IS_GLOWING.invoke(sign);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("The signs of the Caves and Cliffs mod failed", e);
        }
    }

    public static void setGlowing(SignTileEntity sign, boolean glowing) {
        if (SET_GLOWING != null) {
            try {
                SET_GLOWING.invoke(sign, glowing);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("The signs of the Caves and Cliffs mod failed", e);
            }
        }
    }

    public static boolean isGlowInk(ItemStack stack) {
        ResourceLocation id = stack.getItem().getRegistryName();
        return id != null && id.getPath().equals("glow_ink_sac");
    }

    public static IParticleData waxParticle() {
        ParticleType<?> type = ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation(MOD_ID, "wax_on"));
        return type instanceof BasicParticleType ? (BasicParticleType) type : ParticleTypes.FALLING_HONEY;
    }
}
