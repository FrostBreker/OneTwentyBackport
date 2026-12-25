package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntityHangingSign;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import fr.frostbreker.onetwenty.sign.HangingSigns;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Random;

/** A sign on chains: below a block, or below its own beam between walls. The renderer of its tile entity draws it. */
public abstract class BlockHangingSign120 extends BlockContainer {
    private static final AxisAlignedBB BOARD_X = new AxisAlignedBB(0.0625, 0.0, 0.4375, 0.9375, 0.625, 0.5625);
    private static final AxisAlignedBB BOARD_Z = new AxisAlignedBB(0.4375, 0.0, 0.0625, 0.5625, 0.625, 0.9375);
    private final String wood;

    BlockHangingSign120(String wood, String name) {
        super(Material.WOOD);
        this.wood = wood;
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + wood + "_hanging_sign");
        this.setHardness(1.0F);
        this.setSoundType(ModSoundTypes.hangingSign(wood));
        this.disableStats();
    }

    public String getWood() {
        return this.wood;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityHangingSign();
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
    public boolean canSpawnInBlock() {
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean hasCustomBreakingProgress(IBlockState state) {
        return true;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.INVISIBLE;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing side) {
        return BlockFaceShape.UNDEFINED;
    }

    /** Hangs from the block above. Its value keeps the four directions of older worlds in the lowest two bits. */
    public static class Ceiling extends BlockHangingSign120 {
        public static final PropertyInteger ROTATION = PropertyInteger.create("rotation", 0, 15);
        private static final AxisAlignedBB DIAGONAL = new AxisAlignedBB(0.1875, 0.0, 0.1875, 0.8125, 1.0, 0.8125);

        public Ceiling(String wood) {
            super(wood, wood + "_hanging_sign");
            this.setCreativeTab(OneTwentyMod.TAB);
            this.setDefaultState(this.blockState.getBaseState().withProperty(ROTATION, 0));
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, ROTATION);
        }

        @Override
        public IBlockState getStateFromMeta(int meta) {
            return this.getDefaultState().withProperty(ROTATION, (meta & 3) * 4 + (meta >> 2 & 3));
        }

        @Override
        public int getMetaFromState(IBlockState state) {
            int rotation = state.getValue(ROTATION);
            return rotation >> 2 | (rotation & 3) << 2;
        }

        @Override
        public IBlockState withRotation(IBlockState state, Rotation rotation) {
            return state.withProperty(ROTATION, rotation.rotate(state.getValue(ROTATION), 16));
        }

        @Override
        public IBlockState withMirror(IBlockState state, Mirror mirror) {
            return state.withProperty(ROTATION, mirror.mirrorRotation(state.getValue(ROTATION), 16));
        }

        @Override
        public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
            int rotation = state.getValue(ROTATION);
            return rotation % 8 == 0 ? BOARD_X : rotation % 4 == 0 ? BOARD_Z : DIAGONAL;
        }

        @Nullable
        @Override
        public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
            return NULL_AABB;
        }

        @Override
        public boolean isPassable(IBlockAccess world, BlockPos pos) {
            return true;
        }

        /** The chains need something in the middle of the lower side of the block above. */
        @Override
        public boolean canPlaceBlockAt(World world, BlockPos pos) {
            return super.canPlaceBlockAt(world, pos) && canHang(world, pos);
        }

        private static boolean canHang(World world, BlockPos pos) {
            IBlockState above = world.getBlockState(pos.up());
            if (HangingSigns.isHanging(above.getBlock())) {
                return true;
            }
            switch (above.getBlockFaceShape(world, pos.up(), EnumFacing.DOWN)) {
                case SOLID:
                case CENTER:
                case CENTER_BIG:
                case CENTER_SMALL:
                case MIDDLE_POLE:
                case MIDDLE_POLE_THIN:
                case MIDDLE_POLE_THICK:
                    return true;
                default:
                    return false;
            }
        }

        @Override
        public void neighborChanged(IBlockState state, World world, BlockPos pos, Block block, BlockPos from) {
            if (!canHang(world, pos)) {
                this.dropBlockAsItem(world, pos, state, 0);
                world.setBlockToAir(pos);
            }
            super.neighborChanged(state, world, pos, block, from);
        }
    }

    /** Hangs from a beam that rests on a wall at one of its ends. */
    public static class Wall extends BlockHangingSign120 {
        public static final PropertyDirection FACING = BlockHorizontal.FACING;
        private static final AxisAlignedBB SHAPE_X = new AxisAlignedBB(0.0, 0.0, 0.375, 1.0, 1.0, 0.625);
        private static final AxisAlignedBB SHAPE_Z = new AxisAlignedBB(0.375, 0.0, 0.0, 0.625, 1.0, 1.0);
        private static final AxisAlignedBB BEAM_X = new AxisAlignedBB(0.0, 0.875, 0.375, 1.0, 1.0, 0.625);
        private static final AxisAlignedBB BEAM_Z = new AxisAlignedBB(0.375, 0.875, 0.0, 0.625, 1.0, 1.0);
        private final Block ceiling;

        public Wall(String wood, Block ceiling) {
            super(wood, wood + "_wall_hanging_sign");
            this.ceiling = ceiling;
            this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
        }

        @Override
        protected BlockStateContainer createBlockState() {
            return new BlockStateContainer(this, FACING);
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
        public IBlockState withRotation(IBlockState state, Rotation rotation) {
            return state.withProperty(FACING, rotation.rotate(state.getValue(FACING)));
        }

        @Override
        public IBlockState withMirror(IBlockState state, Mirror mirror) {
            return state.withRotation(mirror.toRotation(state.getValue(FACING)));
        }

        @Override
        public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
            return state.getValue(FACING).getAxis() == EnumFacing.Axis.Z ? SHAPE_X : SHAPE_Z;
        }

        @Override
        public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
            return state.getValue(FACING).getAxis() == EnumFacing.Axis.Z ? BEAM_X : BEAM_Z;
        }

        /** @return whether one end of the beam touches a wall or the beam of another sign */
        public boolean canAttach(World world, BlockPos pos, EnumFacing facing) {
            return canRestOn(world, pos, facing, facing.rotateY()) || canRestOn(world, pos, facing, facing.rotateYCCW());
        }

        private static boolean canRestOn(World world, BlockPos pos, EnumFacing facing, EnumFacing end) {
            IBlockState state = world.getBlockState(pos.offset(end));
            return HangingSigns.isWall(state.getBlock()) ? state.getValue(FACING).getAxis() == facing.getAxis()
                    : state.getBlockFaceShape(world, pos.offset(end), end.getOpposite()) == BlockFaceShape.SOLID;
        }

        @Override
        public Item getItemDropped(IBlockState state, Random random, int fortune) {
            return Item.getItemFromBlock(this.ceiling);
        }

        @Override
        public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
            return new ItemStack(this.ceiling);
        }
    }
}
