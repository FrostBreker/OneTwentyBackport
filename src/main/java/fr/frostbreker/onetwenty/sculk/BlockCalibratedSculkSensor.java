package fr.frostbreker.onetwenty.sculk;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.Mirror;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Random;

/** A sculk sensor that hears twice as far, and only one frequency while a redstone signal enters by its back. */
public class BlockCalibratedSculkSensor extends BlockContainer {
    public enum Phase implements IStringSerializable {
        INACTIVE("inactive"),
        ACTIVE("active"),
        COOLDOWN("cooldown");

        private final String name;

        Phase(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return this.name;
        }
    }

    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyEnum<Phase> PHASE = PropertyEnum.create("sculk_sensor_phase", Phase.class);
    private static final AxisAlignedBB SHAPE = new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.5D, 1.0D);
    private static final int ACTIVE_TICKS = 10;
    private static final int COOLDOWN_TICKS = 10;

    public BlockCalibratedSculkSensor() {
        super(Material.GROUND, MapColor.CYAN);
        this.setRegistryName(OneTwentyMod.id("calibrated_sculk_sensor"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".calibrated_sculk_sensor");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(1.5F);
        this.setSoundType(SoundType.STONE);
        this.setLightLevel(1.0F / 15.0F);
        this.setLightOpacity(0);
        this.setHarvestLevel("hoe", 0);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(PHASE, Phase.INACTIVE));
    }

    /** The sounds of sculk are in the Wild Update mod. */
    @Override
    public SoundType getSoundType(IBlockState state, World world, BlockPos pos, @Nullable Entity entity) {
        Block sensor = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(WildUpdateSculk.MOD_ID, "sculk_sensor"));
        return sensor == null || sensor == net.minecraft.init.Blocks.AIR ? super.getSoundType(state, world, pos, entity) : sensor.getSoundType();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, PHASE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3)).withProperty(PHASE, Phase.values()[(meta >> 2) % 3]);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | state.getValue(PHASE).ordinal() << 2;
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
        return new TileEntityCalibratedSculkSensor();
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.MODEL;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return SHAPE;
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
        return side == EnumFacing.DOWN ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED;
    }

    @Override
    protected boolean canSilkHarvest() {
        return true;
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return Items.AIR;
    }

    @Override
    public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
        return 5;
    }

    /** The strength of the redstone signal at the back, which selects the frequency; 0 lets everything in. */
    static int getBackSignal(World world, BlockPos pos, IBlockState state) {
        EnumFacing back = state.getValue(FACING).getOpposite();
        return world.getRedstonePower(pos.offset(back), back);
    }

    @Override
    public boolean canProvidePower(IBlockState state) {
        return true;
    }

    @Override
    public int getWeakPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        TileEntity tile = state.getValue(PHASE) == Phase.ACTIVE && side != state.getValue(FACING) ? world.getTileEntity(pos) : null;
        return tile instanceof TileEntityCalibratedSculkSensor ? ((TileEntityCalibratedSculkSensor) tile).getPower() : 0;
    }

    @Override
    public int getStrongPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return side == EnumFacing.UP ? this.getWeakPower(state, world, pos, side) : 0;
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) {
        return true;
    }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        TileEntity tile = state.getValue(PHASE) == Phase.ACTIVE ? world.getTileEntity(pos) : null;
        return tile instanceof TileEntityCalibratedSculkSensor ? ((TileEntityCalibratedSculkSensor) tile).getLastFrequency() : 0;
    }

    static boolean canActivate(IBlockState state) {
        return state.getBlock() instanceof BlockCalibratedSculkSensor && state.getValue(PHASE) == Phase.INACTIVE;
    }

    /** Whoever walks on the sensor sets it off, except a warden. */
    @Override
    public void onEntityWalk(World world, BlockPos pos, Entity entity) {
        ResourceLocation id = net.minecraft.entity.EntityList.getKey(entity);
        if (world.isRemote || !canActivate(world.getBlockState(pos)) || id != null && id.getPath().equals("warden")) {
            return;
        }
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityCalibratedSculkSensor) {
            ((TileEntityCalibratedSculkSensor) tile).onStep((WorldServer) world, entity);
        }
    }

    void activate(WorldServer world, BlockPos pos, IBlockState state, int frequency, @Nullable Entity cause) {
        world.setBlockState(pos, state.withProperty(PHASE, Phase.ACTIVE), 3);
        world.scheduleUpdate(pos, this, ACTIVE_TICKS);
        this.updateNeighbours(world, pos);
        Resonance.resonate(world, pos, frequency, cause);
        WildUpdateSculk.click(world, pos, cause);
        playSound(world, pos, "block.sculk_sensor.clicking");
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (world.isRemote) {
            return;
        }
        if (state.getValue(PHASE) == Phase.ACTIVE) {
            world.setBlockState(pos, state.withProperty(PHASE, Phase.COOLDOWN), 3);
            world.scheduleUpdate(pos, this, COOLDOWN_TICKS);
            this.updateNeighbours(world, pos);
        } else if (state.getValue(PHASE) == Phase.COOLDOWN) {
            world.setBlockState(pos, state.withProperty(PHASE, Phase.INACTIVE), 3);
            playSound(world, pos, "block.sculk_sensor.clicking_stop");
        }
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        super.breakBlock(world, pos, state);
        if (state.getValue(PHASE) == Phase.ACTIVE) {
            this.updateNeighbours(world, pos);
        }
    }

    private void updateNeighbours(World world, BlockPos pos) {
        world.notifyNeighborsOfStateChange(pos, this, false);
        world.notifyNeighborsOfStateChange(pos.down(), this, false);
        world.updateComparatorOutputLevel(pos, this);
    }

    private static void playSound(World world, BlockPos pos, String name) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(WildUpdateSculk.MOD_ID, name));
        if (sound != null) {
            world.playSound(null, pos, sound, SoundCategory.BLOCKS, 1.0F, world.rand.nextFloat() * 0.2F + 0.8F);
        }
    }
}
