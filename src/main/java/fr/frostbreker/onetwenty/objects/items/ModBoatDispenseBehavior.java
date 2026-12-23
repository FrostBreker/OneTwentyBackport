package fr.frostbreker.onetwenty.objects.items;

import fr.frostbreker.onetwenty.entity.custom.ModBoatEntity;
import fr.frostbreker.onetwenty.entity.custom.ModChestBoatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

public class ModBoatDispenseBehavior extends DefaultDispenseItemBehavior {
    private final DefaultDispenseItemBehavior defaultDispense = new DefaultDispenseItemBehavior();
    private final ModBoatEntity.Type type;
    private final boolean hasChest;

    public ModBoatDispenseBehavior(ModBoatEntity.Type type, boolean hasChest) {
        this.type = type;
        this.hasChest = hasChest;
    }

    @Override
    public ItemStack execute(BlockSource source, ItemStack stack) {
        Direction direction = source.getBlockState().getValue(DispenserBlock.FACING);
        Level level = source.getLevel();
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

        Boat boat;
        if (this.hasChest) {
            ModChestBoatEntity chestBoat = new ModChestBoatEntity(level, x, y + yOffset, z);
            chestBoat.setVariant(this.type);
            boat = chestBoat;
        } else {
            ModBoatEntity modBoat = new ModBoatEntity(level, x, y + yOffset, z);
            modBoat.setVariant(this.type);
            boat = modBoat;
        }
        boat.setYRot(direction.toYRot());
        level.addFreshEntity(boat);
        stack.shrink(1);
        return stack;
    }

    @Override
    protected void playSound(BlockSource source) {
        source.getLevel().levelEvent(1000, source.getPos(), 0);
    }
}
