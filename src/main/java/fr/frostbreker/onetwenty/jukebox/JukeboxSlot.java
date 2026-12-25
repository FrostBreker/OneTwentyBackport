package fr.frostbreker.onetwenty.jukebox;

import fr.frostbreker.onetwenty.utils.Reference;
import net.minecraft.block.BlockState;
import net.minecraft.block.JukeboxBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.tileentity.JukeboxTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;

/** The disc of a jukebox, for hoppers, droppers and pipes. */
@Mod.EventBusSubscriber(modid = Reference.MODID)
public final class JukeboxSlot implements IItemHandler, ICapabilityProvider {
    private static final ResourceLocation NAME = new ResourceLocation(Reference.MODID, "jukebox_disc");
    private final JukeboxTileEntity jukebox;
    private final LazyOptional<IItemHandler> self = LazyOptional.of(() -> this);

    private JukeboxSlot(JukeboxTileEntity jukebox) {
        this.jukebox = jukebox;
    }

    @SubscribeEvent
    public static void onAttach(AttachCapabilitiesEvent<TileEntity> event) {
        if (event.getObject() instanceof JukeboxTileEntity) {
            JukeboxSlot slot = new JukeboxSlot((JukeboxTileEntity) event.getObject());
            event.addCapability(NAME, slot);
            event.addListener(slot.self::invalidate);
        }
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        return CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.orEmpty(capability, this.self);
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.jukebox.getRecord();
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        World level = this.jukebox.getLevel();
        BlockState state = this.jukebox.getBlockState();
        if (level == null || !this.isItemValid(slot, stack) || !this.jukebox.getRecord().isEmpty() || !(state.getBlock() instanceof JukeboxBlock)) {
            return stack;
        }
        ItemStack rest = stack.copy();
        ItemStack disc = rest.split(1);
        if (!simulate && !level.isClientSide) {
            BlockPos pos = this.jukebox.getBlockPos();
            ((JukeboxBlock) state.getBlock()).setRecord(level, pos, state, disc);
            level.levelEvent(null, 1010, pos, Item.getId(disc.getItem()));
        }
        return rest;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        World level = this.jukebox.getLevel();
        ItemStack disc = this.jukebox.getRecord();
        if (level == null || amount < 1 || disc.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack taken = disc.copy();
        if (!simulate && !level.isClientSide) {
            BlockPos pos = this.jukebox.getBlockPos();
            level.levelEvent(1010, pos, 0);
            this.jukebox.clearContent();
            level.setBlock(pos, this.jukebox.getBlockState().setValue(JukeboxBlock.HAS_RECORD, false), 2);
        }
        return taken;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.getItem() instanceof MusicDiscItem;
    }
}
