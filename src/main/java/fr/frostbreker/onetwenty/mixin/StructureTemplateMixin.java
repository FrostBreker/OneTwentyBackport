package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.world.archaeology.CappedProcessor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.gen.feature.template.PlacementSettings;
import net.minecraft.world.gen.feature.template.StructureProcessor;
import net.minecraft.world.gen.feature.template.Template;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Runs the capped processors once all the template's blocks are processed (1.20 finalizeProcessing).
 * The target is the Forge overload (with the template), which keeps its name at runtime: hence remap = false.
 */
@Mixin(Template.class)
public abstract class StructureTemplateMixin {
    @Inject(method = "processBlockInfos(Lnet/minecraft/world/IWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/gen/feature/template/PlacementSettings;Ljava/util/List;Lnet/minecraft/world/gen/feature/template/Template;)Ljava/util/List;",
            at = @At("RETURN"), remap = false)
    private static void onetwenty$finalizeCapped(IWorld level, BlockPos offset, BlockPos pos, PlacementSettings settings,
                                                 List<Template.BlockInfo> infos, Template template,
                                                 CallbackInfoReturnable<List<Template.BlockInfo>> cir) {
        for (StructureProcessor processor : settings.getProcessors()) {
            if (processor instanceof CappedProcessor) {
                ((CappedProcessor) processor).finalizeProcessing(level, offset, pos, cir.getReturnValue(), settings);
            }
        }
    }
}
