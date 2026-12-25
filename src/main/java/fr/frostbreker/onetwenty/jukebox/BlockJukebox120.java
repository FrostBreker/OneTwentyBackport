package fr.frostbreker.onetwenty.jukebox;

import net.minecraft.block.BlockJukebox;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.Random;

/** The jukebox of the game, which now gives a full redstone signal and shows notes while it plays. It takes the place of the usual one. */
public class BlockJukebox120 extends BlockJukebox {
    /** The world time of the end of the song, 0 when nothing plays. */
    private static final String END = "onetwenty:song_end";
    private static final int SECOND = 20;

    public BlockJukebox120() {
        this.setHardness(2.0F);
        this.setResistance(10.0F);
        this.setSoundType(SoundType.STONE);
        this.setTranslationKey("jukebox");
    }

    private static boolean isPlaying(TileEntity tile) {
        return tile instanceof TileEntityJukebox && tile.getTileData().getLong(END) > 0L && !((TileEntityJukebox) tile).getRecord().isEmpty();
    }

    /** One second of silence follows the last note. */
    @Override
    public void insertRecord(World world, BlockPos pos, IBlockState state, ItemStack stack) {
        super.insertRecord(world, pos, state, stack);
        TileEntity tile = world.getTileEntity(pos);
        if (!world.isRemote && tile instanceof TileEntityJukebox && !stack.isEmpty()) {
            tile.getTileData().setLong(END, world.getTotalWorldTime() + SongLengths.ticks(stack) + SECOND);
            tile.markDirty();
            world.notifyNeighborsOfStateChange(pos, this, false);
            world.scheduleUpdate(pos, this, SECOND);
        }
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
        boolean done = super.onBlockActivated(world, pos, state, player, hand, side, hitX, hitY, hitZ);
        if (done && !world.isRemote) {
            this.stop(world, pos);
        }
        return done;
    }

    /** The song is over, or the disc is gone. */
    void stop(World world, BlockPos pos) {
        TileEntity tile = world.getTileEntity(pos);
        if (tile instanceof TileEntityJukebox && tile.getTileData().hasKey(END)) {
            tile.getTileData().removeTag(END);
            tile.markDirty();
        }
        world.notifyNeighborsOfStateChange(pos, this, false);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random random) {
        TileEntity tile = world.getTileEntity(pos);
        if (world.isRemote || !(tile instanceof TileEntityJukebox)) {
            return;
        }
        NBTTagCompound data = tile.getTileData();
        if (!isPlaying(tile)) {
            // Something else took the disc away.
            if (data.hasKey(END)) {
                this.stop(world, pos);
            }
            return;
        }
        long left = data.getLong(END) - world.getTotalWorldTime();
        if (left <= 0L) {
            world.playEvent(1010, pos, 0);
            world.playRecord(pos, null);
            this.stop(world, pos);
            return;
        }
        ((WorldServer) world).spawnParticle(EnumParticleTypes.NOTE, pos.getX() + 0.5D, pos.getY() + 1.2D, pos.getZ() + 0.5D, 0, random.nextInt(4) / 24.0D, 0.0D, 0.0D, 1.0D);
        world.scheduleUpdate(pos, this, (int) Math.min(SECOND, left));
    }

    @Override
    public boolean canProvidePower(IBlockState state) {
        return true;
    }

    @Override
    public int getWeakPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return isPlaying(world.getTileEntity(pos)) ? 15 : 0;
    }
}
