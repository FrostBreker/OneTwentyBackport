package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.entity.EntitySniffer;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockSnifferEgg extends Block {
    private static final AxisAlignedBB AABB = new AxisAlignedBB(0.0625, 0.0, 0.125, 0.9375, 1.0, 0.875);

    public BlockSnifferEgg() {
        super(Material.DRAGON_EGG);
        this.setRegistryName(OneTwentyMod.id("sniffer_egg"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".sniffer_egg");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(0.5F);
        this.setSoundType(SoundType.STONE);
        this.setTickRandomly(true);
    }

    @Override public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) { return AABB; }
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }

    @Override
    public void randomTick(World world, BlockPos pos, IBlockState state, Random random) {
        if (!world.isRemote && random.nextInt(12) == 0) {
            world.setBlockToAir(pos);
            EntitySniffer sniffer = new EntitySniffer(world);
            sniffer.setGrowingAge(-24000);
            sniffer.setLocationAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, random.nextFloat() * 360F, 0F);
            world.spawnEntity(sniffer);
            world.playSound(null, pos, SoundEvents.ENTITY_CHICKEN_EGG, SoundCategory.BLOCKS, 1.0F, 0.7F);
        }
    }
}
