package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntitySuspicious;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Suspicious sand / gravel as in 1.20: holds a loot table set by worldgen, is brushed 10 times to give its item,
 * shows 4 dusted stages, drops nothing when broken and breaks when it lands after falling.
 */
public class BlockSuspicious extends BlockFalling {
    public static final PropertyInteger DUSTED = PropertyInteger.create("dusted", 0, 3);

    private final Block turnsInto;

    public BlockSuspicious(String name, SoundType sound, Block turnsInto) {
        super(Material.SAND);
        this.turnsInto = turnsInto;
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(0.25F);
        this.setSoundType(sound);
        this.setDefaultState(this.blockState.getBaseState().withProperty(DUSTED, 0));
    }

    public Block getTurnsInto() {
        return this.turnsInto;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, DUSTED);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(DUSTED, meta & 3);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(DUSTED);
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntitySuspicious();
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public boolean canSilkHarvest(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        return false;
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntitySuspicious) {
            ((TileEntitySuspicious) te).checkReset();
        }
        super.updateTick(world, pos, state, rand);
    }

    @Override
    protected void onStartFalling(EntityFallingBlock fallingEntity) {
        fallingEntity.shouldDropItem = false;
    }

    @Override
    public void onEndFalling(World world, BlockPos pos, IBlockState fallingState, IBlockState hitState) {
        // Vanilla 1.20: a falling suspicious block breaks when it lands.
        world.playEvent(2001, pos, Block.getStateId(fallingState));
        world.setBlockToAir(pos);
    }
}
