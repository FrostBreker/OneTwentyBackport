package fr.frostbreker.onetwenty.trim;

import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

/** The trim of a piece of armor. Other mods add their patterns with {@link ArmorTrimApi}. */
public final class ArmorTrim {
    private static final String TAG_TRIM = "Trim";
    public final ResourceLocation pattern;
    public final TrimMaterial material;

    public ArmorTrim(ResourceLocation pattern, TrimMaterial material) {
        this.pattern = pattern;
        this.material = material;
    }

    @Nullable
    public static ArmorTrim of(ItemStack stack) {
        NBTTagCompound tag = stack.getItem() instanceof ItemArmor ? stack.getSubCompound(TAG_TRIM) : null;
        if (tag == null || tag.getString("pattern").isEmpty()) {
            return null;
        }
        TrimMaterial material = TrimMaterial.byId(tag.getString("material"));
        ResourceLocation pattern = new ResourceLocation(tag.getString("pattern"));
        if (pattern.getNamespace().equals("minecraft")) {
            // The commands of the newer versions name the patterns so.
            pattern = OneTwentyMod.id(pattern.getPath());
        }
        // The anvil of the older versions of the mod made trims without a material.
        return new ArmorTrim(pattern, material == null ? TrimMaterial.IRON : material);
    }

    public void applyTo(ItemStack stack) {
        NBTTagCompound tag = stack.getOrCreateSubCompound(TAG_TRIM);
        tag.setString("pattern", this.pattern.toString());
        tag.setString("material", this.material.getFullId());
    }

    public String getPatternTranslationKey() {
        return patternTranslationKey(this.pattern);
    }

    public static String patternTranslationKey(ResourceLocation pattern) {
        return "trim_pattern." + pattern.getNamespace() + "." + pattern.getPath();
    }

    /** The pattern that a template gives, null when it is not a template of a trim. */
    @Nullable
    public static ResourceLocation patternOf(ItemStack template) {
        if (!template.isEmpty()) {
            for (ArmorTrimApi.TrimPatternEntry entry : ArmorTrimApi.getPatterns()) {
                if (template.getItem() == entry.templateItem().get()) {
                    return entry.id();
                }
            }
        }
        return null;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ArmorTrim && ((ArmorTrim) other).pattern.equals(this.pattern) && ((ArmorTrim) other).material == this.material;
    }

    @Override
    public int hashCode() {
        return this.pattern.hashCode() * 31 + this.material.hashCode();
    }
}
