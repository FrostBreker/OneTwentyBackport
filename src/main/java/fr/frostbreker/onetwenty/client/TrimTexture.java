package fr.frostbreker.onetwenty.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.trim.ArmorTrim;
import fr.frostbreker.onetwenty.trim.TrimMaterial;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** The gray texture of a trim pattern, painted with the eight colors of a material. */
public final class TrimTexture extends AbstractTexture {
    private static final Map<ResourceLocation, TrimTexture> TEXTURES = new HashMap<>();

    private final ResourceLocation pattern;
    private final String palette;

    private TrimTexture(ResourceLocation pattern, String palette) {
        this.pattern = pattern;
        this.palette = palette;
    }

    /** The texture for this trim on this armor, made the first time. */
    public static ResourceLocation get(ArmorTrim trim, ArmorItem armor, boolean leggings) {
        ResourceLocation pattern = trim.pattern().getArmorTexture(leggings);
        String palette = palette(trim.material(), armor.getMaterial());
        ResourceLocation id = new ResourceLocation(pattern.getNamespace(), pattern.getPath().replace(".png", "_" + palette));
        if (!TEXTURES.containsKey(id)) {
            TrimTexture texture = new TrimTexture(pattern, palette);
            TEXTURES.put(id, texture);
            Minecraft.getInstance().getTextureManager().register(id, texture);
        }
        return id;
    }

    /** A material on armor of the same material is drawn darker, so that it can be seen. */
    private static String palette(TrimMaterial trim, ArmorMaterial armor) {
        boolean same = trim == TrimMaterial.IRON && armor == ArmorMaterials.IRON || trim == TrimMaterial.GOLD && armor == ArmorMaterials.GOLD
                || trim == TrimMaterial.DIAMOND && armor == ArmorMaterials.DIAMOND || trim == TrimMaterial.NETHERITE && armor == ArmorMaterials.NETHERITE
                || trim == TrimMaterial.COPPER && armor.getName().equals("onetwentyone:copper");
        return trim.getId() + (same ? "_darker" : "");
    }

    /** The models of the armor of the game change with the material of the trim. */
    public static void registerItemProperty() {
        ResourceLocation id = new ResourceLocation(OneTwentyMod.MOD_ID, "trim_type");
        for (Item item : ForgeRegistries.ITEMS) {
            if (item instanceof ArmorItem) {
                ItemProperties.register(item, id, (stack, level, entity, seed) -> trimType(stack));
            }
        }
    }

    private static float trimType(ItemStack stack) {
        return ArmorTrim.getTrim(stack).map(trim -> (trim.material().ordinal() + 1) / 10.0F).orElse(0.0F);
    }

    private static NativeImage read(ResourceManager manager, ResourceLocation id) throws IOException {
        try (Resource resource = manager.getResource(id)) {
            return NativeImage.read(resource.getInputStream());
        }
    }

    private static ResourceLocation palettePath(String name) {
        return new ResourceLocation(OneTwentyMod.MOD_ID, "textures/trims/color_palettes/" + name + ".png");
    }

    @Override
    public void load(ResourceManager manager) throws IOException {
        NativeImage image = read(manager, this.pattern);
        try (NativeImage keys = read(manager, palettePath("trim_palette")); NativeImage colors = read(manager, palettePath(this.palette))) {
            for (int x = 0; x < image.getWidth(); x++) {
                for (int y = 0; y < image.getHeight(); y++) {
                    int color = image.getPixelRGBA(x, y);
                    for (int i = 0; i < keys.getWidth(); i++) {
                        if (color >>> 24 != 0 && (keys.getPixelRGBA(i, 0) & 0xFFFFFF) == (color & 0xFFFFFF)) {
                            image.setPixelRGBA(x, y, color & 0xFF000000 | colors.getPixelRGBA(i, 0) & 0xFFFFFF);
                            break;
                        }
                    }
                }
            }
        } catch (IOException e) {
            image.close();
            throw e;
        }
        if (RenderSystem.isOnRenderThreadOrInit()) {
            this.upload(image);
        } else {
            RenderSystem.recordRenderCall(() -> this.upload(image));
        }
    }

    private void upload(NativeImage image) {
        TextureUtil.prepareImage(this.getId(), 0, image.getWidth(), image.getHeight());
        image.upload(0, 0, 0, 0, 0, image.getWidth(), image.getHeight(), false, false, false, true);
    }
}
