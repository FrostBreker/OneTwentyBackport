package fr.frostbreker.onetwenty.trim;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.client.gui.DialogTexts;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.Style;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.Optional;

public final class ArmorTrim {
    private final TrimPattern pattern;
    private final TrimMaterial material;

    public ArmorTrim(TrimPattern pattern, TrimMaterial material) {
        this.pattern = pattern;
        this.material = material;
    }

    public TrimPattern pattern() {
        return this.pattern;
    }

    public TrimMaterial material() {
        return this.material;
    }

    public static final String TAG_TRIM = "Trim";
    public static final String TAG_PATTERN = "pattern";
    public static final String TAG_MATERIAL = "material";

    public static Optional<ArmorTrim> getTrim(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return Optional.empty();
        }
        CompoundNBT tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_TRIM, 10)) {
            return Optional.empty();
        }
        CompoundNBT trimTag = tag.getCompound(TAG_TRIM);
        TrimPattern pattern = TrimPattern.byId(trimTag.getString(TAG_PATTERN));
        TrimMaterial material = TrimMaterial.byId(trimTag.getString(TAG_MATERIAL));
        if (pattern == null || material == null) {
            return Optional.empty();
        }
        return Optional.of(new ArmorTrim(pattern, material));
    }

    public static void setTrim(ItemStack stack, ArmorTrim trim) {
        CompoundNBT trimTag = new CompoundNBT();
        trimTag.putString(TAG_PATTERN, trim.pattern().getFullId());
        trimTag.putString(TAG_MATERIAL, trim.material().getFullId());
        stack.getOrCreateTag().put(TAG_TRIM, trimTag);
    }

    public static void appendUpgradeHoverText(ItemStack stack, List<ITextComponent> tooltip) {
        getTrim(stack).ifPresent(trim -> {
            Style colorStyle = Style.EMPTY.withColor(net.minecraft.util.text.Color.fromRgb(trim.material().getColor()));
            tooltip.add(new TranslationTextComponent("item.onetwenty.smithing_template.upgrade").withStyle(TextFormatting.GRAY));
            tooltip.add(new StringTextComponent(" ").append(trim.pattern().getDisplayName().copy().withStyle(colorStyle)));
            tooltip.add(new StringTextComponent(" ").append(trim.material().getDisplayName().copy().withStyle(colorStyle)));
        });
    }
}
