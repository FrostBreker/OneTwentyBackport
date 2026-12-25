package fr.frostbreker.onetwenty.jukebox;

import fr.frostbreker.onetwenty.OneTwentyMod;
import net.minecraft.block.BlockJukebox;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** The disc of a jukebox, for hoppers, droppers and pipes. */
@Mod.EventBusSubscriber(modid = OneTwentyMod.MOD_ID)
public final class JukeboxSlot implements IItemHandler, ICapabilityProvider {
    private static final ResourceLocation NAME = OneTwentyMod.id("jukebox_disc");
    private final BlockJukebox.TileEntityJukebox jukebox;

    private JukeboxSlot(BlockJukebox.TileEntityJukebox jukebox) {
        this.jukebox = jukebox;
    }

    @SubscribeEvent
    public static void onAttach(AttachCapabilitiesEvent<TileEntity> event) {
        if (event.getObject() instanceof BlockJukebox.TileEntityJukebox) {
            event.addCapability(NAME, new JukeboxSlot((BlockJukebox.TileEntityJukebox) event.getObject()));
        }
    }

    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing side) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY;
    }

    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing side) {
        return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(this) : null;
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Nonnull
    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.jukebox.getRecord();
    }

    @Nonnull
    @Override
    public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
        World world = this.jukebox.getWorld();
        if (world == null || !this.isItemValid(slot, stack) || !this.jukebox.getRecord().isEmpty()) {
            return stack;
        }
        BlockPos pos = this.jukebox.getPos();
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockJukebox)) {
            return stack;
        }
        ItemStack rest = stack.copy();
        ItemStack disc = rest.splitStack(1);
        if (!simulate && !world.isRemote) {
            ((BlockJukebox) state.getBlock()).insertRecord(world, pos, state, disc);
            world.playEvent(null, 1010, pos, Item.getIdFromItem(disc.getItem()));
        }
        return rest;
    }

    @Nonnull
    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        World world = this.jukebox.getWorld();
        ItemStack disc = this.jukebox.getRecord();
        if (world == null || amount < 1 || disc.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = disc.copy();
        if (!simulate && !world.isRemote) {
            BlockPos pos = this.jukebox.getPos();
            IBlockState state = world.getBlockState(pos);
            world.playEvent(1010, pos, 0);
            world.playRecord(pos, null);
            this.jukebox.setRecord(ItemStack.EMPTY);
            if (state.getBlock() instanceof BlockJukebox) {
                world.setBlockState(pos, state.withProperty(BlockJukebox.HAS_RECORD, false), 2);
            }
            if (state.getBlock() instanceof BlockJukebox120) {
                ((BlockJukebox120) state.getBlock()).stop(world, pos);
            }
        }
        return taken;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
        return stack.getItem() instanceof ItemRecord;
    }
}
