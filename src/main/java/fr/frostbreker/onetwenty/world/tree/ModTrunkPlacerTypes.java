package fr.frostbreker.onetwenty.world.tree;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.mixin.TrunkPlacerTypeInvoker;
import net.minecraft.core.Registry;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModTrunkPlacerTypes {
    public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACERS =
            DeferredRegister.create(Registry.TRUNK_PLACER_TYPE_REGISTRY, OneTwentyMod.MOD_ID);

    public static final RegistryObject<TrunkPlacerType<CherryTrunkPlacer>> CHERRY_TRUNK_PLACER =
            TRUNK_PLACERS.register("cherry_trunk_placer", () -> TrunkPlacerTypeInvoker.onetwenty$create(CherryTrunkPlacer.CODEC));

    public static void register(IEventBus eventBus) {
        TRUNK_PLACERS.register(eventBus);
    }
}
