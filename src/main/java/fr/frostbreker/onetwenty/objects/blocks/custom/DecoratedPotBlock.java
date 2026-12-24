package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.init.ModParticles;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import fr.frostbreker.onetwenty.init.ModSounds;
import fr.frostbreker.onetwenty.objects.blocks.DecoratedPotBlockEntity;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.block.SoundType;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.TieredItem;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootParameters;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.pathfinding.PathType;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.DirectionProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.stats.Stats;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.GameRules;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class DecoratedPotBlock extends Block implements ITileEntityProvider, IWaterLoggable {
    public static final DirectionProperty HORIZONTAL_FACING = HorizontalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    /** Set just before the pot shatters into its sherds. */
    public static final BooleanProperty CRACKED = BooleanProperty.create("cracked");
    private static final VoxelShape BOUNDING_BOX = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);

    public DecoratedPotBlock(AbstractBlock.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(HORIZONTAL_FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false)
                .setValue(CRACKED, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState()
                .setValue(HORIZONTAL_FACING, context.getHorizontalDirection())
                .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        return BOUNDING_BOX;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  IWorld level, BlockPos currentPos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.getLiquidTicks().scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public ActionResultType use(BlockState state, World level, BlockPos pos, PlayerEntity player, Hand hand, BlockRayTraceResult hit) {
        if (!(level.getBlockEntity(pos) instanceof DecoratedPotBlockEntity)) {
            return ActionResultType.PASS;
        }
        DecoratedPotBlockEntity pot = (DecoratedPotBlockEntity) level.getBlockEntity(pos);
        if (level.isClientSide) {
            return ActionResultType.CONSUME;
        }
        ItemStack held = player.getItemInHand(hand);
        ItemStack inside = pot.getItem(0);
        if (!held.isEmpty() && (inside.isEmpty() || inside.sameItem(held) && ItemStack.tagMatches(inside, held) && inside.getCount() < inside.getMaxStackSize())) {
            pot.wobble(DecoratedPotBlockEntity.WobbleStyle.POSITIVE);
            player.awardStat(Stats.ITEM_USED.get(held.getItem()));
            ItemStack added = held.copy();
            added.setCount(inside.getCount() + 1);
            if (!player.isCreative()) {
                held.shrink(1);
            }
            pot.setItem(0, added);
            float fullness = (float) added.getCount() / (float) added.getMaxStackSize();
            level.playSound(null, pos, ModSounds.DECORATED_POT_INSERT.get(), SoundCategory.BLOCKS, 1.0F, 0.7F + 0.5F * fullness);
            ((ServerWorld) level).sendParticles(ModParticles.DUST_PLUME.get(), pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 7, 0.0D, 0.0D, 0.0D, 0.0D);
            return ActionResultType.SUCCESS;
        }
        if (hand != Hand.MAIN_HAND) {
            return ActionResultType.PASS;
        }
        level.playSound(null, pos, ModSounds.DECORATED_POT_INSERT_FAIL.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        pot.wobble(DecoratedPotBlockEntity.WobbleStyle.NEGATIVE);
        return ActionResultType.SUCCESS;
    }

    @Override
    public void onRemove(BlockState state, World level, BlockPos pos, BlockState newState, boolean moving) {
        if (state.getBlock() != newState.getBlock()) {
            if (level.getBlockEntity(pos) instanceof DecoratedPotBlockEntity) {
                InventoryHelper.dropContents(level, pos, (DecoratedPotBlockEntity) level.getBlockEntity(pos));
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    /** A cracked pot gives its four sherds, a whole one gives itself. */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        List<ItemStack> drops = new ArrayList<>();
        Object tile = builder.getOptionalParameter(LootParameters.BLOCK_ENTITY);
        if (tile instanceof DecoratedPotBlockEntity) {
            DecoratedPotBlockEntity pot = (DecoratedPotBlockEntity) tile;
            ItemStack tool = builder.getOptionalParameter(LootParameters.TOOL);
            if (state.getValue(CRACKED) || tool != null && builder.getOptionalParameter(LootParameters.THIS_ENTITY) instanceof PlayerEntity && shatters(tool)) {
                for (Item sherd : pot.getSherds()) {
                    drops.add(new ItemStack(sherd));
                }
            } else {
                drops.add(pot.getPotAsItem());
            }
        }
        return drops;
    }

    private static boolean shatters(ItemStack tool) {
        return tool.getItem() instanceof TieredItem && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH, tool) == 0;
    }

    /** A tool without Silk Touch shatters the pot. */
    @Override
    public void playerWillDestroy(World level, BlockPos pos, BlockState state, PlayerEntity player) {
        ItemStack held = player.getMainHandItem();
        if (shatters(held)) {
            state = state.setValue(CRACKED, true);
            level.setBlock(pos, state, 4);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onProjectileHit(World level, BlockState state, BlockRayTraceResult hit, ProjectileEntity projectile) {
        BlockPos pos = hit.getBlockPos();
        if (!level.isClientSide && (projectile.getOwner() instanceof PlayerEntity || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) {
            level.setBlock(pos, state.setValue(CRACKED, true), 4);
            level.destroyBlock(pos, true, projectile);
        }
    }

    @Override
    public SoundType getSoundType(BlockState state) {
        return state.getValue(CRACKED) ? ModSoundTypes.DECORATED_POT_CRACKED : ModSoundTypes.DECORATED_POT;
    }

    @Override
    public ItemStack getCloneItemStack(IBlockReader level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof DecoratedPotBlockEntity
                ? ((DecoratedPotBlockEntity) level.getBlockEntity(pos)).getPotAsItem() : super.getCloneItemStack(level, pos, state);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, World level, BlockPos pos) {
        return Container.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }

    /** Lists the sherds of the pot from the front to the back. */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable IBlockReader level, List<ITextComponent> tooltip, ITooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CompoundNBT tag = stack.getTagElement("BlockEntityTag");
        List<Item> sherds = DecoratedPotBlockEntity.loadSherds(tag == null ? new CompoundNBT() : tag);
        if (sherds.stream().allMatch(sherd -> sherd == Items.BRICK)) {
            return;
        }
        tooltip.add(net.minecraft.util.text.StringTextComponent.EMPTY);
        for (int side : new int[]{3, 1, 2, 0}) {
            tooltip.add(new ItemStack(sherds.get(side)).getHoverName().plainCopy().withStyle(TextFormatting.GRAY));
        }
    }

    @Override
    public boolean isPathfindable(BlockState state, IBlockReader level, BlockPos pos, PathType type) {
        return false;
    }

    // The pot is drawn by DecoratedPotRenderer (base and sherd sides); the block model only gives the particle.
    @Override
    public BlockRenderType getRenderShape(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(HORIZONTAL_FACING, rotation.rotate(state.getValue(HORIZONTAL_FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(HORIZONTAL_FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_FACING, WATERLOGGED, CRACKED);
    }

    @Nullable
    @Override
    public TileEntity newBlockEntity(net.minecraft.world.IBlockReader level) {
        return new DecoratedPotBlockEntity();
    }
}
