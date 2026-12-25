package fr.frostbreker.onetwenty.display;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTPrimitive;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.List;

/** Reads what commands write for a display, and gives every value its default. */
final class DisplayTags {
    static final List<String> BILLBOARDS = Arrays.asList("fixed", "vertical", "horizontal", "center");
    static final List<String> VIEWS = Arrays.asList("none", "thirdperson_lefthand", "thirdperson_righthand", "firstperson_lefthand", "firstperson_righthand", "head", "gui", "ground", "fixed");
    static final List<String> SIDES = Arrays.asList("center", "left", "right");
    private static final int NUMBER = 99;

    private DisplayTags() {
    }

    /** What the display saves and sends to the players. */
    static NBTTagCompound clean(EntityDisplay.Kind kind, NBTTagCompound in) {
        NBTTagCompound out = new NBTTagCompound();
        Placement placement = in.hasKey("transformation") ? placement(in.getTag("transformation")) : Placement.NONE;
        out.setTag("transformation", write(placement == null ? Placement.NONE : placement));
        out.setInteger("interpolation_duration", in.getInteger("interpolation_duration"));
        out.setInteger("teleport_duration", Math.max(0, Math.min(59, in.getInteger("teleport_duration"))));
        out.setString("billboard", one(BILLBOARDS, in.getString("billboard")));
        number(in, out, "view_range", 1);
        number(in, out, "shadow_radius", 0);
        number(in, out, "shadow_strength", 1);
        number(in, out, "width", 0);
        number(in, out, "height", 0);
        out.setInteger("glow_color_override", in.hasKey("glow_color_override", NUMBER) ? in.getInteger("glow_color_override") : -1);
        if (in.hasKey("brightness", 10)) {
            NBTTagCompound light = in.getCompoundTag("brightness");
            NBTTagCompound brightness = new NBTTagCompound();
            brightness.setInteger("block", Math.max(0, Math.min(15, light.getInteger("block"))));
            brightness.setInteger("sky", Math.max(0, Math.min(15, light.getInteger("sky"))));
            out.setTag("brightness", brightness);
        }
        if (kind == EntityDisplay.Kind.BLOCK) {
            out.setTag("block_state", in.getCompoundTag("block_state").copy());
        } else if (kind == EntityDisplay.Kind.ITEM) {
            out.setTag("item", in.getCompoundTag("item").copy());
            out.setString("item_display", one(VIEWS, in.getString("item_display")));
        } else {
            out.setString("text", in.getString("text"));
            out.setInteger("line_width", in.hasKey("line_width", NUMBER) ? in.getInteger("line_width") : 200);
            out.setInteger("background", in.hasKey("background", NUMBER) ? in.getInteger("background") : 0x40000000);
            out.setByte("text_opacity", in.hasKey("text_opacity", NUMBER) ? in.getByte("text_opacity") : (byte) -1);
            out.setBoolean("shadow", in.getBoolean("shadow"));
            out.setBoolean("see_through", in.getBoolean("see_through"));
            out.setBoolean("default_background", in.getBoolean("default_background"));
            out.setString("alignment", one(SIDES, in.getString("alignment")));
        }
        return out;
    }

    private static String one(List<String> names, String name) {
        return names.contains(name) ? name : names.get(0);
    }

    private static void number(NBTTagCompound in, NBTTagCompound out, String name, float otherwise) {
        out.setFloat(name, in.hasKey(name, NUMBER) ? in.getFloat(name) : otherwise);
    }

    /** Either sixteen numbers, or the four parts. Null when something is missing. */
    @Nullable
    static Placement placement(NBTBase tag) {
        float[] whole = numbers(tag, 16);
        if (whole != null) {
            return Placement.whole(whole);
        }
        if (!(tag instanceof NBTTagCompound)) {
            return null;
        }
        NBTTagCompound parts = (NBTTagCompound) tag;
        float[] move = numbers(parts.getTag("translation"), 3);
        float[] left = turn(parts.getTag("left_rotation"));
        float[] scale = numbers(parts.getTag("scale"), 3);
        float[] right = turn(parts.getTag("right_rotation"));
        return move == null || left == null || scale == null || right == null ? null : new Placement(move, left, scale, right, null);
    }

    /** Four numbers, or an axis and an angle. */
    @Nullable
    private static float[] turn(@Nullable NBTBase tag) {
        if (tag instanceof NBTTagCompound) {
            float[] axis = numbers(((NBTTagCompound) tag).getTag("axis"), 3);
            return axis == null ? null : Placement.around(axis[0], axis[1], axis[2], ((NBTTagCompound) tag).getFloat("angle"));
        }
        return numbers(tag, 4);
    }

    @Nullable
    private static float[] numbers(@Nullable NBTBase tag, int count) {
        if (!(tag instanceof NBTTagList) || ((NBTTagList) tag).tagCount() != count) {
            return null;
        }
        float[] out = new float[count];
        for (int i = 0; i < count; i++) {
            NBTBase number = ((NBTTagList) tag).get(i);
            if (!(number instanceof NBTPrimitive)) {
                return null;
            }
            out[i] = ((NBTPrimitive) number).getFloat();
        }
        return out;
    }

    private static NBTBase write(Placement placement) {
        if (placement.whole != null) {
            return list(placement.whole);
        }
        NBTTagCompound out = new NBTTagCompound();
        out.setTag("translation", list(placement.move));
        out.setTag("left_rotation", list(placement.left));
        out.setTag("scale", list(placement.scale));
        out.setTag("right_rotation", list(placement.right));
        return out;
    }

    private static NBTTagList list(float[] numbers) {
        NBTTagList out = new NBTTagList();
        for (float number : numbers) {
            out.appendTag(new NBTTagFloat(number));
        }
        return out;
    }
}
