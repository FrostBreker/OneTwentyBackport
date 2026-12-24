package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntityDecoratedPot;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.NonNullList;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

/** A pot of four bricks or sherds. It holds a stack, and a tool or a projectile shatters it into its sherds. */
public class BlockDecoratedPot extends BlockContainer {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    /** Set just before the pot shatters. */
    public static final PropertyBool CRACKED = PropertyBool.create("cracked");
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.0625, 0.0, 0.0625, 0.9375, 1.0, 0.9375);

    public BlockDecoratedPot() {
        super(Material.CIRCUITS);
        this.setRegistryName(OneTwentyMod.id("decorated_pot"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".decorated_pot");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setSoundType(ModSoundTypes.DECORATED_POT);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(CRACKED, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, CRACKED);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3)).withProperty(CRACKED, (meta & 4) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(CRACKED) ? 4 : 0);
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing());
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityDecoratedPot();
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return AABB;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing side) {
        return side.getAxis().isVertical() ? BlockFaceShape.CENTER_BIG : BlockFaceShape.UNDEFINED;
    }

    /** The renderer of the tile entity draws the pot. */
    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean hasCustomBreakingProgress(IBlockState state) {
        return true;
    }

    @Override
    public EnumPushReaction getPushReaction(IBlockState state) {
        return EnumPushReaction.DESTROY;
    }

    @Override
    public SoundType getSoundType(IBlockState state, World world, BlockPos pos, @Nullable Entity entity) {
        return state.getValue(CRACKED) ? ModSoundTypes.DECORATED_POT_CRACKED : ModSoundTypes.DECORATED_POT;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TileEntityDecoratedPot)) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        TileEntityDecoratedPot pot = (TileEntityDecoratedPot) tile;
        ItemStack held = player.getHeldItem(hand);
        ItemStack inside = pot.getStackInSlot(0);
        if (!held.isEmpty() && (inside.isEmpty() || inside.isItemEqual(held) && ItemStack.areItemStackTagsEqual(inside, held) && inside.getCount() < inside.getMaxStackSize())) {
            pot.wobble(TileEntityDecoratedPot.WobbleStyle.POSITIVE);
            player.addStat(StatList.getObjectUseStats(held.getItem()));
            ItemStack added = held.copy();
            added.setCount(inside.getCount() + 1);
            if (!player.capabilities.isCreativeMode) {
                held.shrink(1);
            }
            pot.setInventorySlotContents(0, added);
            float fullness = (float) added.getCount() / added.getMaxStackSize();
            world.playSound(null, pos, ModSounds.DECORATED_POT_INSERT, SoundCategory.BLOCKS, 1.0F, 0.7F + 0.5F * fullness);
        } else {
            world.playSound(null, pos, ModSounds.DECORATED_POT_INSERT_FAIL, SoundCategory.BLOCKS, 1.0F, 1.0F);
            pot.wobble(TileEntityDecoratedPot.WobbleStyle.NEGATIVE);
        }
        return true;
    }

    private static boolean shatters(ItemStack tool) {
        Item item = tool.getItem();
        return (item instanceof ItemTool || item instanceof ItemSword || item instanceof ItemHoe)
                && EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, tool) == 0;
    }

    /** A tool without Silk Touch shatters the pot. */
    @Override
    public void onBlockHarvested(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (shatters(player.getHeldItemMainhand())) {
            world.setBlockState(pos, state.withProperty(CRACKED, true), 4);
            world.playSound(null, pos, ModSounds.DECORATED_POT_SHATTER, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
        super.onBlockHarvested(world, pos, state, player);
    }

    /** The sherds are in the tile entity: it has to be there until the drops are known. */
    @Override
    public boolean removedByPlayer(IBlockState state, World world, BlockPos pos, EntityPlayer player, boolean willHarvest) {
        if (!willHarvest) {
            return super.removedByPlayer(state, world, pos, player, false);
        }
        this.onBlockHarvested(world, pos, state, player);
        return true;
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, BlockPos pos, IBlockState state, @Nullable TileEntity tile, ItemStack stack) {
        super.harvestBlock(world, player, pos, world.getBlockState(pos).getBlock() == this ? world.getBlockState(pos) : state, tile, stack);
        world.setBlockToAir(pos);
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        TileEntity tile = world.getTileEntity(pos);
        if (!(tile instanceof TileEntityDecoratedPot)) {
            return;
        }
        if (state.getValue(CRACKED)) {
            for (Item sherd : ((TileEntityDecoratedPot) tile).getSherds()) {
                drops.add(new ItemStack(sherd));
            }
        } else {
            drops.add(((TileEntityDecoratedPot) tile).getPotAsItem());
        }
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }

    /** A projectile hits the pot. */
    public void shatter(World world, BlockPos pos, IBlockState state) {
        world.setBlockState(pos, state.withProperty(CRACKED, true), 4);
        world.destroyBlock(pos, true);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityDecoratedPot) {
            InventoryHelper.dropInventoryItems(world, pos, (TileEntityDecoratedPot) tile);
            world.updateComparatorOutputLevel(pos, this);
        }
        super.breakBlock(world, pos, state);
    }

    @Override
    public ItemStack getPickBlock(IBlockState state, RayTraceResult target, World world, BlockPos pos, EntityPlayer player) {
        TileEntity tile = world.getTileEntity(pos);
        return tile instanceof TileEntityDecoratedPot ? ((TileEntityDecoratedPot) tile).getPotAsItem() : super.getPickBlock(state, target, world, pos, player);
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        return Container.calcRedstone(world.getTileEntity(pos));
    }

    /** Lists the sherds of the pot from the front to the back. */
    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        NBTTagCompound tag = stack.getSubCompound("BlockEntityTag");
        List<Item> sherds = TileEntityDecoratedPot.loadSherds(tag == null ? new NBTTagCompound() : tag);
        if (sherds.stream().allMatch(sherd -> sherd == Items.BRICK)) {
            return;
        }
        tooltip.add("");
        for (int side : new int[]{3, 1, 2, 0}) {
            tooltip.add(TextFormatting.GRAY + new ItemStack(sherds.get(side)).getDisplayName());
        }
    }
}
