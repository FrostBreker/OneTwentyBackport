package fr.frostbreker.onetwenty.objects.items;

import fr.frostbreker.onetwenty.objects.blocks.custom.signs.ModWallHangingSignBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

public class ModHangingSignItem extends StandingAndWallBlockItem {
    public ModHangingSignItem(Block ceilingBlock, Block wallBlock, Properties properties) {
        super(ceilingBlock, wallBlock, properties, Direction.DOWN);
    }

    @Override
    protected boolean canPlace(BlockPlaceContext context, BlockState state) {
        if (state.getBlock() instanceof ModWallHangingSignBlock wallHangingSign) {
            if (!wallHangingSign.canPlace(state, context.getLevel(), context.getClickedPos())) {
                return false;
            }
        }
        return super.canPlace(context, state);
    }

    @Nullable
    @Override
    protected BlockState getPlacementState(BlockPlaceContext context) {
        Direction clickedFace = context.getClickedFace();
        if (clickedFace == Direction.DOWN) {
            BlockState ceilingState = this.getBlock().getStateForPlacement(context);
            if (ceilingState != null && this.canPlace(context, ceilingState)) {
                return ceilingState;
            }
        }
        return super.getPlacementState(context);
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state) {
        boolean flag = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        if (!level.isClientSide && !flag && player != null) {
            if (level.getBlockEntity(pos) instanceof SignBlockEntity signBlockEntity) {
                player.openTextEdit(signBlockEntity);
            }
        }
        return flag;
    }
}
