package fr.frostbreker.onetwenty.block;

import fr.frostbreker.onetwenty.OneTwentyMod;
import fr.frostbreker.onetwenty.init.ModSoundTypes;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;
import java.util.function.Supplier;

public class BlockDoor120 extends BlockDoor {
    private final Supplier<Item> doorItem;

    public BlockDoor120(String name, Supplier<Item> doorItem) {
        super(Material.WOOD);
        this.doorItem = doorItem;
        this.setRegistryName(OneTwentyMod.id(name));
        this.setTranslationKey(OneTwentyMod.MOD_ID + "." + name);
        this.setHardness(3.0F);
        this.setSoundType(ModSoundTypes.wood(name));
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return state.getValue(HALF) == EnumDoorHalf.UPPER ? net.minecraft.init.Items.AIR : doorItem.get();
    }

    @Override
    public ItemStack getItem(World worldIn, BlockPos pos, IBlockState state) {
        return new ItemStack(doorItem.get());
    }
}
