package fr.frostbreker.onetwenty.client;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.trim.ArmorTrim;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.ItemLayerModel;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nullable;
import javax.vecmath.Matrix4f;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Draws the trim over the icon of a piece of armor. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID, value = Side.CLIENT)
public final class TrimmedItemModels {
    private static final String[] PIECES = {"boots", "leggings", "chestplate", "helmet"};
    private static final String[] PALETTES = {"quartz", "iron", "netherite", "redstone", "copper", "gold", "emerald", "diamond", "lapis", "amethyst", "resin",
            "iron_darker", "gold_darker", "diamond_darker", "netherite_darker", "copper_darker"};
    private static final Map<String, List<BakedQuad>> OVERLAYS = new HashMap<>();

    private TrimmedItemModels() {
    }

    private static ResourceLocation sprite(String piece, String palette) {
        return OneTwentyMod.id("item/trims/" + piece + "_trim_" + palette);
    }

    @SubscribeEvent
    public static void onStitch(TextureStitchEvent.Pre event) {
        for (String piece : PIECES) {
            for (String palette : PALETTES) {
                event.getMap().registerSprite(sprite(piece, palette));
            }
        }
    }

    @SubscribeEvent
    public static void onBake(ModelBakeEvent event) {
        OVERLAYS.clear();
        for (String piece : PIECES) {
            for (String palette : PALETTES) {
                IBakedModel overlay = new ItemLayerModel(ImmutableList.of(sprite(piece, palette)))
                        .bake(TRSRTransformation.identity(), DefaultVertexFormats.ITEM, ModelLoader.defaultTextureGetter());
                List<BakedQuad> quads = new ArrayList<>();
                for (BakedQuad quad : overlay.getQuads(null, null, 0L)) {
                    // The color of leather armor does not reach the trim.
                    quads.add(new BakedQuad(quad.getVertexData(), -1, quad.getFace(), quad.getSprite(), quad.shouldApplyDiffuseLighting(), quad.getFormat()));
                }
                OVERLAYS.put(piece + palette, quads);
            }
        }
        for (Item item : ForgeRegistries.ITEMS) {
            ModelResourceLocation id = new ModelResourceLocation(item.getRegistryName(), "inventory");
            IBakedModel model = item instanceof ItemArmor && ((ItemArmor) item).armorType.getIndex() < PIECES.length ? event.getModelRegistry().getObject(id) : null;
            if (model != null) {
                event.getModelRegistry().putObject(id, new Trimmable(model, PIECES[((ItemArmor) item).armorType.getIndex()]));
            }
        }
    }

    /** The model of the armor, which picks another one for a trimmed stack. */
    private static final class Trimmable extends BakedModelWrapper<IBakedModel> {
        private final ItemOverrideList overrides;

        private Trimmable(IBakedModel model, String piece) {
            super(model);
            this.overrides = new ItemOverrideList(ImmutableList.of()) {
                @Override
                public IBakedModel handleItemState(IBakedModel self, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity) {
                    IBakedModel armor = model.getOverrides().handleItemState(model, stack, world, entity);
                    ArmorTrim trim = ArmorTrim.of(stack);
                    List<BakedQuad> overlay = trim == null ? null : OVERLAYS.get(piece + trim.material.getPalette(stack));
                    return overlay == null ? armor : new Trimmed(armor, overlay);
                }
            };
        }

        @Override
        public ItemOverrideList getOverrides() {
            return this.overrides;
        }
    }

    private static final class Trimmed extends BakedModelWrapper<IBakedModel> {
        private final List<BakedQuad> overlay;

        private Trimmed(IBakedModel armor, List<BakedQuad> overlay) {
            super(armor);
            this.overlay = overlay;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
            List<BakedQuad> quads = super.getQuads(state, side, rand);
            if (side != null) {
                return quads;
            }
            List<BakedQuad> all = new ArrayList<>(quads);
            all.addAll(this.overlay);
            return all;
        }

        @Override
        public Pair<? extends IBakedModel, Matrix4f> handlePerspective(net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType type) {
            return Pair.of(this, super.handlePerspective(type).getRight());
        }
    }
}
