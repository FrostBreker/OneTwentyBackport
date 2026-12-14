package fr.frostbreker.onetwenty.trim;

import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

public record ArmorTrim(TrimPattern pattern, TrimMaterial material) {
    public static final String TAG_TRIM = "Trim";
    public static final String TAG_PATTERN = "pattern";
    public static final String TAG_MATERIAL = "material";

    public static Optional<ArmorTrim> getTrim(ItemStack stack) {
        if (stack.isEmpty() || !stack.hasTag()) {
            return Optional.empty();
        }
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_TRIM, 10)) {
            return Optional.empty();
        }
        CompoundTag trimTag = tag.getCompound(TAG_TRIM);
        TrimPattern pattern = TrimPattern.byId(trimTag.getString(TAG_PATTERN));
        TrimMaterial material = TrimMaterial.byId(trimTag.getString(TAG_MATERIAL));
        if (pattern == null || material == null) {
            return Optional.empty();
        }
        return Optional.of(new ArmorTrim(pattern, material));
    }

    public static void setTrim(ItemStack stack, ArmorTrim trim) {
        CompoundTag trimTag = new CompoundTag();
        trimTag.putString(TAG_PATTERN, trim.pattern().getFullId());
        trimTag.putString(TAG_MATERIAL, trim.material().getFullId());
        stack.getOrCreateTag().put(TAG_TRIM, trimTag);
    }

    public static void appendUpgradeHoverText(ItemStack stack, List<Component> tooltip) {
        getTrim(stack).ifPresent(trim -> {
            Style colorStyle = Style.EMPTY.withColor(trim.material().getColor());
            tooltip.add(new TranslatableComponent("item.onetwenty.smithing_template.upgrade").withStyle(ChatFormatting.GRAY));
            tooltip.add(new TextComponent(" ").append(trim.pattern().getDisplayName().copy().withStyle(colorStyle)));
            tooltip.add(new TextComponent(" ").append(trim.material().getDisplayName().copy().withStyle(colorStyle)));
        });
    }
}
