package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;

/** Doors, trapdoors, gates, buttons and pressure plates of cherry, bamboo and nether wood have their own sounds since 1.20. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, value = Side.CLIENT)
public final class WoodSounds {
    private WoodSounds() {
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        ISound sound = event.getSound();
        if (sound == null || Minecraft.getMinecraft().world == null || !sound.getSoundLocation().getNamespace().equals("minecraft")) {
            return;
        }
        String name = nameSince120(sound.getSoundLocation().getPath());
        String wood = name == null ? null : woodAt(new BlockPos(sound.getXPosF(), sound.getYPosF(), sound.getZPosF()));
        SoundEvent replacement = wood == null ? null : ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(OneTwentyMod.MOD_ID, "block." + wood + "_" + name));
        if (replacement != null) {
            float pitch = name.contains(".click_") ? 1.0F : 0.9F + Minecraft.getMinecraft().world.rand.nextFloat() * 0.1F;
            event.setResultSound(new PositionedSoundRecord(replacement, SoundCategory.BLOCKS, 1.0F, pitch, sound.getXPosF(), sound.getYPosF(), sound.getZPosF()));
        }
    }

    /** What the sound is called after the kind of wood, null when wood does not change it. */
    @Nullable
    private static String nameSince120(String name) {
        return name.startsWith("block.wooden_door.") || name.startsWith("block.wooden_trapdoor.") ? name.substring("block.wooden_".length())
                : name.startsWith("block.fence_gate.") ? name.substring("block.".length())
                : name.startsWith("block.wood_button.") ? name.substring("block.wood_".length())
                : name.startsWith("block.wood_pressureplate.") ? "pressure_plate." + name.substring("block.wood_pressureplate.".length()) : null;
    }

    @Nullable
    private static String woodAt(BlockPos pos) {
        ResourceLocation id = Minecraft.getMinecraft().world.getBlockState(pos).getBlock().getRegistryName();
        String path = id == null ? "" : id.getPath();
        if (path.startsWith("crimson_") || path.startsWith("warped_")) {
            return "nether_wood";
        }
        return id == null || !id.getNamespace().equals(OneTwentyMod.MOD_ID) ? null
                : path.startsWith("cherry_") ? "cherry_wood" : path.startsWith("bamboo_") ? "bamboo_wood" : null;
    }
}
