package fr.frostbreker.onetwenty.display;

import net.minecraft.nbt.NBTTagCompound;

/** What a player sees of a display at one moment. */
public final class DisplayLook {
    public final NBTTagCompound tag;
    public final Placement placement;
    public final float shadowRadius;
    public final float shadowStrength;
    public final int textOpacity;
    public final int background;
    /** Kept by the renderer: the block, the item or the lines of the text. */
    public Object content;

    private DisplayLook(NBTTagCompound tag, Placement placement, float shadowRadius, float shadowStrength, int textOpacity, int background) {
        this.tag = tag;
        this.placement = placement;
        this.shadowRadius = shadowRadius;
        this.shadowStrength = shadowStrength;
        this.textOpacity = textOpacity;
        this.background = background;
    }

    static DisplayLook of(NBTTagCompound tag) {
        Placement placement = DisplayTags.placement(tag.getTag("transformation"));
        return new DisplayLook(tag, placement == null ? Placement.NONE : placement, tag.getFloat("shadow_radius"), tag.getFloat("shadow_strength"),
                tag.getByte("text_opacity"), tag.getInteger("background"));
    }

    /** The look on the way from this one to the next one. The content changes at once. */
    DisplayLook towards(DisplayLook next, float part) {
        if (part >= 1) {
            return next;
        }
        int color = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int from = this.background >>> shift & 255;
            int to = next.background >>> shift & 255;
            color |= Math.round(from + (to - from) * part) << shift;
        }
        DisplayLook look = new DisplayLook(next.tag, this.placement.towards(next.placement, part),
                this.shadowRadius + (next.shadowRadius - this.shadowRadius) * part, this.shadowStrength + (next.shadowStrength - this.shadowStrength) * part,
                this.textOpacity + (int) Math.floor((next.textOpacity - this.textOpacity) * part), color);
        look.content = next.content;
        return look;
    }

    public String billboard() {
        return this.tag.getString("billboard");
    }

    /** The light of the display, or the light of its place when it has none of its own. */
    public int light(int around) {
        if (!this.tag.hasKey("brightness")) {
            return around;
        }
        NBTTagCompound own = this.tag.getCompoundTag("brightness");
        return own.getInteger("block") << 4 | own.getInteger("sky") << 20;
    }
}
