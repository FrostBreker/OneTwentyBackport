package fr.frostbreker.onetwenty.mixin;

import fr.frostbreker.onetwenty.world.archaeology.CappedProcessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Runs the capped processors once all the template's blocks are processed (1.20 finalizeProcessing).
 * The target is the Forge overload (with the template), which keeps its name at runtime: hence remap = false.
 */
@Mixin(StructureTemplate.class)
public abstract class StructureTemplateMixin {
    @Inject(method = "processBlockInfos(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructurePlaceSettings;Ljava/util/List;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;)Ljava/util/List;",
            at = @At("RETURN"), remap = false)
    private static void onetwenty$finalizeCapped(LevelAccessor level, BlockPos offset, BlockPos pos, StructurePlaceSettings settings,
                                                 List<StructureTemplate.StructureBlockInfo> infos, StructureTemplate template,
                                                 CallbackInfoReturnable<List<StructureTemplate.StructureBlockInfo>> cir) {
        for (StructureProcessor processor : settings.getProcessors()) {
            if (processor instanceof CappedProcessor capped) {
                capped.finalizeProcessing(level, offset, pos, cir.getReturnValue(), settings);
            }
        }
    }
}
