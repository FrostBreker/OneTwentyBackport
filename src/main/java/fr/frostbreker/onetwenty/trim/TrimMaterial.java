package fr.frostbreker.onetwenty.trim;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tags.ITag;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

import javax.annotation.Nullable;

public enum TrimMaterial {
    QUARTZ("quartz", Items.QUARTZ, null, 0xE3D4C4),
    IRON("iron", Items.IRON_INGOT, null, 0xECECEC),
    NETHERITE("netherite", Items.NETHERITE_INGOT, null, 0x625859),
    REDSTONE("redstone", Items.REDSTONE, null, 0x971607),
    COPPER("copper", null, new ResourceLocation("forge", "ingots/copper"), 0xB4684D),
    GOLD("gold", Items.GOLD_INGOT, null, 0xDEB12D),
    EMERALD("emerald", Items.EMERALD, null, 0x11A036),
    DIAMOND("diamond", Items.DIAMOND, null, 0x6EECD2),
    LAPIS("lapis", Items.LAPIS_LAZULI, null, 0x416E97),
    AMETHYST("amethyst", null, new ResourceLocation("forge", "gems/amethyst"), 0x9A5CC6),
    /** The resin brick of OneTwentyOne Backport. */
    RESIN("resin", null, new ResourceLocation("onetwentyone", "trim_resin"), 0xFC7812);

    private final String id;
    @Nullable private final Item ingredient;
    @Nullable private final ResourceLocation tagId;
    private final int color;

    TrimMaterial(String id, @Nullable Item ingredient, @Nullable ResourceLocation tagId, int color) {
        this.id = id;
        this.ingredient = ingredient;
        this.tagId = tagId;
        this.color = color;
    }

    public String getId() { return this.id; }
    public String getFullId() { return OneTwentyMod.MOD_ID + ":" + this.id; }
    @Nullable public Item getIngredient() { return this.ingredient; }
    public int getColor() { return this.color; }
    public float r() { return ((this.color >> 16) & 0xFF) / 255.0F; }
    public float g() { return ((this.color >> 8) & 0xFF) / 255.0F; }
    public float b() { return (this.color & 0xFF) / 255.0F; }
    public ITextComponent getDisplayName() { return new TranslationTextComponent("trim_material.onetwenty." + this.id); }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (this.ingredient != null && stack.getItem() == this.ingredient) return true;
        if (this.tagId != null) {
            ITag<Item> tag = ItemTags.getAllTags().getTag(this.tagId);
            if (tag != null && tag.contains(stack.getItem())) return true;
            ResourceLocation rl = stack.getItem().getRegistryName();
            if (rl != null) {
                String path = rl.getPath();
                if (this == COPPER && path.equals("copper_ingot")) return true;
                if (this == AMETHYST && path.equals("amethyst_shard")) return true;
            }
        }
        return false;
    }

    @Nullable
    public static TrimMaterial fromIngredient(ItemStack stack) {
        if (stack.isEmpty()) return null;
        for (TrimMaterial material : values()) {
            if (material.matches(stack)) return material;
        }
        return null;
    }

    @Nullable
    public static TrimMaterial byId(String id) {
        if (id == null || id.isEmpty()) return null;
        String normalized = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        for (TrimMaterial material : values()) {
            if (material.id.equals(normalized)) return material;
        }
        return null;
    }
}
