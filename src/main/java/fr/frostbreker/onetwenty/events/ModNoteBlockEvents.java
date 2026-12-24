package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.level.NoteBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModNoteBlockEvents {

    @SubscribeEvent
    public static void onNoteBlockPlay(NoteBlockEvent.Play event) {
        if (!(event.getLevel() instanceof Level level)) {
            return;
        }
        BlockPos pos = event.getPos();
        Block aboveBlock = level.getBlockState(pos.above()).getBlock();

        SoundEvent mobSound = getMobHeadSound(aboveBlock);
        if (mobSound != null) {
            level.playSound(null, pos, mobSound, SoundSource.RECORDS, 3.0F, 1.0F);
            event.setCanceled(true);
        }
    }

    public static SoundEvent getMobHeadSound(Block block) {
        if (block == Blocks.ZOMBIE_HEAD) return ModSounds.NOTE_BLOCK_IMITATE_ZOMBIE.get();
        if (block == Blocks.SKELETON_SKULL) return ModSounds.NOTE_BLOCK_IMITATE_SKELETON.get();
        if (block == Blocks.CREEPER_HEAD) return ModSounds.NOTE_BLOCK_IMITATE_CREEPER.get();
        if (block == Blocks.WITHER_SKELETON_SKULL) return ModSounds.NOTE_BLOCK_IMITATE_WITHER_SKELETON.get();
        if (block == Blocks.DRAGON_HEAD) return ModSounds.NOTE_BLOCK_IMITATE_ENDER_DRAGON.get();
        if (block == ModBlocks.PIGLIN_HEAD.get()) return ModSounds.NOTE_BLOCK_IMITATE_PIGLIN.get();
        return null;
    }
}
