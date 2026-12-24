package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** A wooden slab. Two slabs in one block are the block with "double" in its name. */
public abstract class BlockSlab120 extends BlockSlab {
    public static final PropertyEnum<Variant> VARIANT = PropertyEnum.create("variant", Variant.class);

    private BlockSlab120(String name) {
        super(Material.WOOD);
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name.replace("double_", ""));
        this.setHardness(2.0F);
        this.setResistance(5.0F);
        this.setSoundType(ModSoundTypes.wood(name));
        this.setHarvestLevel("axe", 0);
        IBlockState state = this.blockState.getBaseState().withProperty(VARIANT, Variant.DEFAULT);
        this.setDefaultState(this.isDouble() ? state : state.withProperty(HALF, EnumBlockHalf.BOTTOM));
        this.useNeighborBrightness = !this.isDouble();
    }

    protected abstract BlockSlab120 half();

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return Item.getItemFromBlock(this.half());
    }

    @Override
    public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
        return new ItemStack(this.half());
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        IBlockState state = this.getDefaultState();
        return this.isDouble() ? state : state.withProperty(HALF, (meta & 8) == 0 ? EnumBlockHalf.BOTTOM : EnumBlockHalf.TOP);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return !this.isDouble() && state.getValue(HALF) == EnumBlockHalf.TOP ? 8 : 0;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return this.isDouble() ? new BlockStateContainer(this, VARIANT) : new BlockStateContainer(this, HALF, VARIANT);
    }

    @Override
    public String getTranslationKey(int meta) {
        return this.getTranslationKey();
    }

    @Override
    public IProperty<?> getVariantProperty() {
        return VARIANT;
    }

    @Override
    public Comparable<?> getTypeForItem(ItemStack stack) {
        return Variant.DEFAULT;
    }

    public enum Variant implements IStringSerializable {
        DEFAULT;

        @Override
        public String getName() {
            return "default";
        }
    }

    public static final class Half extends BlockSlab120 {
        public Half(String name) {
            super(name);
            this.setCreativeTab(OneTwentyMod.TAB);
        }

        @Override
        protected BlockSlab120 half() {
            return this;
        }

        @Override
        public boolean isDouble() {
            return false;
        }
    }

    public static final class Double extends BlockSlab120 {
        private final BlockSlab120 half;

        public Double(String name, BlockSlab120 half) {
            super(name);
            this.half = half;
        }

        @Override
        protected BlockSlab120 half() {
            return this.half;
        }

        @Override
        public boolean isDouble() {
            return true;
        }
    }
}
