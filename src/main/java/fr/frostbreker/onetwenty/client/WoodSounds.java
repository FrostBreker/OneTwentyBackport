package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Doors, trapdoors, gates, buttons and pressure plates of cherry, bamboo and nether wood have their own sounds since 1.20. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, value = Dist.CLIENT)
public final class WoodSounds {
    private WoodSounds() {
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (sound == null || Minecraft.getInstance().level == null || !sound.getLocation().getNamespace().equals("minecraft")) {
            return;
        }
        String name = sound.getLocation().getPath();
        boolean gate = name.startsWith("block.fence_gate.");
        if (!gate && !name.startsWith("block.wooden_")) {
            return;
        }
        String wood = woodAt(new BlockPos(sound.getX(), sound.getY(), sound.getZ()));
        if (wood == null) {
            return;
        }
        String path = "block." + wood + "_" + name.substring(gate ? "block.".length() : "block.wooden_".length());
        SoundEvent replacement = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(OneTwentyMod.MOD_ID, path));
        if (replacement != null) {
            float pitch = path.contains(".click_") ? 1.0F : 0.9F + Minecraft.getInstance().level.random.nextFloat() * 0.1F;
            event.setSound(new SimpleSoundInstance(replacement, SoundSource.BLOCKS, 1.0F, pitch, net.minecraft.util.RandomSource.create(), sound.getX(), sound.getY(), sound.getZ()));
        }
    }

    private static String woodAt(BlockPos pos) {
        BlockState state = Minecraft.getInstance().level.getBlockState(pos);
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        if (id == null) {
            return null;
        }
        String path = id.getPath();
        if (path.startsWith("crimson_") || path.startsWith("warped_")) {
            return "nether_wood";
        }
        return !id.getNamespace().equals(OneTwentyMod.MOD_ID) ? null
                : path.startsWith("cherry_") ? "cherry_wood" : path.startsWith("bamboo_") ? "bamboo_wood" : null;
    }
}
