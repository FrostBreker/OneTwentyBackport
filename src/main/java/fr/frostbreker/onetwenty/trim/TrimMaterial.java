package fr.frostbreker.onetwenty.trim;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

public enum TrimMaterial {
    QUARTZ("quartz", Items.QUARTZ, 0xE3D4C4),
    IRON("iron", Items.IRON_INGOT, 0xECECEC),
    NETHERITE("netherite", Items.NETHERITE_INGOT, 0x625859),
    REDSTONE("redstone", Items.REDSTONE, 0x971607),
    COPPER("copper", Items.COPPER_INGOT, 0xB4684D),
    GOLD("gold", Items.GOLD_INGOT, 0xDEB12D),
    EMERALD("emerald", Items.EMERALD, 0x11A036),
    DIAMOND("diamond", Items.DIAMOND, 0x6EECD2),
    LAPIS("lapis", Items.LAPIS_LAZULI, 0x416E97),
    AMETHYST("amethyst", Items.AMETHYST_SHARD, 0x9A5CC6),
    /** The resin brick of OneTwentyOne Backport. */
    RESIN("resin", null, 0xFC7812);

    private final String id;
    @Nullable
    private final Item ingredient;
    private final int color;

    TrimMaterial(String id, @Nullable Item ingredient, int color) {
        this.id = id;
        this.ingredient = ingredient;
        this.color = color;
    }

    public String getId() {
        return this.id;
    }

    public String getFullId() {
        return OneTwentyMod.MOD_ID + ":" + this.id;
    }

    /** @return the item, which is air when the mod that adds it is not there */
    public Item getIngredient() {
        return this.ingredient != null ? this.ingredient : ForgeRegistries.ITEMS.getValue(new ResourceLocation("onetwentyone", this.id + "_brick"));
    }

    public int getColor() {
        return this.color;
    }

    public float r() {
        return ((this.color >> 16) & 0xFF) / 255.0F;
    }

    public float g() {
        return ((this.color >> 8) & 0xFF) / 255.0F;
    }

    public float b() {
        return (this.color & 0xFF) / 255.0F;
    }

    public Component getDisplayName() {
        return new TranslatableComponent("trim_material.onetwenty." + this.id);
    }

    @Nullable
    public static TrimMaterial fromIngredient(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (TrimMaterial material : values()) {
            if (stack.is(material.getIngredient())) {
                return material;
            }
        }
        return null;
    }

    @Nullable
    public static TrimMaterial byId(String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        String normalized = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        for (TrimMaterial material : values()) {
            if (material.id.equals(normalized)) {
                return material;
            }
        }
        return null;
    }
}
