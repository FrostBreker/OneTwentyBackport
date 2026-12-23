package fr.frostbreker.onetwenty.objects.items;

import fr.frostbreker.onetwenty.entity.custom.ModBoatEntity;
import fr.frostbreker.onetwenty.entity.custom.ModChestBoatEntity;
import net.minecraft.block.DispenserBlock;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ModBoatDispenseBehavior extends DefaultDispenseItemBehavior {
    private final DefaultDispenseItemBehavior defaultDispense = new DefaultDispenseItemBehavior();
    private final ModBoatEntity.Type type;
    private final boolean hasChest;

    public ModBoatDispenseBehavior(ModBoatEntity.Type type, boolean hasChest) {
        this.type = type;
        this.hasChest = hasChest;
    }

    @Override
    public ItemStack execute(IBlockSource source, ItemStack stack) {
        Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
        World level = source.getLevel();
        double x = source.x() + direction.getStepX() * 1.125F;
        double y = source.y() + direction.getStepY() * 1.125F;
        double z = source.z() + direction.getStepZ() * 1.125F;
        BlockPos pos = source.getPos().relative(direction);
        double yOffset;
        if (level.getFluidState(pos).is(FluidTags.WATER)) {
            yOffset = 1.0D;
        } else {
            if (!level.getBlockState(pos).isAir() || !level.getFluidState(pos.below()).is(FluidTags.WATER)) {
                return this.defaultDispense.dispense(source, stack);
            }
            yOffset = 0.0D;
        }

        ModBoatEntity boat = this.hasChest
                ? new ModChestBoatEntity(level, x, y + yOffset, z)
                : new ModBoatEntity(level, x, y + yOffset, z);
        boat.setVariant(this.type);
        boat.yRot = direction.toYRot();
        level.addFreshEntity(boat);
        stack.shrink(1);
        return stack;
    }
}
