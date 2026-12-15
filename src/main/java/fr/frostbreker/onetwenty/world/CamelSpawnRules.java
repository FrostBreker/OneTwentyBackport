package fr.frostbreker.onetwenty.world;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.ModEntityTypes;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.entity.SpawnReason;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IWorld;
import net.minecraft.world.chunk.IChunk;
import net.minecraft.world.gen.feature.structure.Structure;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;

/**
 * Vanilla camels never spawn naturally in the open desert: they only appear in desert villages.
 * The desert spawn entry stays, but a camel may only spawn inside a chunk that holds a village piece
 * (camels are only added to desert biomes, so that village is a desert village).
 */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CamelSpawnRules {
    private CamelSpawnRules() {}

    @SubscribeEvent
    public static void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (event.getEntity().getType() != ModEntityTypes.CAMEL.get()) return;
        SpawnReason reason = event.getSpawnReason();
        if (reason != SpawnReason.NATURAL && reason != SpawnReason.CHUNK_GENERATION) return;
        IWorld level = event.getWorld();
        BlockPos pos = new BlockPos(MathHelper.floor(event.getX()), MathHelper.floor(event.getY()), MathHelper.floor(event.getZ()));
        IChunk chunk = level.getChunk(pos);
        for (Map.Entry<Structure<?>, LongSet> e : chunk.getAllReferences().entrySet()) {
            if (e.getKey() == Structure.VILLAGE && !e.getValue().isEmpty()) return;
        }
        event.setResult(Event.Result.DENY);
    }
}
