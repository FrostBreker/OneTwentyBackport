package fr.frostbreker.onetwenty.display;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.FloatNBT;
import net.minecraft.nbt.INBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.NumberNBT;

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
    static CompoundNBT clean(DisplayEntity.Kind kind, CompoundNBT in) {
        CompoundNBT out = new CompoundNBT();
        Placement placement = in.contains("transformation") ? placement(in.get("transformation")) : Placement.NONE;
        out.put("transformation", write(placement == null ? Placement.NONE : placement));
        out.putInt("interpolation_duration", in.getInt("interpolation_duration"));
        out.putInt("teleport_duration", Math.max(0, Math.min(59, in.getInt("teleport_duration"))));
        out.putString("billboard", one(BILLBOARDS, in.getString("billboard")));
        number(in, out, "view_range", 1);
        number(in, out, "shadow_radius", 0);
        number(in, out, "shadow_strength", 1);
        number(in, out, "width", 0);
        number(in, out, "height", 0);
        out.putInt("glow_color_override", in.contains("glow_color_override", NUMBER) ? in.getInt("glow_color_override") : -1);
        if (in.contains("brightness", 10)) {
            CompoundNBT light = in.getCompound("brightness");
            CompoundNBT brightness = new CompoundNBT();
            brightness.putInt("block", Math.max(0, Math.min(15, light.getInt("block"))));
            brightness.putInt("sky", Math.max(0, Math.min(15, light.getInt("sky"))));
            out.put("brightness", brightness);
        }
        if (kind == DisplayEntity.Kind.BLOCK) {
            out.put("block_state", in.getCompound("block_state").copy());
        } else if (kind == DisplayEntity.Kind.ITEM) {
            out.put("item", in.getCompound("item").copy());
            out.putString("item_display", one(VIEWS, in.getString("item_display")));
        } else {
            out.putString("text", in.getString("text"));
            out.putInt("line_width", in.contains("line_width", NUMBER) ? in.getInt("line_width") : 200);
            out.putInt("background", in.contains("background", NUMBER) ? in.getInt("background") : 0x40000000);
            out.putByte("text_opacity", in.contains("text_opacity", NUMBER) ? in.getByte("text_opacity") : (byte) -1);
            out.putBoolean("shadow", in.getBoolean("shadow"));
            out.putBoolean("see_through", in.getBoolean("see_through"));
            out.putBoolean("default_background", in.getBoolean("default_background"));
            out.putString("alignment", one(SIDES, in.getString("alignment")));
        }
        return out;
    }

    private static String one(List<String> names, String name) {
        return names.contains(name) ? name : names.get(0);
    }

    private static void number(CompoundNBT in, CompoundNBT out, String name, float otherwise) {
        out.putFloat(name, in.contains(name, NUMBER) ? in.getFloat(name) : otherwise);
    }

    /** Either sixteen numbers, or the four parts. Null when something is missing. */
    @Nullable
    static Placement placement(INBT tag) {
        float[] whole = numbers(tag, 16);
        if (whole != null) {
            return Placement.whole(whole);
        }
        if (!(tag instanceof CompoundNBT)) {
            return null;
        }
        CompoundNBT parts = (CompoundNBT) tag;
        float[] move = numbers(parts.get("translation"), 3);
        float[] left = turn(parts.get("left_rotation"));
        float[] scale = numbers(parts.get("scale"), 3);
        float[] right = turn(parts.get("right_rotation"));
        return move == null || left == null || scale == null || right == null ? null : new Placement(move, left, scale, right, null);
    }

    /** Four numbers, or an axis and an angle. */
    @Nullable
    private static float[] turn(@Nullable INBT tag) {
        if (tag instanceof CompoundNBT) {
            float[] axis = numbers(((CompoundNBT) tag).get("axis"), 3);
            return axis == null ? null : Placement.around(axis[0], axis[1], axis[2], ((CompoundNBT) tag).getFloat("angle"));
        }
        return numbers(tag, 4);
    }

    @Nullable
    private static float[] numbers(@Nullable INBT tag, int count) {
        if (!(tag instanceof ListNBT) || ((ListNBT) tag).size() != count) {
            return null;
        }
        float[] out = new float[count];
        for (int i = 0; i < count; i++) {
            INBT number = ((ListNBT) tag).get(i);
            if (!(number instanceof NumberNBT)) {
                return null;
            }
            out[i] = ((NumberNBT) number).getAsFloat();
        }
        return out;
    }

    private static INBT write(Placement placement) {
        if (placement.whole != null) {
            return list(placement.whole);
        }
        CompoundNBT out = new CompoundNBT();
        out.put("translation", list(placement.move));
        out.put("left_rotation", list(placement.left));
        out.put("scale", list(placement.scale));
        out.put("right_rotation", list(placement.right));
        return out;
    }

    private static ListNBT list(float[] numbers) {
        ListNBT out = new ListNBT();
        for (float number : numbers) {
            out.add(FloatNBT.valueOf(number));
        }
        return out;
    }
}
