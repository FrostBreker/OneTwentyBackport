package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.NoteBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModNoteBlockEvents {

    @SubscribeEvent
    public static void onNoteBlockPlay(NoteBlockEvent.Play event) {
        if (!(event.getWorld() instanceof World)) {
            return;
        }
        World level = (World) event.getWorld();
        BlockPos pos = event.getPos();
        Block aboveBlock = level.getBlockState(pos.above()).getBlock();

        SoundEvent mobSound = getMobHeadSound(aboveBlock);
        if (mobSound != null) {
            level.playSound(null, pos, mobSound, SoundCategory.RECORDS, 3.0F, 1.0F);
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
