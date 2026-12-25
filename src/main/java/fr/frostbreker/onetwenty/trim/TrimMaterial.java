package fr.frostbreker.onetwenty.trim;

import fr.frostbreker.frostbackport.api.BackportTags;
import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.oredict.OreDictionary;

import javax.annotation.Nullable;
import java.util.Locale;

/** What a trim is made of. */
public enum TrimMaterial {
    QUARTZ(TextFormatting.WHITE),
    IRON(TextFormatting.WHITE),
    NETHERITE(TextFormatting.DARK_GRAY),
    REDSTONE(TextFormatting.DARK_RED),
    COPPER(TextFormatting.GOLD),
    GOLD(TextFormatting.YELLOW),
    EMERALD(TextFormatting.DARK_GREEN),
    DIAMOND(TextFormatting.AQUA),
    LAPIS(TextFormatting.DARK_BLUE),
    AMETHYST(TextFormatting.LIGHT_PURPLE),
    /** The resin brick of One Twenty One Backport. */
    RESIN(TextFormatting.GOLD);

    private static final ResourceLocation NETHERITE_INGOT = new ResourceLocation("netherite", "netherite_ingot");
    private static final ResourceLocation RESIN_BRICK = new ResourceLocation("onetwentyone", "resin_brick");

    private final TextFormatting textColor;

    TrimMaterial(TextFormatting textColor) {
        this.textColor = textColor;
    }

    public String getId() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public String getFullId() {
        return OneTwentyMod.MOD_ID + ":" + this.getId();
    }

    public String getTranslationKey() {
        return "trim_material." + OneTwentyMod.MOD_ID + "." + this.getId();
    }

    /** The nearest color that a text of this version of the game can have. */
    public TextFormatting getTextColor() {
        return this.textColor;
    }

    /** The colors of this trim on a piece of armor: darker when the armor is of the same material. */
    public String getPalette(ItemStack armor) {
        if (!(armor.getItem() instanceof ItemArmor)) {
            return this.getId();
        }
        ItemArmor.ArmorMaterial material = ((ItemArmor) armor.getItem()).getArmorMaterial();
        ResourceLocation id = armor.getItem().getRegistryName();
        boolean same = this == IRON && material == ItemArmor.ArmorMaterial.IRON
                || this == GOLD && material == ItemArmor.ArmorMaterial.GOLD
                || this == DIAMOND && material == ItemArmor.ArmorMaterial.DIAMOND
                || this == COPPER && id != null && id.getPath().startsWith("copper_")
                || this == NETHERITE && id != null && id.getPath().startsWith("netherite_");
        return same ? this.getId() + "_darker" : this.getId();
    }

    private boolean matches(ItemStack stack) {
        Item item = stack.getItem();
        switch (this) {
            case QUARTZ:
                return item == Items.QUARTZ;
            case IRON:
                return item == Items.IRON_INGOT;
            case NETHERITE:
                return isNetheriteIngot(stack);
            case REDSTONE:
                return item == Items.REDSTONE;
            case COPPER:
                return BackportTags.matches(stack, BackportTags.COPPER_INGOTS);
            case GOLD:
                return item == Items.GOLD_INGOT;
            case EMERALD:
                return item == Items.EMERALD;
            case DIAMOND:
                return item == Items.DIAMOND;
            case LAPIS:
                return item == Items.DYE && stack.getMetadata() == 4;
            case RESIN:
                return RESIN_BRICK.equals(item.getRegistryName());
            default:
                return BackportTags.matches(stack, BackportTags.AMETHYST_SHARDS);
        }
    }

    public static boolean isNetheriteIngot(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (NETHERITE_INGOT.equals(stack.getItem().getRegistryName())) {
            return true;
        }
        for (int id : OreDictionary.getOreIDs(stack)) {
            if (OreDictionary.getOreName(id).equals("ingotNetherite")) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    public static TrimMaterial fromIngredient(ItemStack stack) {
        if (!stack.isEmpty()) {
            for (TrimMaterial material : values()) {
                if (material.matches(stack)) {
                    return material;
                }
            }
        }
        return null;
    }

    /** Older versions of the mod saved the name without a namespace and with a capital. */
    @Nullable
    public static TrimMaterial byId(String id) {
        String path = id.substring(id.indexOf(':') + 1);
        for (TrimMaterial material : values()) {
            if (material.name().equalsIgnoreCase(path)) {
                return material;
            }
        }
        return null;
    }
}
