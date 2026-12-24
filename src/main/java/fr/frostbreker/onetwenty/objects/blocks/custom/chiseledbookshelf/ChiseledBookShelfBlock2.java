package fr.frostbreker.onetwenty.objects.blocks.custom.chiseledbookshelf;

import com.google.common.collect.ImmutableList;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ContainerBlock;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.vector.Vector2f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class ChiseledBookShelfBlock2 extends ContainerBlock {
    private static final int MAX_BOOKS_IN_STORAGE = 6;
    public static final int BOOKS_PER_ROW = 3;
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_0_OCCUPIED = BooleanProperty.create("slot_0_occupied");
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_1_OCCUPIED = BooleanProperty.create("slot_1_occupied");
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_2_OCCUPIED = BooleanProperty.create("slot_2_occupied");
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_3_OCCUPIED = BooleanProperty.create("slot_3_occupied");
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_4_OCCUPIED = BooleanProperty.create("slot_4_occupied");
    public static final BooleanProperty CHISELED_BOOKSHELF_SLOT_5_OCCUPIED = BooleanProperty.create("slot_5_occupied");
    public static final List<BooleanProperty> SLOT_OCCUPIED_PROPERTIES = ImmutableList.of(
            CHISELED_BOOKSHELF_SLOT_0_OCCUPIED,
            CHISELED_BOOKSHELF_SLOT_1_OCCUPIED,
            CHISELED_BOOKSHELF_SLOT_2_OCCUPIED,
            CHISELED_BOOKSHELF_SLOT_3_OCCUPIED,
            CHISELED_BOOKSHELF_SLOT_4_OCCUPIED,
            CHISELED_BOOKSHELF_SLOT_5_OCCUPIED
    );

    public ChiseledBookShelfBlock2(AbstractBlock.Properties properties) {
        super(properties);
        BlockState blockstate = this.stateDefinition.any().setValue(HorizontalBlock.FACING, Direction.NORTH);

        for(BooleanProperty booleanproperty : SLOT_OCCUPIED_PROPERTIES) {
            blockstate = blockstate.setValue(booleanproperty, Boolean.valueOf(false));
        }

        this.registerDefaultState(blockstate);
    }

    public BlockRenderType getRenderShape(BlockState p_251274_) {
        return BlockRenderType.MODEL;
    }

    @Override
    public ActionResultType use(BlockState blockState, World world, BlockPos pos, PlayerEntity player, Hand interactionHand, BlockRayTraceResult blockHitResult) {
        TileEntity $$8 = world.getBlockEntity(pos);
        if ($$8 instanceof ChiseledBookShelfBlockEntity2) {
            ChiseledBookShelfBlockEntity2 chiseledbookshelfblockentity2 = (ChiseledBookShelfBlockEntity2) $$8;
            Optional<Vector2f> optional = getRelativeHitCoordinatesForBlockFace(blockHitResult, blockState.getValue(HorizontalBlock.FACING));
            if (!optional.isPresent()) {
                return ActionResultType.PASS;
            } else {
                int i = getHitSlot(optional.get());
                if (blockState.getValue(SLOT_OCCUPIED_PROPERTIES.get(i))) {
                    removeBook(world, pos, player, chiseledbookshelfblockentity2, i);
                    return ActionResultType.sidedSuccess(world.isClientSide);
                } else {
                    ItemStack itemstack = player.getItemInHand(interactionHand);
                    if (itemstack.getItem().is(ItemTags.LECTERN_BOOKS) || itemstack.getItem() == Items.BOOK || itemstack.getItem() == Items.ENCHANTED_BOOK) {
                        addBook(world, pos, player, chiseledbookshelfblockentity2, itemstack, i);
                        return ActionResultType.sidedSuccess(world.isClientSide);
                    } else {
                        return ActionResultType.CONSUME;
                    }
                }
            }
        } else {
            return ActionResultType.PASS;
        }
    }

    private static Optional<Vector2f> getRelativeHitCoordinatesForBlockFace(BlockRayTraceResult p_261714_, Direction p_262116_) {
        Direction direction = p_261714_.getDirection();
        if (p_262116_ != direction) {
            return Optional.empty();
        } else {
            BlockPos blockpos = p_261714_.getBlockPos().relative(direction);
            Vector3d vec3 = p_261714_.getLocation().subtract((double)blockpos.getX(), (double)blockpos.getY(), (double)blockpos.getZ());
            double d0 = vec3.x();
            double d1 = vec3.y();
            double d2 = vec3.z();
            Optional<Vector2f> optional;
            switch (direction) {
                case NORTH:
                    optional = Optional.of(new Vector2f((float)(1.0D - d0), (float)d1));
                    break;
                case SOUTH:
                    optional = Optional.of(new Vector2f((float)d0, (float)d1));
                    break;
                case WEST:
                    optional = Optional.of(new Vector2f((float)d2, (float)d1));
                    break;
                case EAST:
                    optional = Optional.of(new Vector2f((float)(1.0D - d2), (float)d1));
                    break;
                case DOWN:
                case UP:
                    optional = Optional.empty();
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return optional;
        }
    }

    private static int getHitSlot(Vector2f p_261991_) {
        int i = p_261991_.y >= 0.5F ? 0 : 1;
        int j = getSection(p_261991_.x);
        return j + i * 3;
    }

    private static int getSection(float p_261599_) {
        float f = 0.0625F;
        float f1 = 0.375F;
        if (p_261599_ < 0.375F) {
            return 0;
        } else {
            float f2 = 0.6875F;
            return p_261599_ < 0.6875F ? 1 : 2;
        }
    }

    private static void addBook(World level, BlockPos pos, PlayerEntity player, ChiseledBookShelfBlockEntity2 chiseledBookShelfBlockEntity2, ItemStack itemStack, int i) {
        if (!level.isClientSide) {
            player.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
            SoundEvent soundevent = (itemStack.getItem() == Items.ENCHANTED_BOOK ? ModSounds.CHISELED_BOOKSHELF_INSERT_ENCHANTED : ModSounds.CHISELED_BOOKSHELF_INSERT).get();
            chiseledBookShelfBlockEntity2.setItem(i, itemStack.split(1));
            level.playSound((PlayerEntity)null, pos, soundevent, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (player.isCreative()) {
                itemStack.grow(1);
            }

        }
    }

    private static void removeBook(World p_262654_, BlockPos p_262601_, PlayerEntity p_262636_, ChiseledBookShelfBlockEntity2 p_262605_, int p_262673_) {
        if (!p_262654_.isClientSide) {
            ItemStack itemstack = p_262605_.removeItem(p_262673_, 1);
            SoundEvent soundevent = (itemstack.getItem() == Items.ENCHANTED_BOOK ? ModSounds.CHISELED_BOOKSHELF_PICKUP_ENCHANTED : ModSounds.CHISELED_BOOKSHELF_PICKUP).get();
            p_262654_.playSound((PlayerEntity)null, p_262601_, soundevent, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (!p_262636_.inventory.add(itemstack)) {
                p_262636_.drop(itemstack, false);
            }

        }
    }

    public @Nullable TileEntity newBlockEntity(net.minecraft.world.IBlockReader level) {
        return new ChiseledBookShelfBlockEntity2();
    }

    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> p_250973_) {
        p_250973_.add(HorizontalBlock.FACING);
        SLOT_OCCUPIED_PROPERTIES.forEach((p_261456_) -> {
            p_250973_.add(p_261456_);
        });
    }

    public void onRemove(BlockState p_250071_, World p_251485_, BlockPos p_251954_, BlockState p_251852_, boolean p_252250_) {
        if (!p_250071_.is(p_251852_.getBlock())) {
            TileEntity blockentity = p_251485_.getBlockEntity(p_251954_);
            if (blockentity instanceof ChiseledBookShelfBlockEntity2) {
                ChiseledBookShelfBlockEntity2 chiseledbookshelfblockentity2 = (ChiseledBookShelfBlockEntity2)blockentity;
                if (!chiseledbookshelfblockentity2.isEmpty()) {
                    for(int i = 0; i < 6; ++i) {
                        ItemStack itemstack = chiseledbookshelfblockentity2.getItem(i);
                        if (!itemstack.isEmpty()) {
                            InventoryHelper.dropItemStack(p_251485_, (double)p_251954_.getX(), (double)p_251954_.getY(), (double)p_251954_.getZ(), itemstack);
                        }
                    }

                    chiseledbookshelfblockentity2.clearContent();
                    p_251485_.updateNeighbourForOutputSignal(p_251954_, this);
                }
            }

            super.onRemove(p_250071_, p_251485_, p_251954_, p_251852_, p_252250_);
        }
    }

    public BlockState getStateForPlacement(BlockItemUseContext p_251318_) {
        return this.defaultBlockState().setValue(HorizontalBlock.FACING, p_251318_.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(HorizontalBlock.FACING, rotation.rotate(state.getValue(HorizontalBlock.FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(HorizontalBlock.FACING)));
    }

    public boolean hasAnalogOutputSignal(BlockState p_249302_) {
        return true;
    }

    public int getAnalogOutputSignal(BlockState p_249192_, World p_252207_, BlockPos p_248999_) {
        if (p_252207_.isClientSide()) {
            return 0;
        } else {
            TileEntity blockentity = p_252207_.getBlockEntity(p_248999_);
            if (blockentity instanceof ChiseledBookShelfBlockEntity2) {
                ChiseledBookShelfBlockEntity2 chiseledbookshelfblockentity2 = (ChiseledBookShelfBlockEntity2)blockentity;
                return chiseledbookshelfblockentity2.getLastInteractedSlot() + 1;
            } else {
                return 0;
            }
        }
    }
}