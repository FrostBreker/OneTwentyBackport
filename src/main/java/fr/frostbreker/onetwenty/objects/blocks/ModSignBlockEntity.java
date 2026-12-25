package fr.frostbreker.onetwenty.objects.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class ModSignBlockEntity extends SignBlockEntity {
    public ModSignBlockEntity(BlockPos pos, BlockState blockState) {
        super(pos, blockState);
    }

    @Override
    public BlockEntityType<?> getType() {
        return ModBlockEntities.SIGN_BLOCK_ENTITIES.get();
    }

    /** The game takes the shape of collisions, which a sign does not have: then it may vanish when the player looks along an axis. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(this.worldPosition);
    }
}
