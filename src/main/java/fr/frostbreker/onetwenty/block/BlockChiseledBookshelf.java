package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntityChiseledBookshelf;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class BlockChiseledBookshelf extends Block {
    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);
    public static final PropertyBool OCCUPIED = PropertyBool.create("occupied");

    public BlockChiseledBookshelf() {
        super(Material.WOOD);
        this.setRegistryName(OneTwentyMod.id("chiseled_bookshelf"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".chiseled_bookshelf");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(1.5F);
        this.setSoundType(SoundType.WOOD);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(OCCUPIED, false));
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Nullable @Override public TileEntity createTileEntity(World world, IBlockState state) { return new TileEntityChiseledBookshelf(); }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    private static boolean isBook(ItemStack stack) {
        Item i = stack.getItem();
        return i == Items.BOOK || i == Items.ENCHANTED_BOOK || i == Items.WRITABLE_BOOK || i == Items.WRITTEN_BOOK;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (world.isRemote) return true;
        TileEntity te = world.getTileEntity(pos);
        if (!(te instanceof TileEntityChiseledBookshelf)) return false;
        TileEntityChiseledBookshelf shelf = (TileEntityChiseledBookshelf) te;
        ItemStack held = player.getHeldItem(hand);

        if (isBook(held)) {
            if (shelf.insertBook(held)) {
                world.setBlockState(pos, state.withProperty(OCCUPIED, shelf.getBookCount() > 0), 3);
                world.playSound(null, pos, SoundEvents.BLOCK_WOOD_PLACE, SoundCategory.BLOCKS, 0.8F, 1.2F);
                return true;
            }
        } else {
            ItemStack removed = shelf.removeLastBook();
            if (!removed.isEmpty()) {
                if (!player.inventory.addItemStackToInventory(removed)) player.dropItem(removed, false);
                world.setBlockState(pos, state.withProperty(OCCUPIED, shelf.getBookCount() > 0), 3);
                world.playSound(null, pos, SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.BLOCKS, 0.8F, 1.2F);
                return true;
            }
        }
        return false;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntityChiseledBookshelf) {
            InventoryHelper.dropInventoryItems(world, pos, (TileEntityChiseledBookshelf) te);
        }
        super.breakBlock(world, pos, state);
    }

    @Override public boolean hasComparatorInputOverride(IBlockState state) { return true; }
    @Override public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        TileEntity te = world.getTileEntity(pos);
        return te instanceof TileEntityChiseledBookshelf ? ((TileEntityChiseledBookshelf) te).getLastSlot() : 0;
    }

    @Override protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING, OCCUPIED); }
    @Override public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3)).withProperty(OCCUPIED, (meta & 4) != 0); }
    @Override public int getMetaFromState(IBlockState state) { return state.getValue(FACING).getHorizontalIndex() | (state.getValue(OCCUPIED) ? 4 : 0); }
}
