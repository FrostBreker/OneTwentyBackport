package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.block.tile.TileEntitySign120;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** The signs of cherry and bamboo. */
public final class BlockSign120 {
    private BlockSign120() {
    }

    private static void setUp(Block block, String wood, String name) {
        block.setRegistryName(OneTwentyMod.id(name));
        block.setTranslationKey(OneTwentyMod.MOD_ID + "." + wood + "_sign");
        block.setHardness(1.0F);
    }

    public static class Standing extends BlockStandingSign {
        public Standing(String wood) {
            setUp(this, wood, wood + "_sign");
            this.setSoundType(ModSoundTypes.wood(wood));
            this.disableStats();
            this.setCreativeTab(OneTwentyMod.TAB);
        }

        @Override
        public TileEntity createNewTileEntity(World world, int meta) {
            return new TileEntitySign120();
        }

        @Override
        public Item getItemDropped(IBlockState state, Random random, int fortune) {
            return Item.getItemFromBlock(this);
        }

        @Override
        public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
            return new ItemStack(this);
        }
    }

    public static class Wall extends BlockWallSign {
        private final Block standing;

        public Wall(String wood, Block standing) {
            this.standing = standing;
            setUp(this, wood, wood + "_wall_sign");
            this.setSoundType(ModSoundTypes.wood(wood));
            this.disableStats();
        }

        @Override
        public TileEntity createNewTileEntity(World world, int meta) {
            return new TileEntitySign120();
        }

        @Override
        public Item getItemDropped(IBlockState state, Random random, int fortune) {
            return Item.getItemFromBlock(this.standing);
        }

        @Override
        public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
            return new ItemStack(this.standing);
        }
    }
}
