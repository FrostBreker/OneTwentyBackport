package fr.frostbreker.onetwenty.mixin;

import net.minecraft.block.SkullBlock;
import net.minecraft.client.renderer.entity.model.GenericHeadModel;
import net.minecraft.client.renderer.tileentity.SkullTileEntityRenderer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(SkullTileEntityRenderer.class)
public interface SkullTileEntityRendererAccessor {
    @Accessor("MODEL_BY_TYPE")
    static Map<SkullBlock.ISkullType, GenericHeadModel> onetwenty$getModels() {
        throw new AssertionError();
    }

    @Accessor("SKIN_BY_TYPE")
    static Map<SkullBlock.ISkullType, ResourceLocation> onetwenty$getSkins() {
        throw new AssertionError();
    }
}
