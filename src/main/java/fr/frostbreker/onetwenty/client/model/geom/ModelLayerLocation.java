package fr.frostbreker.onetwenty.client.model.geom;

import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Names a model layer. Layers are registered once on the client and baked on demand. */
public final class ModelLayerLocation {
    private static final Map<ModelLayerLocation, Supplier<LayerDefinition>> LAYERS = new HashMap<>();

    private final ResourceLocation model;
    private final String layer;

    public ModelLayerLocation(ResourceLocation model, String layer) {
        this.model = model;
        this.layer = layer;
    }

    public static void register(ModelLayerLocation location, Supplier<LayerDefinition> definition) {
        LAYERS.put(location, definition);
    }

    public static ModelPart bake(ModelLayerLocation location) {
        Supplier<LayerDefinition> definition = LAYERS.get(location);
        if (definition == null) {
            throw new IllegalArgumentException("No model layer registered for " + location);
        }
        return definition.get().bakeRoot();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof ModelLayerLocation)) {
            return false;
        }
        ModelLayerLocation that = (ModelLayerLocation) other;
        return this.model.equals(that.model) && this.layer.equals(that.layer);
    }

    @Override
    public int hashCode() {
        return 31 * this.model.hashCode() + this.layer.hashCode();
    }

    @Override
    public String toString() {
        return this.model + "#" + this.layer;
    }
}
