package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntityChiseledBookshelf;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import fr.frostbreker.onetwenty.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Random;

/** Six slots, each with its own place on the front. The books are in the tile entity, which also gives the occupied slots. */
public class BlockChiseledBookshelf extends Block {
    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyBool[] SLOTS = new PropertyBool[TileEntityChiseledBookshelf.SLOTS];
    private static final int COLUMNS = 3;

    static {
        for (int i = 0; i < SLOTS.length; i++) {
            SLOTS[i] = PropertyBool.create("slot_" + i + "_occupied");
        }
    }

    public BlockChiseledBookshelf() {
        super(Material.WOOD);
        this.setRegistryName(OneTwentyMod.id("chiseled_bookshelf"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".chiseled_bookshelf");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(1.5F);
        this.setSoundType(ModSoundTypes.CHISELED_BOOKSHELF);
        this.setHarvestLevel("axe", 0);
        IBlockState state = this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH);
        for (PropertyBool slot : SLOTS) {
            state = state.withProperty(slot, false);
        }
        this.setDefaultState(state);
    }

    public static boolean isBook(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.BOOK || item == Items.ENCHANTED_BOOK || item == Items.WRITABLE_BOOK || item == Items.WRITTEN_BOOK || item == Items.KNOWLEDGE_BOOK;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        IProperty<?>[] properties = new IProperty<?>[SLOTS.length + 1];
        properties[0] = FACING;
        System.arraycopy(SLOTS, 0, properties, 1, SLOTS.length);
        return new BlockStateContainer(this, properties);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex();
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess world, BlockPos pos) {
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityChiseledBookshelf) {
            for (int i = 0; i < SLOTS.length; i++) {
                state = state.withProperty(SLOTS[i], !((TileEntityChiseledBookshelf) tile).getStackInSlot(i).isEmpty());
            }
        }
        return state;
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
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityChiseledBookshelf();
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    /** @return the slot at this place of the front: 0 to 2 in the upper row, 3 to 5 in the lower one */
    private static int slotAt(EnumFacing side, float hitX, float hitY, float hitZ) {
        float x = side == EnumFacing.NORTH ? 1.0F - hitX : side == EnumFacing.SOUTH ? hitX : side == EnumFacing.WEST ? hitZ : 1.0F - hitZ;
        int column = x < 0.375F ? 0 : x < 0.6875F ? 1 : 2;
        return column + (hitY >= 0.5F ? 0 : COLUMNS);
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
        TileEntity tile = world.getTileEntity(pos);
        if (side != state.getValue(FACING) || !(tile instanceof TileEntityChiseledBookshelf)) {
            return false;
        }
        TileEntityChiseledBookshelf shelf = (TileEntityChiseledBookshelf) tile;
        ItemStack held = player.getHeldItem(hand);
        int slot = slotAt(side, hitX, hitY, hitZ);
        ItemStack inside = shelf.getStackInSlot(slot);
        if (inside.isEmpty()) {
            if (!isBook(held)) {
                return false;
            }
            if (!world.isRemote) {
                boolean enchanted = held.getItem() == Items.ENCHANTED_BOOK;
                ItemStack book = held.copy();
                book.setCount(1);
                shelf.setInventorySlotContents(slot, book);
                if (!player.capabilities.isCreativeMode) {
                    held.shrink(1);
                }
                play(world, pos, enchanted ? ModSounds.CHISELED_BOOKSHELF_INSERT_ENCHANTED : ModSounds.CHISELED_BOOKSHELF_INSERT);
            }
        } else if (!world.isRemote) {
            ItemStack book = shelf.removeStackFromSlot(slot);
            play(world, pos, book.getItem() == Items.ENCHANTED_BOOK ? ModSounds.CHISELED_BOOKSHELF_PICKUP_ENCHANTED : ModSounds.CHISELED_BOOKSHELF_PICKUP);
            if (!player.inventory.addItemStackToInventory(book)) {
                player.dropItem(book, false);
            }
            player.inventoryContainer.detectAndSendChanges();
        }
        return true;
    }

    private static void play(World world, BlockPos pos, SoundEvent sound) {
        world.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityChiseledBookshelf) {
            InventoryHelper.dropInventoryItems(world, pos, (TileEntityChiseledBookshelf) tile);
            world.updateComparatorOutputLevel(pos, this);
        }
        super.breakBlock(world, pos, state);
    }

    /** Only Silk Touch keeps the shelf, the books always drop. */
    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        return true;
    }

    @Override
    protected ItemStack getSilkTouchDrop(IBlockState state) {
        return new ItemStack(this);
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        TileEntity tile = world.getTileEntity(pos);
        return tile instanceof TileEntityChiseledBookshelf ? ((TileEntityChiseledBookshelf) tile).getLastSlot() : 0;
    }
}
