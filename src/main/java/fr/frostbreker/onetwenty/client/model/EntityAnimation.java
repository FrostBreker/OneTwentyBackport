package fr.frostbreker.onetwenty.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.math.MathHelper;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * A keyframe animation of a model, read from {@code assets/onetwenty/animations}. A frame is written
 * {@code [seconds, x, y, z]}, with a fifth value for a smooth curve instead of a straight line.
 */
public final class EntityAnimation {
    private final float length;
    private final boolean loop;
    private final List<Channel> channels = new ArrayList<>();

    private EntityAnimation(JsonObject json) {
        this.length = json.get("length").getAsFloat();
        this.loop = json.has("loop");
        for (Map.Entry<String, JsonElement> bone : json.getAsJsonObject("bones").entrySet()) {
            for (Map.Entry<String, JsonElement> channel : bone.getValue().getAsJsonObject().entrySet()) {
                this.channels.add(new Channel(bone.getKey(), channel.getKey(), channel.getValue().getAsJsonArray()));
            }
        }
    }

    /** Reads all the animations of an entity. */
    public static Map<String, EntityAnimation> load(String entity) {
        Map<String, EntityAnimation> animations = new HashMap<>();
        try (InputStream stream = EntityAnimation.class.getResourceAsStream("/assets/onetwenty/animations/" + entity + ".json");
             Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, JsonElement> entry : new JsonParser().parse(reader).getAsJsonObject().entrySet()) {
                animations.put(entry.getKey(), new EntityAnimation(entry.getValue().getAsJsonObject()));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the animations of " + entity, e);
        }
        return animations;
    }

    /** Moves the parts from their present place. The parts that the model does not have are left out. */
    public void apply(Function<String, AnimatedPart> parts, long milliseconds, float strength) {
        float seconds = milliseconds / 1000.0F;
        if (this.loop) {
            seconds %= this.length;
        }
        for (Channel channel : this.channels) {
            AnimatedPart part = parts.apply(channel.bone);
            if (part != null) {
                channel.apply(part, seconds, strength);
            }
        }
    }

    private static final class Channel {
        private final String bone;
        private final String kind;
        private final float[] times;
        private final float[][] values;
        private final boolean[] smooth;

        private Channel(String bone, String kind, JsonArray frames) {
            this.bone = bone;
            this.kind = kind;
            this.times = new float[frames.size()];
            this.values = new float[frames.size()][3];
            this.smooth = new boolean[frames.size()];
            for (int i = 0; i < frames.size(); i++) {
                JsonArray frame = frames.get(i).getAsJsonArray();
                this.times[i] = frame.get(0).getAsFloat();
                this.smooth[i] = frame.size() > 4;
                for (int axis = 0; axis < 3; axis++) {
                    float value = frame.get(axis + 1).getAsFloat();
                    if (kind.equals("rotation")) {
                        value *= (float) Math.PI / 180.0F;
                    } else if (kind.equals("scale")) {
                        value -= 1.0F;
                    } else if (axis == 1) {
                        value = -value;
                    }
                    this.values[i][axis] = value;
                }
            }
        }

        private void apply(AnimatedPart part, float seconds, float strength) {
            int next = 0;
            while (next < this.times.length && this.times[next] < seconds) {
                next++;
            }
            int from = Math.max(0, next - 1);
            next = Math.min(this.times.length - 1, next);
            float span = this.times[next] - this.times[from];
            float progress = span > 0.0F ? MathHelper.clamp((seconds - this.times[from]) / span, 0.0F, 1.0F) : 0.0F;
            float x = this.value(0, from, next, progress) * strength;
            float y = this.value(1, from, next, progress) * strength;
            float z = this.value(2, from, next, progress) * strength;
            if (this.kind.equals("rotation")) {
                part.rotateAngleX += x;
                part.rotateAngleY += y;
                part.rotateAngleZ += z;
            } else if (this.kind.equals("scale")) {
                part.scaleX += x;
                part.scaleY += y;
                part.scaleZ += z;
            } else {
                part.rotationPointX += x;
                part.rotationPointY += y;
                part.rotationPointZ += z;
            }
        }

        private float value(int axis, int from, int next, float progress) {
            float start = this.values[from][axis];
            float end = this.values[next][axis];
            if (!this.smooth[next]) {
                return start + (end - start) * progress;
            }
            float before = this.values[Math.max(0, from - 1)][axis];
            float after = this.values[Math.min(this.values.length - 1, next + 1)][axis];
            return 0.5F * (2.0F * start + (end - before) * progress
                    + (2.0F * before - 5.0F * start + 4.0F * end - after) * progress * progress
                    + (3.0F * start - before - 3.0F * end + after) * progress * progress * progress);
        }
    }
}
