package fr.frostbreker.onetwenty.world;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

/**
 * Vanilla camels never spawn naturally in the open desert: they only appear in desert villages.
 * The desert spawn entry stays, but a camel may only spawn inside a chunk that holds a desert village piece.
 */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CamelSpawnRules {
    private static final ResourceLocation DESERT_VILLAGE = new ResourceLocation("minecraft", "village_desert");

    private CamelSpawnRules() {}

    @SubscribeEvent
    public static void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (event.getEntity().getType() != ModEntityTypes.CAMEL.get()) return;
        MobSpawnType reason = event.getSpawnReason();
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) return;
        LevelAccessor level = event.getWorld();
        BlockPos pos = new BlockPos(Mth.floor(event.getX()), Mth.floor(event.getY()), Mth.floor(event.getZ()));
        ChunkAccess chunk = level.getChunk(pos);
        Registry<net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature<?, ?>> registry = level.registryAccess().registryOrThrow(Registry.CONFIGURED_STRUCTURE_FEATURE_REGISTRY);
        for (Map.Entry<net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature<?, ?>, LongSet> e : chunk.getAllReferences().entrySet()) {
            if (!e.getValue().isEmpty() && DESERT_VILLAGE.equals(registry.getKey(e.getKey()))) return;
        }
        event.setResult(Event.Result.DENY);
    }
}
