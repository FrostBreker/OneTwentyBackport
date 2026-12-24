package fr.frostbreker.onetwenty.objects.blocks.custom;

import fr.frostbreker.onetwenty.init.ModParticles;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import fr.frostbreker.onetwenty.init.ModSounds;
import fr.frostbreker.onetwenty.objects.blocks.DecoratedPotBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DecoratedPotBlock extends Block implements EntityBlock, SimpleWaterloggedBlock {
    public static final DirectionProperty HORIZONTAL_FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    /** Set just before the pot shatters into its sherds. */
    public static final BooleanProperty CRACKED = BooleanProperty.create("cracked");
    private static final VoxelShape BOUNDING_BOX = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D);

    public DecoratedPotBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(HORIZONTAL_FACING, Direction.NORTH)
                .setValue(WATERLOGGED, false)
                .setValue(CRACKED, false));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState()
                .setValue(HORIZONTAL_FACING, context.getHorizontalDirection())
                .setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BOUNDING_BOX;
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos currentPos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, direction, neighborState, level, currentPos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof DecoratedPotBlockEntity)) {
            return InteractionResult.PASS;
        }
        DecoratedPotBlockEntity pot = (DecoratedPotBlockEntity) level.getBlockEntity(pos);
        if (level.isClientSide) {
            return InteractionResult.CONSUME;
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
            level.playSound(null, pos, ModSounds.DECORATED_POT_INSERT.get(), SoundSource.BLOCKS, 1.0F, 0.7F + 0.5F * fullness);
            ((ServerLevel) level).sendParticles(ModParticles.DUST_PLUME.get(), pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 7, 0.0D, 0.0D, 0.0D, 0.0D);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            return InteractionResult.SUCCESS;
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        level.playSound(null, pos, ModSounds.DECORATED_POT_INSERT_FAIL.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        pot.wobble(DecoratedPotBlockEntity.WobbleStyle.NEGATIVE);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (state.getBlock() != newState.getBlock()) {
            if (level.getBlockEntity(pos) instanceof DecoratedPotBlockEntity) {
                Containers.dropContents(level, pos, (DecoratedPotBlockEntity) level.getBlockEntity(pos));
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    /** A cracked pot gives its four sherds, a whole one gives itself. */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        List<ItemStack> drops = new ArrayList<>();
        Object tile = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (tile instanceof DecoratedPotBlockEntity) {
            DecoratedPotBlockEntity pot = (DecoratedPotBlockEntity) tile;
            ItemStack tool = builder.getOptionalParameter(LootContextParams.TOOL);
            if (state.getValue(CRACKED) || tool != null && builder.getOptionalParameter(LootContextParams.THIS_ENTITY) instanceof Player && shatters(tool)) {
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
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        ItemStack held = player.getMainHandItem();
        if (shatters(held)) {
            state = state.setValue(CRACKED, true);
            level.setBlock(pos, state, 4);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
        BlockPos pos = hit.getBlockPos();
        if (!level.isClientSide && (projectile.getOwner() instanceof Player || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) {
            level.setBlock(pos, state.setValue(CRACKED, true), 4);
            level.destroyBlock(pos, true, projectile);
        }
    }

    @Override
    public SoundType getSoundType(BlockState state) {
        return state.getValue(CRACKED) ? ModSoundTypes.DECORATED_POT_CRACKED : ModSoundTypes.DECORATED_POT;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof DecoratedPotBlockEntity
                ? ((DecoratedPotBlockEntity) level.getBlockEntity(pos)).getPotAsItem() : super.getCloneItemStack(level, pos, state);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }

    /** Lists the sherds of the pot from the front to the back. */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CompoundTag tag = stack.getTagElement("BlockEntityTag");
        List<Item> sherds = DecoratedPotBlockEntity.loadSherds(tag == null ? new CompoundTag() : tag);
        if (sherds.stream().allMatch(sherd -> sherd == Items.BRICK)) {
            return;
        }
        tooltip.add(net.minecraft.network.chat.TextComponent.EMPTY);
        for (int side : new int[]{3, 1, 2, 0}) {
            tooltip.add(new ItemStack(sherds.get(side)).getHoverName().plainCopy().withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
        return false;
    }

    // The pot is drawn by DecoratedPotRenderer (base and sherd sides); the block model only gives the particle.
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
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
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HORIZONTAL_FACING, WATERLOGGED, CRACKED);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DecoratedPotBlockEntity(pos, state);
    }
}
