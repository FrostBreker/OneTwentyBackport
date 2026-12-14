package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class BlockCalibratedSculkSensor extends Block {
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);

    public BlockCalibratedSculkSensor() {
        super(Material.ROCK);
        this.setRegistryName(OneTwentyMod.id("calibrated_sculk_sensor"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".calibrated_sculk_sensor");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(1.5F);
        this.setSoundType(SoundType.STONE);
    }

    @Override public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { return AABB; }
    @Override public boolean isOpaqueCube(IBlockState s) { return false; }
    @Override public boolean isFullCube(IBlockState s) { return false; }
    @Override public boolean canProvidePower(IBlockState s) { return true; }
    @Override public int getWeakPower(IBlockState s, IBlockAccess w, BlockPos p, EnumFacing side) { return 0; }
}
