package fr.frostbreker.onetwenty.trim;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.function.Supplier;

public enum TrimPattern {
    COAST("coast", ModItems.COAST_ARMOR_TRIM_SMITHING_TEMPLATE),
    DUNE("dune", ModItems.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE),
    EYE("eye", ModItems.EYE_ARMOR_TRIM_SMITHING_TEMPLATE),
    HOST("host", ModItems.HOST_ARMOR_TRIM_SMITHING_TEMPLATE),
    RAISER("raiser", ModItems.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE),
    RIB("rib", ModItems.RIB_ARMOR_TRIM_SMITHING_TEMPLATE),
    SENTRY("sentry", ModItems.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE),
    SHAPER("shaper", ModItems.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE),
    SILENCE("silence", ModItems.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE),
    SNOUT("snout", ModItems.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE),
    SPIRE("spire", ModItems.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE),
    TIDE("tide", ModItems.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE),
    VEX("vex", ModItems.VEX_ARMOR_TRIM_SMITHING_TEMPLATE),
    WARD("ward", ModItems.WARD_ARMOR_TRIM_SMITHING_TEMPLATE),
    WAYFINDER("wayfinder", ModItems.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE),
    WILD("wild", ModItems.WILD_ARMOR_TRIM_SMITHING_TEMPLATE);

    private final String id;
    private final Supplier<Item> templateItem;
    private final ResourceLocation armorTexture;
    private final ResourceLocation leggingsTexture;

    TrimPattern(String id, Supplier<Item> templateItem) {
        this.id = id;
        this.templateItem = templateItem;
        this.armorTexture = new ResourceLocation(OneTwentyMod.MOD_ID, "textures/trims/models/armor/" + id + ".png");
        this.leggingsTexture = new ResourceLocation(OneTwentyMod.MOD_ID, "textures/trims/models/armor/" + id + "_leggings.png");
    }

    public String getId() {
        return this.id;
    }

    public String getFullId() {
        return OneTwentyMod.MOD_ID + ":" + this.id;
    }

    public Item getTemplateItem() {
        return this.templateItem.get();
    }

    public ResourceLocation getArmorTexture(boolean leggings) {
        return leggings ? this.leggingsTexture : this.armorTexture;
    }

    public Component getDisplayName() {
        return Component.translatable("trim_pattern.onetwenty." + this.id);
    }

    @Nullable
    public static TrimPattern fromTemplate(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (TrimPattern pattern : values()) {
            if (stack.is(pattern.getTemplateItem())) {
                return pattern;
            }
        }
        return null;
    }

    @Nullable
    public static TrimPattern byId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        String normalized = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        for (TrimPattern pattern : values()) {
            if (pattern.id.equals(normalized)) {
                return pattern;
            }
        }
        return null;
    }
}
