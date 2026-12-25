package fr.frostbreker.onetwenty.jukebox;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Map;

/** The records do not know the length of their song here. */
public final class SongLengths {
    private static final Map<String, Integer> SECONDS = new HashMap<>();

    static {
        String songs = "13 178 cat 185 blocks 345 chirp 185 far 174 mall 197 mellohi 96 stal 150 strad 188 ward 251 11 71 wait 238 pigstep 149 otherside 195 5 178 relic 218"
                + " creator 176 creator_music_box 73 precipice 299 tears 175 lava_chicken 134 flurry 154 bounce 234";
        String[] parts = songs.split(" ");
        for (int i = 0; i < parts.length; i += 2) {
            SECONDS.put(parts[i], Integer.parseInt(parts[i + 1]));
        }
    }

    private SongLengths() {
    }

    /** Three minutes for the unknown records of other mods. */
    public static int ticks(ItemStack disc) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(disc.getItem());
        String name = id == null ? "" : id.getPath();
        for (String start : new String[]{"music_disc_", "record_"}) {
            if (name.startsWith(start)) {
                name = name.substring(start.length());
            }
        }
        return SECONDS.getOrDefault(name, 180) * 20;
    }
}
