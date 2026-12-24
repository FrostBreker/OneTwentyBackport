package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.objects.blocks.custom.PiglinHeadBlock;
import fr.frostbreker.onetwenty.objects.blocks.custom.PiglinWallHeadBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The heads placed with an older version of the mod have no block entity, so nothing would draw them. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class OldPiglinHeads {
    private OldPiglinHeads() {
    }

    @SubscribeEvent
    public static void onLoad(ChunkEvent.Load event) {
        if (!(event.getChunk() instanceof LevelChunk) || event.getLevel() == null || event.getLevel().isClientSide()) {
            return;
        }
        LevelChunk chunk = (LevelChunk) event.getChunk();
        for (LevelChunkSection section : chunk.getSections()) {
            if (section.hasOnlyAir() || !section.maybeHas(OldPiglinHeads::isHead)) {
                continue;
            }
            for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 15, 15, 15)) {
                if (isHead(section.getBlockState(pos.getX(), pos.getY(), pos.getZ()))) {
                    // Asking for it creates it.
                    chunk.getBlockEntity(chunk.getPos().getBlockAt(pos.getX(), section.bottomBlockY() + pos.getY(), pos.getZ()));
                }
            }
        }
    }

    private static boolean isHead(BlockState state) {
        return state.getBlock() instanceof PiglinHeadBlock || state.getBlock() instanceof PiglinWallHeadBlock;
    }
}
