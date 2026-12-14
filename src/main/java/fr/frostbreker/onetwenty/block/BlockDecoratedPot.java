package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class BlockDecoratedPot extends Block {
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.0625, 0.0, 0.0625, 0.9375, 1.0, 0.9375);

    public BlockDecoratedPot() {
        super(Material.CLAY);
        this.setRegistryName(OneTwentyMod.id("decorated_pot"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".decorated_pot");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(0.5F);
        this.setSoundType(SoundType.STONE);
    }

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) { return AABB; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
}
