package fr.frostbreker.onetwenty.trim;

import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class TrimPattern {
    private static final Map<String, TrimPattern> BUILTIN = new ConcurrentHashMap<>();
    private static final List<TrimPattern> BUILTIN_LIST = new ArrayList<>();

    public static final TrimPattern COAST = registerBuiltin("coast", ModItems.COAST_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern DUNE = registerBuiltin("dune", ModItems.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern EYE = registerBuiltin("eye", ModItems.EYE_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern HOST = registerBuiltin("host", ModItems.HOST_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern RAISER = registerBuiltin("raiser", ModItems.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern RIB = registerBuiltin("rib", ModItems.RIB_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern SENTRY = registerBuiltin("sentry", ModItems.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern SHAPER = registerBuiltin("shaper", ModItems.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern SILENCE = registerBuiltin("silence", ModItems.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern SNOUT = registerBuiltin("snout", ModItems.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern SPIRE = registerBuiltin("spire", ModItems.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern TIDE = registerBuiltin("tide", ModItems.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern VEX = registerBuiltin("vex", ModItems.VEX_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern WARD = registerBuiltin("ward", ModItems.WARD_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern WAYFINDER = registerBuiltin("wayfinder", ModItems.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE);
    public static final TrimPattern WILD = registerBuiltin("wild", ModItems.WILD_ARMOR_TRIM_SMITHING_TEMPLATE);

    private final String namespace;
    private final String id;
    private final Supplier<? extends Item> templateItem;
    private final ResourceLocation armorTexture;
    private final ResourceLocation leggingsTexture;

    private TrimPattern(String namespace, String id, Supplier<? extends Item> templateItem) {
        this.namespace = namespace;
        this.id = id;
        this.templateItem = templateItem;
        this.armorTexture = new ResourceLocation(namespace, "textures/trims/models/armor/" + id + ".png");
        this.leggingsTexture = new ResourceLocation(namespace, "textures/trims/models/armor/" + id + "_leggings.png");
    }

    private static TrimPattern registerBuiltin(String id, Supplier<? extends Item> templateItem) {
        TrimPattern p = new TrimPattern(OneTwentyMod.MOD_ID, id, templateItem);
        BUILTIN.put(id, p);
        BUILTIN_LIST.add(p);
        return p;
    }

    public static TrimPattern[] values() {
        List<TrimPattern> all = new ArrayList<>(BUILTIN_LIST);
        for (ArmorTrimApi.TrimPatternEntry ext : ArmorTrimApi.getPatterns()) {
            all.add(new TrimPattern(ext.id().getNamespace(), ext.id().getPath(), ext.templateItem()));
        }
        return all.toArray(new TrimPattern[0]);
    }

    public String getId() { return this.id; }
    public String getFullId() { return this.namespace + ":" + this.id; }
    public Item getTemplateItem() { return this.templateItem.get(); }
    public ResourceLocation getArmorTexture(boolean leggings) { return leggings ? this.leggingsTexture : this.armorTexture; }
    public ITextComponent getDisplayName() { return new TranslationTextComponent("trim_pattern." + this.namespace + "." + this.id); }

    @Nullable
    public static TrimPattern fromTemplate(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (TrimPattern pattern : BUILTIN_LIST) {
            if (stack.getItem() == pattern.getTemplateItem()) return pattern;
        }
        for (ArmorTrimApi.TrimPatternEntry ext : ArmorTrimApi.getPatterns()) {
            Item item = ext.templateItem().get();
            if (item != null && stack.getItem() == item) {
                return new TrimPattern(ext.id().getNamespace(), ext.id().getPath(), ext.templateItem());
            }
        }
        return null;
    }

    @Nullable
    public static TrimPattern byId(String id) {
        if (id == null || id.isEmpty()) return null;
        String normalized = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        TrimPattern builtin = BUILTIN.get(normalized);
        if (builtin != null) return builtin;
        for (ArmorTrimApi.TrimPatternEntry ext : ArmorTrimApi.getPatterns()) {
            if (ext.id().toString().equals(id) || ext.id().getPath().equals(normalized)) {
                return new TrimPattern(ext.id().getNamespace(), ext.id().getPath(), ext.templateItem());
            }
        }
        return null;
    }
}
