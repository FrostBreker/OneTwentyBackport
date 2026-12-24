package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.objects.blocks.SuspiciousBlockEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.entity.item.FallingBlockEntity;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.Random;

public class SuspiciousBlock extends FallingBlock implements ITileEntityProvider {
    public static final IntegerProperty DUSTED = IntegerProperty.create("dusted", 0, 3);

    private final Block turnsInto;
    private final java.util.function.Supplier<SoundEvent> brushSound;
    private final java.util.function.Supplier<SoundEvent> brushCompletedSound;

    public SuspiciousBlock(Block turnsInto, AbstractBlock.Properties properties,
                           java.util.function.Supplier<SoundEvent> brushSound, java.util.function.Supplier<SoundEvent> brushCompletedSound) {
        super(properties);
        this.turnsInto = turnsInto;
        this.brushSound = brushSound;
        this.brushCompletedSound = brushCompletedSound;
        this.registerDefaultState(this.stateDefinition.any().setValue(DUSTED, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(DUSTED);
    }

    @Override
    public void onPlace(BlockState state, World level, BlockPos pos, BlockState oldState, boolean isMoving) {
        level.getBlockTicks().scheduleTick(pos, this, 2);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  IWorld level, BlockPos currentPos, BlockPos neighborPos) {
        level.getBlockTicks().scheduleTick(currentPos, this, 2);
        return super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        TileEntity be = level.getBlockEntity(pos);
        if (be instanceof SuspiciousBlockEntity) {
            SuspiciousBlockEntity suspicious = (SuspiciousBlockEntity) be;
            suspicious.checkReset();
        }
        if (isFree(level.getBlockState(pos.below())) && pos.getY() >= 0) {
            FallingBlockEntity falling = new FallingBlockEntity(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, state);
            falling.dropItem = false;
            level.addFreshEntity(falling);
        }
    }

    @Override
    public void onBroken(World level, BlockPos pos, FallingBlockEntity fallingBlock) {
        level.levelEvent(2001, pos, Block.getId(fallingBlock.getBlockState()));
    }

    public Block getTurnsInto() {
        return this.turnsInto;
    }

    public SoundEvent getBrushSound() {
        return this.brushSound.get();
    }

    public SoundEvent getBrushCompletedSound() {
        return this.brushCompletedSound.get();
    }

    @Nullable
    @Override
    public TileEntity newBlockEntity(net.minecraft.world.IBlockReader level) {
        return new SuspiciousBlockEntity();
    }
}
