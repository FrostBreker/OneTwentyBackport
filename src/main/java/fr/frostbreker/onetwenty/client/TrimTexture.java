package fr.frostbreker.onetwenty.client;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import java.awt.image.BufferedImage;
import java.io.IOException;

/** The gray texture of a trim pattern, painted with the eight colors of a material. */
final class TrimTexture extends AbstractTexture {
    private final ResourceLocation pattern;
    private final String palette;

    private TrimTexture(ResourceLocation pattern, String palette) {
        this.pattern = pattern;
        this.palette = palette;
    }

    /** The texture for this pattern and these colors, made the first time. */
    static ResourceLocation get(ResourceLocation pattern, boolean leggings, String palette) {
        String path = pattern.getPath() + (leggings ? "_leggings" : "");
        ResourceLocation id = OneTwentyMod.id("trims/" + pattern.getNamespace() + "/" + path + "_" + palette);
        if (Minecraft.getMinecraft().getTextureManager().getTexture(id) == null) {
            ResourceLocation source = new ResourceLocation(pattern.getNamespace(), "textures/trims/models/armor/" + path + ".png");
            Minecraft.getMinecraft().getTextureManager().loadTexture(id, new TrimTexture(source, palette));
        }
        return id;
    }

    private static BufferedImage read(IResourceManager manager, ResourceLocation id) throws IOException {
        try (IResource resource = manager.getResource(id)) {
            return TextureUtil.readBufferedImage(resource.getInputStream());
        }
    }

    @Override
    public void loadTexture(IResourceManager manager) throws IOException {
        this.deleteGlTexture();
        BufferedImage gray = read(manager, this.pattern);
        BufferedImage keys = read(manager, OneTwentyMod.id("textures/trims/color_palettes/trim_palette.png"));
        BufferedImage colors = read(manager, OneTwentyMod.id("textures/trims/color_palettes/" + this.palette + ".png"));
        BufferedImage painted = new BufferedImage(gray.getWidth(), gray.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < gray.getWidth(); x++) {
            for (int y = 0; y < gray.getHeight(); y++) {
                int color = gray.getRGB(x, y);
                for (int i = 0; i < keys.getWidth(); i++) {
                    if (color >>> 24 != 0 && (keys.getRGB(i, 0) & 0xFFFFFF) == (color & 0xFFFFFF)) {
                        color = color & 0xFF000000 | colors.getRGB(i, 0) & 0xFFFFFF;
                        break;
                    }
                }
                painted.setRGB(x, y, color);
            }
        }
        TextureUtil.uploadTextureImageAllocate(this.getGlTextureId(), painted, false, false);
    }
}
