package fr.frostbreker.onetwenty.events;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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

    private static SoundEvent getMobHeadSound(Block block) {
        if (block == Blocks.ZOMBIE_HEAD) return SoundEvents.ZOMBIE_AMBIENT;
        if (block == Blocks.SKELETON_SKULL) return SoundEvents.SKELETON_AMBIENT;
        if (block == Blocks.CREEPER_HEAD) return SoundEvents.CREEPER_PRIMED;
        if (block == Blocks.WITHER_SKELETON_SKULL) return SoundEvents.WITHER_SKELETON_AMBIENT;
        if (block == Blocks.DRAGON_HEAD) return SoundEvents.ENDER_DRAGON_AMBIENT;
        if (block == ModBlocks.PIGLIN_HEAD.get()) return SoundEvents.PIGLIN_AMBIENT;
        return null;
    }
}
