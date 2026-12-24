package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.IGrowable;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** One to four groups of petals on the ground. */
public class BlockPinkPetals extends BlockBush implements IGrowable {
    public static final int MAX_FLOWERS = 4;
    public static final PropertyInteger AMOUNT = PropertyInteger.create("flower_amount", 1, MAX_FLOWERS);
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.0, 0.0, 0.0, 1.0, 0.1875, 1.0);

    public BlockPinkPetals() {
        this.setRegistryName(OneTwentyMod.id("pink_petals"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".pink_petals");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setSoundType(ModSoundTypes.PINK_PETALS);
        this.setDefaultState(this.blockState.getBaseState().withProperty(BlockHorizontal.FACING, EnumFacing.NORTH).withProperty(AMOUNT, 1));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, BlockHorizontal.FACING, AMOUNT);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(BlockHorizontal.FACING, EnumFacing.byHorizontalIndex(meta & 3)).withProperty(AMOUNT, (meta >> 2 & 3) + 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(BlockHorizontal.FACING).getHorizontalIndex() | state.getValue(AMOUNT) - 1 << 2;
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rotation) {
        return state.withProperty(BlockHorizontal.FACING, rotation.rotate(state.getValue(BlockHorizontal.FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(BlockHorizontal.FACING)));
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return AABB;
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(BlockHorizontal.FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override
    public int quantityDropped(IBlockState state, int fortune, Random random) {
        return state.getValue(AMOUNT);
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    @Override
    public boolean canGrow(World world, BlockPos pos, IBlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean canUseBonemeal(World world, Random random, BlockPos pos, IBlockState state) {
        return true;
    }

    @Override
    public void grow(World world, Random random, BlockPos pos, IBlockState state) {
        if (state.getValue(AMOUNT) < MAX_FLOWERS) {
            world.setBlockState(pos, state.withProperty(AMOUNT, state.getValue(AMOUNT) + 1), 2);
        } else {
            spawnAsEntity(world, pos, new ItemStack(this));
        }
    }

    /** Petals that are used on petals make them denser. */
    public static class Item extends ItemBlock {
        public Item(BlockPinkPetals block) {
            super(block);
        }

        private BlockPos petalsAt(World world, BlockPos pos, EnumFacing side, EntityPlayer player) {
            BlockPos target = world.getBlockState(pos).getBlock() == this.block ? pos : pos.offset(side);
            IBlockState state = world.getBlockState(target);
            return state.getBlock() == this.block && state.getValue(AMOUNT) < MAX_FLOWERS && !player.isSneaking() ? target : null;
        }

        @Override
        public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
            BlockPos petals = this.petalsAt(world, pos, side, player);
            ItemStack stack = player.getHeldItem(hand);
            if (petals == null || stack.isEmpty() || !player.canPlayerEdit(petals, side, stack)) {
                return super.onItemUse(player, world, pos, hand, side, hitX, hitY, hitZ);
            }
            IBlockState state = world.getBlockState(petals);
            world.setBlockState(petals, state.withProperty(AMOUNT, state.getValue(AMOUNT) + 1), 11);
            world.playSound(player, petals, ModSoundTypes.PINK_PETALS.getPlaceSound(), SoundCategory.BLOCKS, 1.0F, 0.8F);
            stack.shrink(1);
            return EnumActionResult.SUCCESS;
        }

        @SideOnly(Side.CLIENT)
        @Override
        public boolean canPlaceBlockOnSide(World world, BlockPos pos, EnumFacing side, EntityPlayer player, ItemStack stack) {
            return this.petalsAt(world, pos, side, player) != null || super.canPlaceBlockOnSide(world, pos, side, player, stack);
        }
    }
}
