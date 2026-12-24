package fr.frostbreker.onetwenty.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import fr.frostbreker.onetwenty.client.SignText;
import fr.frostbreker.onetwenty.sign.Signs;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Writes the text on the back. The game does it for the front. */
@Mixin(SignRenderer.class)
public abstract class SignRendererMixin {
    @Inject(method = "render(Lnet/minecraft/world/level/block/entity/SignBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At("TAIL"))
    private void onetwenty$renderBack(SignBlockEntity sign, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay, CallbackInfo info) {
        if (!Signs.hasText(sign, false)) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Vector3f.YP.rotationDegrees(-Signs.rotation(sign.getBlockState())));
        if (!(sign.getBlockState().getBlock() instanceof StandingSignBlock)) {
            poseStack.translate(0.0D, -0.3125D, -0.4375D);
        }
        poseStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
        poseStack.translate(0.0D, 0.33333334D, 0.046666667D);
        poseStack.scale(0.010416667F, -0.010416667F, 0.010416667F);
        SignText.render(sign, false, poseStack, buffers, light);
        poseStack.popPose();
    }
}
