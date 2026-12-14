package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.util.BlockRenderLayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

public class BlockCherryLeaves extends Block {
    public BlockCherryLeaves() {
        super(Material.LEAVES);
        this.setRegistryName(OneTwentyMod.id("cherry_leaves"));
        this.setTranslationKey(OneTwentyMod.MOD_ID + ".cherry_leaves");
        this.setCreativeTab(OneTwentyMod.TAB);
        this.setHardness(0.2F);
        this.setLightOpacity(1);
        this.setSoundType(SoundType.PLANT);
    }

    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @SideOnly(Side.CLIENT) @Override public BlockRenderLayer getRenderLayer() { return BlockRenderLayer.CUTOUT_MIPPED; }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return rand.nextInt(16) == 0 ? Item.getItemFromBlock(ModBlocks.CHERRY_SAPLING) : Item.getItemFromBlock(this);
    }
}
