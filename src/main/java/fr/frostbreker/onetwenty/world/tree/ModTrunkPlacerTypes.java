package fr.frostbreker.onetwenty.world.tree;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.mixin.TrunkPlacerTypeInvoker;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.trunkplacer.TrunkPlacerType;

/** Trunk placer types have no Forge registry in 1.16.5: they go straight into the vanilla registry. */
public class ModTrunkPlacerTypes {
    public static TrunkPlacerType<CherryTrunkPlacer> CHERRY_TRUNK_PLACER;

    /** Call from common setup (enqueueWork), before ModConfiguredFeatures.register(). */
    public static void register() {
        CHERRY_TRUNK_PLACER = Registry.register(Registry.TRUNK_PLACER_TYPES,
                new ResourceLocation(OneTwentyMod.MOD_ID, "cherry_trunk_placer"),
                TrunkPlacerTypeInvoker.onetwenty$create(CherryTrunkPlacer.CODEC));
    }
}
